package com.aaip3.lite.engine

import android.content.Context
import android.net.Uri
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class ModelSpec(
    val displayName: String,
    val url: String,
    val filename: String,
    val minBytes: Long,
    val approxBytes: Long,
)

class GgufModelManager(
    context: Context,
    val spec: ModelSpec,
) {
    private val directory = File(context.filesDir, "models")
    val modelFile: File = File(directory, spec.filename)

    fun ensureModel(onProgress: ((Long, Long) -> Unit)? = null): File {
        if (hasValidModel()) return modelFile
        directory.mkdirs()
        val partial = File(directory, "${spec.filename}.part")
        if (partial.isFile) partial.delete()
        val connection = URL(spec.url).openConnection() as HttpURLConnection
        return try {
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 30_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("User-Agent", "AAIP3LITE/0.1")
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Model download failed with HTTP ${connection.responseCode}")
            }
            val total = connection.contentLengthLong
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var copied = 0L
                    var lastReported = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (copied - lastReported >= 1024 * 1024) {
                            lastReported = copied
                            onProgress?.invoke(copied, total)
                        }
                    }
                    onProgress?.invoke(copied, total)
                }
            }
            if (partial.length() < spec.minBytes) {
                throw IllegalStateException("Downloaded model is incomplete")
            }
            if (!partial.renameTo(modelFile)) {
                throw IllegalStateException("Could not store the downloaded model")
            }
            modelFile
        } finally {
            connection.disconnect()
        }
    }

    fun importFrom(uri: Uri, resolver: android.content.ContentResolver): File {
        directory.mkdirs()
        val partial = File(directory, "${spec.filename}.import")
        resolver.openInputStream(uri)?.use { input ->
            partial.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Cannot open the selected GGUF file")
        if (partial.length() < spec.minBytes) {
            partial.delete()
            throw IllegalStateException("Selected file is too small for ${spec.displayName}")
        }
        val existing = File(directory, spec.filename)
        if (existing.exists()) existing.delete()
        if (!partial.renameTo(existing)) {
            throw IllegalStateException("Could not store the imported model")
        }
        return existing
    }

    fun hasValidModel(): Boolean =
        modelFile.isFile && modelFile.length() >= spec.minBytes

    fun status(): Map<String, Any> = mapOf(
        "model" to spec.displayName,
        "path" to modelFile.absolutePath,
        "present" to hasValidModel(),
        "bytes" to modelFile.length(),
        "required_bytes" to spec.minBytes,
    )

    companion object {
        val ARM64_MODEL = ModelSpec(
            displayName = "Qwen3-4B-Instruct Q4",
            url = "https://huggingface.co/unsloth/Qwen3-4B-Instruct-2507-GGUF/resolve/main/Qwen3-4B-Instruct-2507-Q4_K_M.gguf",
            filename = "Qwen3-4B-Instruct-2507-Q4_K_M.gguf",
            minBytes = 2_300_000_000L,
            approxBytes = 2_381_000_000L,
        )

        val ARMV7_MODEL = ModelSpec(
            displayName = "Qwen2.5-1.5B-Instruct Q4",
            url = "https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/qwen2.5-1.5b-instruct-q4_k_m.gguf",
            filename = "qwen2.5-1.5b-instruct-q4_k_m.gguf",
            minBytes = 1_000_000_000L,
            approxBytes = 1_065_000_000L,
        )
    }
}
