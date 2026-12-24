package com.example.page2voice.repository

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.page2voice.model.SettingsModel
import com.example.page2voice.model.UserModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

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

        var state by mutableStateOf(SettingsModel())
            private set

        private var loaded = false

        fun load(context: Context) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            state = SettingsModel(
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
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val usersRef = database.getReference("users")
    private val settingsRef = database.getReference("settings")
    private val userRepo: UserRepo = UserRepoImpl()
    private val scanRepo: ScanRepo = ScanRepoImpl()
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSettings(): SettingsModel {
        load(context)
        return state
    }

    override fun syncFirebaseProfile(callback: (SettingsModel) -> Unit) {
        load(context)
        val user = runCatching { auth.currentUser }.getOrNull()
        if (user == null) {
            callback(state)
            return
        }

        usersRef.child(user.uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val model = snapshot.getValue(UserModel::class.java)
                val name = model?.fullName?.ifBlank { null }
                    ?: user.displayName?.ifBlank { null }
                    ?: state.fullName
                val email = model?.email?.ifBlank { null }
                    ?: user.email?.ifBlank { null }
                    ?: state.email
                saveProfileLocal(name, email)
                callback(state)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(state)
            }
        })
    }

    override fun syncFirebaseSettings(callback: (SettingsModel) -> Unit) {
        load(context)
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid == null) {
            callback(state)
            return
        }

        settingsRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val language = snapshot.child("appLanguage").getValue(String::class.java) ?: state.appLanguage
                    val theme = snapshot.child("readingTheme").getValue(String::class.java) ?: state.readingTheme
                    val fontSize = snapshot.child("readingFontSize").getValue(String::class.java) ?: state.readingFontSize
                    val voice = snapshot.child("defaultVoice").getValue(String::class.java) ?: state.defaultVoice
                    val isPro = snapshot.child("isPro").getValue(Boolean::class.java) ?: state.isPro

                    state = state.copy(
                        isPro = isPro,
                        appLanguage = language,
                        readingTheme = theme,
                        readingFontSize = fontSize,
                        defaultVoice = voice
                    )
                    savePreferencesLocal()
                } else {
                    settingsRef.child(uid).setValue(state.toMap())
                }
                callback(state)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(state)
            }
        })
    }

    override fun updateProfile(fullName: String, email: String, callback: (Boolean, String) -> Unit) {
        saveProfileLocal(fullName, email)
        val user = runCatching { auth.currentUser }.getOrNull()
        if (user == null) {
            callback(true, "Profile updated locally")
            return
        }

        val updates = mapOf<String, Any?>(
            "userId" to user.uid,
            "fullName" to state.fullName,
            "email" to state.email
        )
        usersRef.child(user.uid).updateChildren(updates).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val profileUpdate = UserProfileChangeRequest.Builder()
                    .setDisplayName(state.fullName)
                    .build()
                user.updateProfile(profileUpdate)
                callback(true, "Profile updated")
            } else {
                callback(false, task.exception?.localizedMessage ?: "Failed to update profile")
            }
        }
    }

    override fun updateLanguage(language: String, callback: (Boolean, String) -> Unit) {
        state = state.copy(appLanguage = language)
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
        savePreferencesToFirebase("Language updated", callback)
    }

    override fun updateTheme(theme: String, callback: (Boolean, String) -> Unit) {
        state = state.copy(readingTheme = theme)
        prefs.edit().putString(KEY_THEME, theme).apply()
        savePreferencesToFirebase("Theme updated", callback)
    }

    override fun updateFontSize(fontSize: String, callback: (Boolean, String) -> Unit) {
        state = state.copy(readingFontSize = fontSize)
        prefs.edit().putString(KEY_FONT_SIZE, fontSize).apply()
        savePreferencesToFirebase("Font size updated", callback)
    }

    override fun updateVoice(voice: String, callback: (Boolean, String) -> Unit) {
        state = state.copy(defaultVoice = voice)
        prefs.edit().putString(KEY_VOICE, voice).apply()
        savePreferencesToFirebase("Default voice updated", callback)
    }

    override fun resetPreferences(callback: (Boolean, String) -> Unit) {
        state = state.copy(
            appLanguage = "English (US)",
            readingTheme = "Light",
            readingFontSize = "Medium (16sp)",
            defaultVoice = "Natural James (US)"
        )
        savePreferencesLocal()
        savePreferencesToFirebase("Preferences reset", callback)
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        userRepo.logout { success, msg ->
            clearLocalData()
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
                    val uid = currentUser.uid
                    runCatching {
                        database.getReference("deletion_feedback").push().setValue(
                            mapOf("userId" to uid, "reason" to reason, "timestamp" to System.currentTimeMillis())
                        )
                    }
                    settingsRef.child(uid).removeValue()
                    usersRef.child(uid).removeValue().addOnCompleteListener {
                        currentUser.delete()
                            .addOnSuccessListener {
                                clearLocalData()
                                callback(true, "Account deleted")
                            }
                            .addOnFailureListener { e ->
                                callback(false, e.localizedMessage ?: "Failed to delete account")
                            }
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

    private fun savePreferencesLocal() {
        prefs.edit()
            .putString(KEY_LANGUAGE, state.appLanguage)
            .putString(KEY_THEME, state.readingTheme)
            .putString(KEY_FONT_SIZE, state.readingFontSize)
            .putString(KEY_VOICE, state.defaultVoice)
            .apply()
    }

    private fun savePreferencesToFirebase(successMsg: String, callback: (Boolean, String) -> Unit) {
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid == null) {
            callback(true, successMsg)
            return
        }
        settingsRef.child(uid).updateChildren(state.toMap()).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, successMsg)
            } else {
                callback(false, task.exception?.localizedMessage ?: "Failed to sync settings")
            }
        }
    }

    private fun clearLocalData() {
        scanRepo.clearAll()
        prefs.edit().clear().apply()
        loaded = false
        state = SettingsModel()
    }
}
