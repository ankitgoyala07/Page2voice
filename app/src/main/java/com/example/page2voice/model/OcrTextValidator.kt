package com.example.page2voice.model

object OcrTextValidator {
    fun isReadable(text: String, language: String): Boolean {
        val nepali = text.count { it in '\u0900'..'\u097F' && it !in '\u0964'..'\u096F' }
        val english = text.count { it in 'a'..'z' || it in 'A'..'Z' }
        val total = nepali + english
        if (total == 0) return false

        return when (language) {
            "ne" -> nepali * 2 > total
            "en" -> english * 2 > total
            else -> false
        }
    }
}