package com.aaip3.lite.model

data class SearchSource(
    val title: String,
    val url: String,
    val snippet: String,
)

data class KnowledgeChunk(
    val id: String,
    val text: String,
    val category: String = "general",
    val sourceUrl: String? = null,
    val approved: Boolean = false,
)

data class ToolResult(
    val name: String,
    val ok: Boolean,
    val value: String,
    val error: String? = null,
)

data class AgentPrompt(
    val question: String,
    val language: String = "fa",
    val context: List<SearchSource> = emptyList(),
    val knowledge: List<KnowledgeChunk> = emptyList(),
)

data class AgentTrace(
    val question: String,
    val language: String,
    val answer: String,
    val plan: String,
    val searchBackend: String,
    val sources: List<SearchSource>,
    val knowledge: List<KnowledgeChunk>,
    val tools: List<ToolResult>,
    val citations: List<String>,
)

data class TranslationResult(
    val text: String,
    val engine: String,
    val sourceLanguage: String,
    val targetLanguage: String,
)

data class QualityReport(
    val score: Double,
    val passed: Boolean,
    val issues: List<String>,
)
