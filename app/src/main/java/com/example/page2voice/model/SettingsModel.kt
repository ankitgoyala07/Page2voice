package com.example.page2voice.model

data class SettingsModel(
    val fullName: String = "Manish Maharjan",
    val email: String = "manish@example.com",
    val isPro: Boolean = true,
    val appLanguage: String = "English (US)",
    val readingTheme: String = "Light",
    val readingFontSize: String = "Medium (16sp)",
    val defaultVoice: String = "Natural James (US)"
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "isPro" to isPro,
            "appLanguage" to appLanguage,
            "readingTheme" to readingTheme,
            "readingFontSize" to readingFontSize,
            "defaultVoice" to defaultVoice
        )
    }
}
