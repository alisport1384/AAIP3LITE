package com.aaip3.lite.evaluation

import com.aaip3.lite.model.AgentTrace
import com.aaip3.lite.model.QualityReport

object QualityEvaluator {
    fun evaluate(trace: AgentTrace): QualityReport {
        val issues = mutableListOf<String>()
        if (trace.answer.isBlank()) issues += "answer is blank"
        if (trace.answer.length < 20) issues += "answer is too short"
        if (trace.sources.isNotEmpty() && trace.citations.isEmpty()) issues += "sources exist without citations"
        if (trace.citations.any { !it.startsWith("http") }) issues += "citation is not a URL"
        if (trace.tools.any { !it.ok && it.error != "Tool is not allowlisted" }) {
            issues += "one or more tool calls failed"
        }
        val score = 1.0 - issues.size * 0.2
        return QualityReport(
            score = score.coerceIn(0.0, 1.0),
            passed = issues.isEmpty(),
            issues = issues,
        )
    }
}
