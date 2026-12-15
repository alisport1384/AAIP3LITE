package com.aaip3.lite.agent

import com.aaip3.lite.engine.ReasoningEngine
import com.aaip3.lite.model.AgentPrompt
import com.aaip3.lite.model.AgentTrace
import com.aaip3.lite.model.ToolResult
import com.aaip3.lite.rag.RagStore
import com.aaip3.lite.search.SearchProvider
import com.aaip3.lite.tools.ToolRouter
import com.aaip3.lite.translation.TranslationEngine

class AgentCoordinator(
    private val reasoning: ReasoningEngine,
    private val translation: TranslationEngine,
    private val search: SearchProvider,
    private val rag: RagStore,
    private val tools: ToolRouter,
) {
    fun run(question: String, language: String = "fa", liveSearch: Boolean = true): AgentTrace {
        val normalized = question.trim()
        require(normalized.isNotEmpty()) { "question cannot be empty" }
        val query = if (language == "fa") translation.translate(normalized, "fa", "en").text else normalized
        var searchBackend = search.name
        val sources = if (liveSearch) {
            try {
                search.search(query, 5)
            } catch (error: Exception) {
                searchBackend = "${search.name} unavailable"
                emptyList()
            }
        } else {
            emptyList()
        }
        val knowledge = rag.retrieve(query, 5, false)
        val toolResults = listOf(
            tools.execute("rag_retrieve", mapOf("query" to query)),
            tools.execute("translate", mapOf(
                "text" to normalized,
                "source_language" to language,
                "target_language" to if (language == "fa") "en" else "fa",
            )),
        )
        val answer = reasoning.generate(
            AgentPrompt(
                question = query,
                language = "en",
                context = sources,
                knowledge = knowledge,
            ),
        )
        val finalAnswer = if (language == "fa") translation.translate(answer, "en", "fa").text else answer
        val citations = sources.map { it.url }.distinct()
        return AgentTrace(
            question = normalized,
            language = language,
            answer = finalAnswer,
            plan = "1. Translate query if needed. 2. Search and retrieve RAG. 3. Generate a grounded answer. 4. Preserve source URLs.",
            searchBackend = searchBackend,
            sources = sources,
            knowledge = knowledge,
            tools = toolResults,
            citations = citations,
        )
    }

    fun status(): Map<String, Any> = mapOf(
        "reasoning" to reasoning.runtimeName,
        "translation" to translation.name,
        "search" to search.name,
        "rag" to rag.counts(),
    )
}
