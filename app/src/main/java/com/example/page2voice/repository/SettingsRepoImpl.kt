package com.example.page2voice.repository

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.page2voice.model.AppSettingsState
import com.example.page2voice.model.UserModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SettingsRepoImpl(private val context: Context) : SettingsRepo {

    companion object {
        private const val PREFS_NAME = "page2voice_settings"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_THEME = "reading_theme"
        private const val KEY_FONT_SIZE = "reading_font_size"
        private const val KEY_VOICE = "default_voice"

        val languageOptions = listOf("English (US)", "English (UK)", "नेपाली (Nepali)", "हिन्दी (Hindi)")
        val themeOptions = listOf("Light", "Dark", "Sepia", "System")
        val fontSizeOptions = listOf("Small (14sp)", "Medium (16sp)", "Large (18sp)", "Extra Large (20sp)")
        val voiceOptions = listOf("Natural James (US)", "Clara Warm (UK)", "Aarav Clear (IN)", "Maya Studio (US)")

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
    }

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val userRepo: UserRepo = UserRepoImpl()
    private val scanRepo: ScanRepo = ScanRepoImpl()
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSettings(): AppSettingsState {
        load(context)
        return state
    }

    override fun syncFirebaseProfile(callback: (AppSettingsState) -> Unit) {
        load(context)
        val user = runCatching { auth.currentUser }.getOrNull()
        if (user == null) {
            callback(state)
            return
        }
        userRepo.getUserById(user.uid) { success, _, model ->
            if (success && model != null) {
                val name = model.fullName.ifBlank { user.displayName ?: state.fullName }
                val email = model.email.ifBlank { user.email ?: state.email }
                saveProfileLocal(name, email)
            } else if (!user.email.isNullOrBlank()) {
                saveProfileLocal(user.displayName ?: state.fullName, user.email!!)
            }
            callback(state)
        }
    }

    override fun updateProfile(fullName: String, email: String, callback: (Boolean, String) -> Unit) {
        saveProfileLocal(fullName, email)
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid != null) {
            userRepo.editProfile(uid, UserModel(userId = uid, email = email, fullName = fullName)) { _, _ -> }
        }
        callback(true, "Profile updated")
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

    private fun saveProfileLocal(fullName: String, email: String) {
        val cleanName = fullName.trim().ifEmpty { state.fullName }
        val cleanEmail = email.trim().ifEmpty { state.email }
        state = state.copy(fullName = cleanName, email = cleanEmail)
        prefs.edit().putString(KEY_FULL_NAME, cleanName).putString(KEY_EMAIL, cleanEmail).apply()
    }

    private fun clearLocalData() {
        scanRepo.clearAll()
        prefs.edit().clear().apply()
        loaded = false
        state = AppSettingsState()
    }
}
