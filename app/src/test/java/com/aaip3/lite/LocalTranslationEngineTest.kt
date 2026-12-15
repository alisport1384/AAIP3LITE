package com.aaip3.lite

import com.aaip3.lite.translation.LocalTranslationEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalTranslationEngineTest {
    private val engine = LocalTranslationEngine()

    @Test
    fun translatesCommonPersianWords() {
        val result = engine.translate("سلام مدل جستجو", "fa", "en")
        assertEquals("hello model search", result.text)
        assertEquals("local-phrase-model", result.engine)
    }

    @Test
    fun preservesUnknownText() {
        val result = engine.translate("AAIP3LITE", "fa", "en")
        assertEquals("AAIP3LITE", result.text)
    }
}
