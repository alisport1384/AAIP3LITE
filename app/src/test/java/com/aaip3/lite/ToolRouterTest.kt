package com.aaip3.lite

import com.aaip3.lite.rag.LocalJsonlRagStore
import com.aaip3.lite.tools.ToolRouter
import com.aaip3.lite.translation.LocalTranslationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class ToolRouterTest {
    @Test
    fun rejectsToolsOutsideAllowlist() {
        val file = File.createTempFile("aaip3-knowledge", ".jsonl")
        file.deleteOnExit()
        val router = ToolRouter(LocalJsonlRagStore(file), LocalTranslationEngine())
        val result = router.execute("bash", mapOf("command" to "rm -rf /"))
        assertFalse(result.ok)
        assertEquals("Tool is not allowlisted", result.error)
    }
}
