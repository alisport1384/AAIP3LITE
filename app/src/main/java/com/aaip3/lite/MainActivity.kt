package com.aaip3.lite

import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.aaip3.lite.model.AgentTrace
import com.aaip3.lite.model.KnowledgeChunk
import com.aaip3.lite.model.SearchSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var graph: AppGraph
    private lateinit var question: EditText
    private lateinit var language: EditText
    private lateinit var tavilyKey: EditText
    private lateinit var searxUrl: EditText
    private lateinit var output: TextView
    private lateinit var status: TextView
    private lateinit var downloadProgress: ProgressBar
    private lateinit var downloadStatus: TextView
    private var downloadStartedAt = 0L
    private val importModelLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importModel(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        graph = AppGraph(this)
        setContentView(buildLayout())
        tavilyKey.setText(graph.settings.tavilyApiKey)
        searxUrl.setText(graph.settings.searxngUrl)
        refreshStatus()
    }

    private fun buildLayout(): ScrollView {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 48)
        }
        root.addView(title("AAIP3LITE"))
        root.addView(label("Question"))
        question = EditText(this).apply {
            minLines = 3
            gravity = Gravity.TOP
            hint = "Ask in Persian or English"
        }
        root.addView(question)
        root.addView(label("Answer language (fa/en)"))
        language = EditText(this).apply { setText("fa") }
        root.addView(language)
        root.addView(button("Run AAIP3") { runAgent() })
        root.addView(button("Translate locally") { translate() })
        root.addView(button("Search web") { search() })
        root.addView(button("Retrieve RAG") { retrieveRag() })
        root.addView(button("Save settings") { saveSettings() })
        root.addView(button("Status") { refreshStatus() })
        root.addView(label("Local model"))
        root.addView(button("Download / verify model") { downloadModel() })
        root.addView(button("Import GGUF from device") {
            importModelLauncher.launch(arrayOf("*/*"))
        })
        root.addView(button("Model status") { showModelStatus() })
        downloadProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            isIndeterminate = true
        }
        root.addView(downloadProgress)
        downloadStatus = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            text = modelStatusText()
        }
        root.addView(downloadStatus)
        root.addView(label("Output"))
        output = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            text = "Ready. Translation is local in V1."
        }
        root.addView(output)
        root.addView(label("Status"))
        status = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
        }
        root.addView(status)
        root.addView(label("Optional search settings"))
        root.addView(label("Tavily API key"))
        tavilyKey = EditText(this).apply { inputType = android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        root.addView(tavilyKey)
        root.addView(label("SearXNG URL"))
        searxUrl = EditText(this).apply { hint = "https://searx.example" }
        root.addView(searxUrl)
        return ScrollView(this).apply { addView(root) }
    }

    private fun title(value: String): TextView =
        TextView(this).apply {
            text = value
            textSize = 24f
            setTypeface(typeface, Typeface.BOLD)
        }

    private fun label(value: String): TextView =
        TextView(this).apply {
            text = value
            setPadding(0, 24, 0, 8)
        }

    private fun button(value: String, action: () -> Unit): Button =
        Button(this).apply {
            text = value
            setOnClickListener { action() }
        }

    private fun saveSettings() {
        graph.settings.tavilyApiKey = tavilyKey.text.toString()
        graph.settings.searxngUrl = searxUrl.text.toString()
        status.text = "Settings saved locally."
    }

    private fun runAgent() {
        val query = question.text.toString()
        val selectedLanguage = language.text.toString().ifBlank { "fa" }
        beginDownload()
        runIo("Preparing local model...", onError = { showModelError(it) }) {
            graph.modelManager.ensureModel { downloaded, total ->
                updateDownloadProgress(downloaded, total)
            }
            showModelReady()
            renderTrace(graph.coordinator().run(query, selectedLanguage, true))
        }
        refreshStatus()
    }

    private fun translate() {
        val text = question.text.toString()
        val target = if (language.text.toString().equals("fa", true)) "en" else "fa"
        val source = if (target == "en") "fa" else "en"
        runIo("Translating locally...") {
            val result = graph.translation.translate(text, source, target)
            "Local translation (${result.engine})\n\n${result.text}"
        }
    }

    private fun search() {
        val query = question.text.toString()
        runIo("Searching...") {
            renderSources(graph.searchProvider().search(query, 5))
        }
    }

    private fun retrieveRag() {
        val query = question.text.toString()
        runIo("Retrieving local knowledge...") {
            renderKnowledge(graph.rag.retrieve(query, 8, true))
        }
    }

    private fun refreshStatus() {
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { graph.coordinator().status() }
                status.text = result.entries.joinToString("\n") { (key, value) -> "$key: $value" }
            } catch (error: Exception) {
                status.text = "Status error: ${error.message}"
            }
        }
    }

    private fun downloadModel() {
        beginDownload()
        runIo("Checking local model...", onError = { showModelError(it) }) {
            graph.modelManager.ensureModel { downloaded, total ->
                updateDownloadProgress(downloaded, total)
            }
            showModelReady()
            "Model is saved at:\n${graph.modelManager.modelFile.absolutePath}\n\n" +
                "Size: ${graph.modelManager.modelFile.length()} bytes"
        }
    }

    private fun importModel(uri: Uri) {
        runIo("Importing GGUF from device storage...", onError = { showModelError(it) }) {
            val file = graph.modelManager.importFrom(uri, contentResolver)
            showModelReady()
            "Imported model:\n${file.absolutePath}\n\nSize: ${file.length()} bytes"
        }
    }

    private fun showModelStatus() {
        downloadStatus.text = modelStatusText()
    }

    private fun modelStatusText(): String {
        val modelStatus = graph.modelManager.status()
        return buildString {
            appendLine("Model: ${graph.modelManager.spec.displayName}")
            appendLine("First download: about ${formatBytes(graph.modelManager.spec.approxBytes)}")
            appendLine("Status: ${if (modelStatus["present"] == true) "saved and ready" else "not downloaded"}")
            appendLine("Saved path: ${graph.modelManager.modelFile.absolutePath}")
            append("Saved size: ${formatBytes(graph.modelManager.modelFile.length())}")
        }
    }

    private fun beginDownload() {
        downloadStartedAt = SystemClock.elapsedRealtime()
        downloadProgress.isIndeterminate = true
        downloadProgress.progress = 0
        downloadStatus.text = "Starting download...\nModel: ${graph.modelManager.spec.displayName}\n" +
            "First download: about ${formatBytes(graph.modelManager.spec.approxBytes)}"
    }

    private fun updateDownloadProgress(downloaded: Long, total: Long) {
        val elapsedSeconds = ((SystemClock.elapsedRealtime() - downloadStartedAt) / 1000f).coerceAtLeast(0.1f)
        val bytesPerSecond = downloaded / elapsedSeconds
        val remainingSeconds = if (total > downloaded && bytesPerSecond > 0) {
            ((total - downloaded) / bytesPerSecond).toLong()
        } else {
            null
        }
        runOnUiThread {
            val percent = if (total > 0) (downloaded * 100 / total).toInt() else 0
            downloadProgress.isIndeterminate = total <= 0
            downloadProgress.progress = percent
            downloadStatus.text = buildString {
                appendLine("Downloading ${graph.modelManager.spec.displayName}...")
                appendLine("${formatBytes(downloaded)} / ${formatBytes(total)} ($percent%)")
                appendLine("Speed: ${formatBytes(bytesPerSecond.toLong())}/s")
                appendLine("Remaining: ${formatEta(remainingSeconds)}")
                append("Saved to: ${graph.modelManager.modelFile.parent}")
            }
        }
    }

    private fun showModelReady() {
        runOnUiThread {
            downloadProgress.isIndeterminate = false
            downloadProgress.progress = 100
            downloadStatus.text = modelStatusText()
        }
    }

    private fun showModelError(error: Throwable) {
        runOnUiThread {
            downloadProgress.isIndeterminate = false
            downloadProgress.progress = 0
            downloadStatus.text = "Model operation failed:\n${error.javaClass.simpleName}: ${error.message.orEmpty()}"
        }
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes >= 1_000_000_000 -> String.format(Locale.US, "%.2f GB", bytes / 1_000_000_000.0)
        bytes >= 1_000_000 -> String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
        bytes >= 1_000 -> String.format(Locale.US, "%.1f KB", bytes / 1_000.0)
        else -> "$bytes B"
    }

    private fun formatEta(seconds: Long?): String =
        if (seconds == null) "calculating..." else "${seconds / 60}m ${seconds % 60}s"

    private fun runIo(
        progress: String,
        onError: ((Throwable) -> Unit)? = null,
        action: suspend () -> String,
    ) {
        lifecycleScope.launch {
            output.text = progress
            try {
                output.text = withContext(Dispatchers.IO) { action() }
            } catch (error: Exception) {
                onError?.invoke(error)
                output.text = "Error: ${error.javaClass.simpleName}: ${error.message.orEmpty()}"
            }
        }
    }

    private fun renderTrace(trace: AgentTrace): String = buildString {
        appendLine(trace.answer)
        appendLine()
        appendLine("Plan: ${trace.plan}")
        appendLine("Search backend: ${trace.searchBackend}")
        appendLine("Citations:")
        appendLine(renderSources(trace.sources))
        appendLine("RAG:")
        appendLine(renderKnowledge(trace.knowledge))
    }

    private fun renderSources(sources: List<SearchSource>): String =
        if (sources.isEmpty()) "(no sources)" else sources.joinToString("\n") {
            "- ${it.title}\n  ${it.url}\n  ${it.snippet.take(240)}"
        }

    private fun renderKnowledge(chunks: List<KnowledgeChunk>): String =
        if (chunks.isEmpty()) "(no local knowledge)" else chunks.joinToString("\n") {
            "- [${it.id}] ${it.text}"
        }
}
