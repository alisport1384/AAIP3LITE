package com.aaip3.lite.engine

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class GgufModelManager(context: Context) {
    private val directory = File(context.filesDir, "models")
    val modelFile: File = File(directory, MODEL_FILENAME)

    fun ensureModel(onProgress: ((Long, Long) -> Unit)? = null): File {
        if (modelFile.isFile && modelFile.length() >= MIN_MODEL_BYTES) return modelFile
        directory.mkdirs()
        val partial = File(directory, "$MODEL_FILENAME.part")
        if (partial.isFile) partial.delete()
        val connection = URL(MODEL_URL).openConnection() as HttpURLConnection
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
            if (partial.length() < MIN_MODEL_BYTES) {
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

    companion object {
        const val MODEL_URL =
            "https://huggingface.co/unsloth/Qwen3-4B-Instruct-2507-GGUF/resolve/main/Qwen3-4B-Instruct-2507-Q4_K_M.gguf"
        const val MODEL_FILENAME = "Qwen3-4B-Instruct-2507-Q4_K_M.gguf"
        const val MIN_MODEL_BYTES = 2_300_000_000L
    }
}
