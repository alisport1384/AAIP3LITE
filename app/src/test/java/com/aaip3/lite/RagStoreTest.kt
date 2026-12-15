package com.aaip3.lite

import com.aaip3.lite.rag.LocalJsonlRagStore
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class RagStoreTest {
    @Test
    fun proposesApprovesAndRetrieves() {
        val file = File.createTempFile("aaip3-knowledge", ".jsonl")
        file.deleteOnExit()
        val store = LocalJsonlRagStore(file)
        val proposed = store.propose("Qwen3 is a small language model.", "technical", "https://example.com/qwen")
        assertEquals(0, store.retrieve("Qwen3 model", 5, false).size)
        store.approve(proposed.id)
        val result = store.retrieve("Qwen3 model", 5, false)
        assertEquals(1, result.size)
        assertEquals(proposed.id, result.first().id)
    }
}
