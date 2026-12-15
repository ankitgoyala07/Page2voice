package com.example.page2voice.repository

import android.content.Context
import com.example.page2voice.model.AppSettingsState
import com.example.page2voice.model.UserModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SettingsRepoImpl(private val context: Context) : SettingsRepo {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val userRepo: UserRepo = UserRepoImpl()

    override fun getSettings(): AppSettingsState {
        AppSettingsStore.load(context)
        return AppSettingsStore.state
    }

    override fun syncFirebaseProfile(callback: (AppSettingsState) -> Unit) {
        AppSettingsStore.load(context)
        val user = runCatching { auth.currentUser }.getOrNull()
        if (user == null) {
            callback(AppSettingsStore.state)
            return
        }
        userRepo.getUserById(user.uid) { success, _, model ->
            if (success && model != null) {
                val name = model.fullName.ifBlank { user.displayName ?: AppSettingsStore.state.fullName }
                val email = model.email.ifBlank { user.email ?: AppSettingsStore.state.email }
                AppSettingsStore.updateProfile(context, name, email)
            } else if (!user.email.isNullOrBlank()) {
                AppSettingsStore.updateProfile(
                    context,
                    user.displayName ?: AppSettingsStore.state.fullName,
                    user.email!!
                )
            }
            callback(AppSettingsStore.state)
        }
    }

    override fun updateProfile(fullName: String, email: String, callback: (Boolean, String) -> Unit) {
        AppSettingsStore.updateProfile(context, fullName, email)
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid != null) {
            userRepo.editProfile(uid, UserModel(userId = uid, email = email, fullName = fullName)) { _, _ -> }
        }
        callback(true, "Profile updated")
    }

    override fun updateLanguage(language: String) = AppSettingsStore.updateLanguage(context, language)
    override fun updateTheme(theme: String) = AppSettingsStore.updateReadingTheme(context, theme)
    override fun updateFontSize(fontSize: String) = AppSettingsStore.updateFontSize(context, fontSize)
    override fun updateVoice(voice: String) = AppSettingsStore.updateDefaultVoice(context, voice)
    override fun resetPreferences() = AppSettingsStore.resetPreferences(context)

    override fun logout(callback: (Boolean, String) -> Unit) {
        userRepo.logout { success, msg ->
            ScanSessionStore.clearAll()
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
                            ScanSessionStore.clearAll()
                            AppSettingsStore.clearAll(context)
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
            ScanSessionStore.clearAll()
            AppSettingsStore.clearAll(context)
            callback(true, "Account deleted")
        }
    }
}
