package com.aaip3.lite.rag

import com.aaip3.lite.model.KnowledgeChunk
import java.io.File
import java.security.MessageDigest
import java.util.Locale

interface RagStore {
    fun propose(text: String, category: String = "general", sourceUrl: String? = null): KnowledgeChunk
    fun approve(id: String): KnowledgeChunk
    fun retrieve(query: String, limit: Int = 5, includeUnapproved: Boolean = false): List<KnowledgeChunk>
    fun counts(): Map<String, Int>
}

class LocalJsonlRagStore(private val file: File) : RagStore {
    private val chunks = LinkedHashMap<String, KnowledgeChunk>()

    init {
        file.parentFile?.mkdirs()
        if (file.exists()) {
            file.readText(Charsets.UTF_8).lineSequence()
                .filter { it.isNotBlank() }
                .forEach { line -> parse(line)?.let { chunks[it.id] = it } }
        }
    }

    override fun propose(text: String, category: String, sourceUrl: String?): KnowledgeChunk {
        val clean = text.trim()
        require(clean.isNotEmpty()) { "knowledge text cannot be empty" }
        val id = sha256("$clean\n${sourceUrl.orEmpty()}").take(20)
        val chunk = KnowledgeChunk(
            id = id,
            text = clean,
            category = category,
            sourceUrl = sourceUrl?.takeIf { it.isNotBlank() },
            approved = false,
        )
        chunks[id] = chunk
        save()
        return chunk
    }

    override fun approve(id: String): KnowledgeChunk {
        val existing = chunks[id] ?: throw IllegalArgumentException("Unknown chunk id")
        val approved = existing.copy(approved = true)
        chunks[id] = approved
        save()
        return approved
    }

    override fun retrieve(query: String, limit: Int, includeUnapproved: Boolean): List<KnowledgeChunk> {
        val queryTokens = tokenize(query)
        return chunks.values
            .filter { includeUnapproved || it.approved }
            .map { chunk -> chunk to score(queryTokens, tokenize(chunk.text + " " + chunk.category)) }
            .filter { (_, score) -> score > 0.0 }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    override fun counts(): Map<String, Int> {
        val approved = chunks.values.count { it.approved }
        return mapOf(
            "total" to chunks.size,
            "approved" to approved,
            "proposed" to chunks.size - approved,
        )
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(chunks.values.joinToString("\n") { encode(it) }.let { if (it.isEmpty()) it else "$it\n" }, Charsets.UTF_8)
    }

    private fun tokenize(value: String): Set<String> =
        value.lowercase(Locale.ROOT).split(Regex("\\W+")).filter { it.isNotBlank() }.toSet()

    private fun score(query: Set<String>, document: Set<String>): Double =
        query.count { it in document }.toDouble() / query.size.coerceAtLeast(1)

    private fun encode(chunk: KnowledgeChunk): String =
        """{"id":${json(chunk.id)},"text":${json(chunk.text)},"category":${json(chunk.category)},"sourceUrl":${chunk.sourceUrl?.let { json(it) } ?: "null"},"approved":${chunk.approved}}"""

    private fun parse(line: String): KnowledgeChunk? = try {
        val value = org.json.JSONObject(line)
        KnowledgeChunk(
            id = value.getString("id"),
            text = value.getString("text"),
            category = value.optString("category", "general"),
            sourceUrl = value.optString("sourceUrl").takeIf { it.isNotBlank() },
            approved = value.optBoolean("approved", false),
        )
    } catch (_: Exception) {
        null
    }

    private fun json(value: String): String =
        org.json.JSONObject.quote(value)

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
