package com.aaip3.lite.engine

import com.aaip3.lite.model.AgentPrompt

interface LocalModelRuntime {
    val name: String
    suspend fun complete(prompt: AgentPrompt): String
}

interface ReasoningEngine {
    val runtimeName: String
    suspend fun generate(prompt: AgentPrompt): String
}

class FallbackModelRuntime : LocalModelRuntime {
    override val name: String = "local-deterministic-fallback"

    override suspend fun complete(prompt: AgentPrompt): String {
        val evidence = (prompt.context.map { it.url } + prompt.knowledge.mapNotNull { it.sourceUrl })
            .distinct()
            .take(5)
        val evidenceText = if (evidence.isEmpty()) {
            "No external evidence was supplied."
        } else {
            "Evidence: ${evidence.joinToString(", ")}"
        }
        return "Local analysis for: ${prompt.question}\n$evidenceText\n" +
            "Use the attached sources and verify claims before relying on the answer."
    }
}

class LocalReasoningEngine(
    private val runtime: LocalModelRuntime = FallbackModelRuntime(),
) : ReasoningEngine {
    override val runtimeName: String
        get() = runtime.name

    override suspend fun generate(prompt: AgentPrompt): String = runtime.complete(prompt)
}
