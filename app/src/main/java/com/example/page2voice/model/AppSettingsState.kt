package com.example.page2voice.model

data class AppSettingsState(
    val fullName: String = "Manish Maharjan",
    val email: String = "manish@example.com",
    val isPro: Boolean = true,
    val appLanguage: String = "English (US)",
    val readingTheme: String = "Light",
    val readingFontSize: String = "Medium (16sp)",
    val defaultVoice: String = "Natural James (US)"
) {
    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "U"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }

    val fontSizeSp: Float
        get() = when {
            readingFontSize.contains("14") -> 14f
            readingFontSize.contains("18") -> 18f
            readingFontSize.contains("20") -> 20f
            else -> 16f
        }
}
