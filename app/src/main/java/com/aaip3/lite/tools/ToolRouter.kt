package com.aaip3.lite.tools

import com.aaip3.lite.model.ToolResult
import com.aaip3.lite.rag.RagStore
import com.aaip3.lite.translation.TranslationEngine

class ToolRouter(
    private val rag: RagStore,
    private val translation: TranslationEngine,
) {
    fun execute(name: String, arguments: Map<String, String>): ToolResult {
        return try {
            when (name) {
                "rag_retrieve" -> {
                    val result = rag.retrieve(arguments.getValue("query"), 5, true)
                    ToolResult(name, true, result.joinToString("\n") { "${it.id}: ${it.text}" })
                }
                "translate" -> {
                    val result = translation.translate(
                        arguments.getValue("text"),
                        arguments.getValue("source_language"),
                        arguments.getValue("target_language"),
                    )
                    ToolResult(name, true, result.text)
                }
                "calculate" -> calculate(arguments.getValue("expression"))
                else -> ToolResult(name, false, "", "Tool is not allowlisted")
            }
        } catch (error: Exception) {
            ToolResult(name, false, "", error.message ?: "Tool execution failed")
        }
    }

    private fun calculate(expression: String): ToolResult {
        val normalized = expression.replace(" ", "")
        val match = Regex("(-?\\d+(?:\\.\\d+)?)([+\\-*/])(-?\\d+(?:\\.\\d+)?)").matchEntire(normalized)
            ?: return ToolResult("calculate", false, "", "Only one basic operation is allowed")
        val left = match.groupValues[1].toDouble()
        val operator = match.groupValues[2]
        val right = match.groupValues[3].toDouble()
        val value = when (operator) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> if (right == 0.0) return ToolResult("calculate", false, "", "Division by zero") else left / right
            else -> return ToolResult("calculate", false, "", "Unsupported operator")
        }
        return ToolResult("calculate", true, value.toString())
    }
}
