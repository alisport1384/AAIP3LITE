package com.aaip3.lite.engine

import com.aaip3.lite.model.AgentPrompt
import dev.ffmpegkit.llama.Llama
import dev.ffmpegkit.llama.LlamaConfig
import dev.ffmpegkit.llama.LlamaModel

class LlamaCppModelRuntime(
    private val modelManager: GgufModelManager,
) : LocalModelRuntime {
    override val name: String = "llama.cpp-${modelManager.spec.displayName}"

    private var model: LlamaModel? = null

    override suspend fun complete(prompt: AgentPrompt): String {
        val loaded = model ?: Llama.loadModel(
            modelPath = modelManager.ensureModel().absolutePath,
            config = LlamaConfig(
                contextSize = 2048,
                threads = 4,
                gpuLayers = 0,
                temperature = 0.2f,
                topP = 0.9f,
                topK = 40,
                seed = 42,
            ),
        ).also { model = it }
        val result = Llama.complete(
            model = loaded,
            prompt = buildPrompt(prompt),
            systemPrompt = SYSTEM_PROMPT,
            maxTokens = 320,
        )
        return cleanOutput(result.text)
    }

    private fun buildPrompt(prompt: AgentPrompt): String {
        val context = prompt.context.joinToString("\n") { "- ${it.title}: ${it.url}\n  ${it.snippet}" }
        val knowledge = prompt.knowledge.joinToString("\n") { "- ${it.text}" }
        val languageInstruction = if (prompt.language.equals("fa", ignoreCase = true)) {
            "به فارسی پاسخ بده."
        } else {
            "Answer in English."
        }
        return buildString {
            appendLine(languageInstruction)
            appendLine("Question: ${prompt.question}")
            if (context.isNotBlank()) appendLine("Web context:\n$context")
            if (knowledge.isNotBlank()) appendLine("Local knowledge:\n$knowledge")
            appendLine("Give a direct, factual answer. If context is insufficient, say so briefly.")
        }
    }

    private fun cleanOutput(text: String): String =
        text.replace(Regex("(?s)<think>.*?</think>"), "")
            .replace(Regex("(?s)<tool_call>.*?</tool_call>"), "")
            .trim()

    companion object {
        private const val SYSTEM_PROMPT =
            "You are AAIP3, a careful bilingual assistant. Answer in the requested language. " +
                "Do not invent citations. Use supplied context when available."
    }
}
