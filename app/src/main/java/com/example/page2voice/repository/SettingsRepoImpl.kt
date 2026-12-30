package com.example.page2voice.repository

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.page2voice.model.SettingsModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SettingsRepoImpl(private val context: Context) : SettingsRepo {

    companion object {
        private const val PREFS_NAME = "page2voice_settings"

        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_THEME = "reading_theme"
        private const val KEY_FONT_SIZE = "reading_font_size"
        private const val KEY_VOICE = "default_voice"

        val languageOptions = listOf("English (US)", "English (UK)", "नेपाली (Nepali)", "हिन्दी (Hindi)")
        val themeOptions = listOf("Light", "Dark", "Sepia", "System")
        val fontSizeOptions = listOf("Small (14sp)", "Medium (16sp)", "Large (18sp)", "Extra Large (20sp)")
        val voiceOptions = listOf("Natural James (US)", "Clara Warm (UK)", "Aarav Clear (IN)", "Maya Studio (US)")

        var state by mutableStateOf(SettingsModel())
            private set

        private var loaded = false

        fun load(context: Context) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            state = SettingsModel(

                appLanguage = prefs.getString(KEY_LANGUAGE, "English (US)") ?: "English (US)",
                readingTheme = prefs.getString(KEY_THEME, "Light") ?: "Light",
                readingFontSize = prefs.getString(KEY_FONT_SIZE, "Medium (16sp)") ?: "Medium (16sp)",
                defaultVoice = prefs.getString(KEY_VOICE, "Natural James (US)") ?: "Natural James (US)"
            )
            loaded = true
        }
    }

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val userRepo: UserRepo = UserRepoImpl()
    private val scanRepo: ScanRepo = ScanRepoImpl()
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSettings(): SettingsModel {
        load(context)
        return state
    }


    override fun updateLanguage(language: String) {
        state = state.copy(appLanguage = language)
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
    }

    override fun updateTheme(theme: String) {
        state = state.copy(readingTheme = theme)
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    override fun updateFontSize(fontSize: String) {
        state = state.copy(readingFontSize = fontSize)
        prefs.edit().putString(KEY_FONT_SIZE, fontSize).apply()
    }

    override fun updateVoice(voice: String) {
        state = state.copy(defaultVoice = voice)
        prefs.edit().putString(KEY_VOICE, voice).apply()
    }

    override fun resetPreferences() {
        state = state.copy(
            appLanguage = "English (US)",
            readingTheme = "Light",
            readingFontSize = "Medium (16sp)",
            defaultVoice = "Natural James (US)"
        )
        prefs.edit()
            .putString(KEY_LANGUAGE, state.appLanguage)
            .putString(KEY_THEME, state.readingTheme)
            .putString(KEY_FONT_SIZE, state.readingFontSize)
            .putString(KEY_VOICE, state.defaultVoice)
            .apply()
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        userRepo.logout { success, msg ->
            scanRepo.clearAll()
            callback(success, msg)
        }
    }

    override fun deleteAccount(password: String, reason: String, callback: (Boolean, String) -> Unit) {
        val currentUser = runCatching { auth.currentUser }.getOrNull()
        val email = currentUser?.email

        if (currentUser != null && !email.isNullOrBlank()) {
            val credential = EmailAuthProvider.getCredential(email, password)
            currentUser.reauthenticate(credential)
                .addOnSuccessListener {
                    runCatching {
                        FirebaseDatabase.getInstance().getReference("deletion_feedback").push().setValue(
                            mapOf("userId" to currentUser.uid, "reason" to reason, "timestamp" to System.currentTimeMillis())
                        )
                    }
                    userRepo.deleteUser(currentUser.uid) { _, _ -> }
                    currentUser.delete()
                        .addOnSuccessListener {
                            clearLocalData()
                            callback(true, "Account deleted")
                        }
                        .addOnFailureListener { e ->
                            callback(false, e.localizedMessage ?: "Failed to delete account")
                        }
                }
                .addOnFailureListener {
                    callback(false, "Incorrect password. Please try again.")
                }
        } else {
            clearLocalData()
            callback(true, "Account deleted")
        }
    }


    private fun clearLocalData() {
        scanRepo.clearAll()
        prefs.edit().clear().apply()
        loaded = false
        state = SettingsModel()
    }
}
