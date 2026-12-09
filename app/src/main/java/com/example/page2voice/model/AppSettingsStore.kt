package com.example.page2voice.model

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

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

object AppSettingsStore {
    private const val PREFS_NAME = "page2voice_settings"
    private const val KEY_FULL_NAME = "full_name"
    private const val KEY_EMAIL = "email"
    private const val KEY_LANGUAGE = "app_language"
    private const val KEY_THEME = "reading_theme"
    private const val KEY_FONT_SIZE = "reading_font_size"
    private const val KEY_VOICE = "default_voice"

    val languageOptions = listOf(
        "English (US)",
        "English (UK)",
        "नेपाली (Nepali)",
        "हिन्दी (Hindi)"
    )

    val themeOptions = listOf(
        "Light",
        "Dark",
        "Sepia",
        "System"
    )

    val fontSizeOptions = listOf(
        "Small (14sp)",
        "Medium (16sp)",
        "Large (18sp)",
        "Extra Large (20sp)"
    )

    val voiceOptions = listOf(
        "Natural James (US)",
        "Clara Warm (UK)",
        "Aarav Clear (IN)",
        "Maya Studio (US)"
    )

    var state by mutableStateOf(AppSettingsState())
        private set

    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        state = AppSettingsState(
            fullName = prefs.getString(KEY_FULL_NAME, "Manish Maharjan") ?: "Manish Maharjan",
            email = prefs.getString(KEY_EMAIL, "manish@example.com") ?: "manish@example.com",
            isPro = true,
            appLanguage = prefs.getString(KEY_LANGUAGE, "English (US)") ?: "English (US)",
            readingTheme = prefs.getString(KEY_THEME, "Light") ?: "Light",
            readingFontSize = prefs.getString(KEY_FONT_SIZE, "Medium (16sp)") ?: "Medium (16sp)",
            defaultVoice = prefs.getString(KEY_VOICE, "Natural James (US)") ?: "Natural James (US)"
        )
        loaded = true
    }

    fun updateProfile(context: Context, fullName: String, email: String) {
        val cleanName = fullName.trim().ifEmpty { state.fullName }
        val cleanEmail = email.trim().ifEmpty { state.email }
        state = state.copy(fullName = cleanName, email = cleanEmail)
        prefs(context).edit()
            .putString(KEY_FULL_NAME, cleanName)
            .putString(KEY_EMAIL, cleanEmail)
            .apply()
    }

    fun updateLanguage(context: Context, language: String) {
        state = state.copy(appLanguage = language)
        prefs(context).edit().putString(KEY_LANGUAGE, language).apply()
    }

    fun updateReadingTheme(context: Context, theme: String) {
        state = state.copy(readingTheme = theme)
        prefs(context).edit().putString(KEY_THEME, theme).apply()
    }

    fun updateFontSize(context: Context, fontSize: String) {
        state = state.copy(readingFontSize = fontSize)
        prefs(context).edit().putString(KEY_FONT_SIZE, fontSize).apply()
    }

    fun updateDefaultVoice(context: Context, voice: String) {
        state = state.copy(defaultVoice = voice)
        prefs(context).edit().putString(KEY_VOICE, voice).apply()
    }

    fun resetPreferences(context: Context) {
        state = state.copy(
            appLanguage = "English (US)",
            readingTheme = "Light",
            readingFontSize = "Medium (16sp)",
            defaultVoice = "Natural James (US)"
        )
        prefs(context).edit()
            .putString(KEY_LANGUAGE, state.appLanguage)
            .putString(KEY_THEME, state.readingTheme)
            .putString(KEY_FONT_SIZE, state.readingFontSize)
            .putString(KEY_VOICE, state.defaultVoice)
            .apply()
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
        loaded = false
        state = AppSettingsState()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
