package com.aaip3.lite

import android.content.Context
import android.os.Build
import com.aaip3.lite.agent.AgentCoordinator
import com.aaip3.lite.engine.FallbackModelRuntime
import com.aaip3.lite.engine.GgufModelManager
import com.aaip3.lite.engine.LocalReasoningEngine
import com.aaip3.lite.engine.LlamaCppModelRuntime
import com.aaip3.lite.rag.LocalJsonlRagStore
import com.aaip3.lite.search.FallbackSearchProvider
import com.aaip3.lite.search.SearxngSearchProvider
import com.aaip3.lite.search.SearchProvider
import com.aaip3.lite.search.TavilySearchProvider
import com.aaip3.lite.tools.ToolRouter
import com.aaip3.lite.translation.LocalTranslationEngine
import java.io.File

class SettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences("aaip3lite", Context.MODE_PRIVATE)

    var tavilyApiKey: String
        get() = preferences.getString("tavily_api_key", "").orEmpty()
        set(value) = preferences.edit().putString("tavily_api_key", value.trim()).apply()

    var searxngUrl: String
        get() = preferences.getString("searxng_url", "").orEmpty()
        set(value) = preferences.edit().putString("searxng_url", value.trim()).apply()
}

class AppGraph(context: Context) {
    val settings = SettingsStore(context)
    val translation = LocalTranslationEngine()
    val isArm64: Boolean = Build.SUPPORTED_ABIS.contains("arm64-v8a")
    val modelManager = GgufModelManager(
        context,
        if (isArm64) GgufModelManager.ARM64_MODEL else GgufModelManager.ARMV7_MODEL,
    )
    val reasoning = LocalReasoningEngine(
        if (isArm64) {
            LlamaCppModelRuntime(modelManager)
        } else {
            LlamaCppModelRuntime(modelManager)
        },
    )
    val rag = LocalJsonlRagStore(File(context.filesDir, "knowledge.jsonl"))
    val tools = ToolRouter(rag, translation)

    fun searchProvider(): SearchProvider {
        val tavily = settings.tavilyApiKey.takeIf { it.isNotBlank() }?.let(::TavilySearchProvider)
        val searxng = settings.searxngUrl.takeIf { it.isNotBlank() }?.let(::SearxngSearchProvider)
        return FallbackSearchProvider(tavily, searxng)
    }

    fun coordinator(): AgentCoordinator =
        AgentCoordinator(reasoning, translation, searchProvider(), rag, tools)
}
