package com.aaip3.lite.translation

import com.aaip3.lite.model.TranslationResult

interface TranslationEngine {
    val name: String
    fun translate(text: String, sourceLanguage: String, targetLanguage: String): TranslationResult
}

class LocalTranslationEngine : TranslationEngine {
    override val name: String = "local-phrase-model"

    private val faToEn = mapOf(
        "سلام" to "hello",
        "خوبی" to "how are you",
        "چطور" to "how",
        "هست" to "is",
        "هستید" to "are",
        "چیست" to "what is",
        "کیست" to "who is",
        "کجاست" to "where is",
        "چرا" to "why",
        "زمان" to "time",
        "تاریخ" to "date",
        "مدل" to "model",
        "جستجو" to "search",
        "ترجمه" to "translation",
        "پاسخ" to "answer",
        "منبع" to "source",
        "اینترنت" to "internet",
        "رایگان" to "free",
    )

    private val enToFa = faToEn.entries.associate { (fa, en) -> en to fa }

    override fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
    ): TranslationResult {
        val normalized = text.trim()
        if (normalized.isEmpty()) {
            return TranslationResult("", name, sourceLanguage, targetLanguage)
        }
        val translated = when {
            sourceLanguage.equals("fa", ignoreCase = true) &&
                targetLanguage.equals("en", ignoreCase = true) -> replaceWords(normalized, faToEn)
            sourceLanguage.equals("en", ignoreCase = true) &&
                targetLanguage.equals("fa", ignoreCase = true) -> replaceWords(normalized, enToFa)
            else -> normalized
        }
        return TranslationResult(translated, name, sourceLanguage, targetLanguage)
    }

    private fun replaceWords(text: String, dictionary: Map<String, String>): String {
        val pattern = dictionary.keys
            .sortedByDescending { it.length }
            .joinToString("|") { Regex.escape(it) }
        if (pattern.isEmpty()) return text
        return Regex("(?iu)\\b($pattern)\\b").replace(text) { match ->
            dictionary[match.value.lowercase()] ?: match.value
        }
    }
}
