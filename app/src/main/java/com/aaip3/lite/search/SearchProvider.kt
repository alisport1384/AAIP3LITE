package com.aaip3.lite.search

import com.aaip3.lite.model.SearchSource
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder

interface SearchProvider {
    val name: String
    fun search(query: String, limit: Int = 5): List<SearchSource>
}

class SearchBackendError(message: String, cause: Throwable? = null) : Exception(message, cause)

class TavilySearchProvider(
    private val apiKey: String,
    private val endpoint: String = "https://api.tavily.com/search",
) : SearchProvider {
    override val name: String = "tavily"

    override fun search(query: String, limit: Int): List<SearchSource> {
        if (apiKey.isBlank()) throw SearchBackendError("Tavily API key is not configured")
        val payload = JSONObject()
            .put("query", query)
            .put("max_results", limit.coerceIn(1, 10))
            .put("include_answer", false)
        val response = JsonHttp.post(endpoint, payload, "Authorization" to "Bearer $apiKey")
        val results = response.optJSONArray("results") ?: JSONArray()
        return buildList {
            for (index in 0 until results.length()) {
                val item = results.optJSONObject(index) ?: continue
                add(
                    SearchSource(
                        title = item.optString("title", "Untitled"),
                        url = item.optString("url", ""),
                        snippet = item.optString("content", item.optString("snippet", "")),
                    ),
                )
            }
        }.filter { it.url.isNotBlank() }.take(limit)
    }
}

class SearxngSearchProvider(private val baseUrl: String) : SearchProvider {
    override val name: String = "searxng"

    override fun search(query: String, limit: Int): List<SearchSource> {
        if (baseUrl.isBlank()) throw SearchBackendError("SEARXNG_URL is not configured")
        val url = buildString {
            append(baseUrl.trimEnd('/'))
            append("/search?q=")
            append(URLEncoder.encode(query, "UTF-8"))
            append("&format=json")
        }
        val response = JsonHttp.get(url)
        val results = response.optJSONArray("results") ?: JSONArray()
        return buildList {
            for (index in 0 until results.length()) {
                val item = results.optJSONObject(index) ?: continue
                val sourceUrl = item.optString("url", "")
                if (sourceUrl.isNotBlank()) {
                    add(
                        SearchSource(
                            title = item.optString("title", "Untitled"),
                            url = sourceUrl,
                            snippet = item.optString("content", ""),
                        ),
                    )
                }
            }
        }.take(limit)
    }
}

class FallbackSearchProvider(
    private val primary: SearchProvider?,
    private val secondary: SearchProvider?,
) : SearchProvider {
    override val name: String = when {
        primary != null && secondary != null -> "fallback"
        primary != null -> primary.name
        secondary != null -> secondary.name
        else -> "none"
    }

    override fun search(query: String, limit: Int): List<SearchSource> {
        if (primary == null && secondary == null) return emptyList()
        val firstError = try {
            primary?.search(query, limit)?.takeIf { it.isNotEmpty() }?.let { return it }
            null
        } catch (error: Exception) {
            error
        }
        return try {
            secondary?.search(query, limit) ?: throw SearchBackendError("No search backend configured", firstError)
        } catch (error: Exception) {
            throw SearchBackendError("All search backends failed", error)
        }
    }
}

object JsonHttp {
    fun get(url: String, vararg headers: Pair<String, String>): JSONObject =
        request("GET", url, null, *headers)

    fun post(url: String, body: JSONObject, vararg headers: Pair<String, String>): JSONObject =
        request("POST", url, body.toString(), *headers)

    private fun request(
        method: String,
        url: String,
        body: String?,
        vararg headers: Pair<String, String>,
    ): JSONObject {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = method
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/json")
            headers.forEach { (key, value) -> connection.setRequestProperty(key, value) }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (status !in 200..299) throw SearchBackendError("Search request failed with HTTP $status")
            JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }
}
