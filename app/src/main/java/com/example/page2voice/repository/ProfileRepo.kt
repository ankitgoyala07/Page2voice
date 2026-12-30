package com.example.page2voice.repository

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.page2voice.model.UserModel
import com.google.firebase.auth.FirebaseAuth

object ProfileRepo {
    private const val PREFS_NAME = "page2voice_settings"
    private const val KEY_FULL_NAME = "full_name"
    private const val KEY_EMAIL = "email"

    var profile by mutableStateOf(UserModel())
        private set

    fun load(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        profile = profile.copy(
            fullName = prefs.getString(KEY_FULL_NAME, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: ""
        )
    }

    fun sync(context: Context) {
        load(context)
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        UserRepoImpl().getUserById(currentUser.uid) { success, _, user ->
            if (success && user != null) {
                saveLocal(context, user.copy(email = user.email.ifBlank { currentUser.email.orEmpty() }))
            }
        }
    }

    fun updateName(context: Context, name: String, callback: (Boolean, String) -> Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null || name.isBlank()) {
            callback(false, "Could not update profile")
            return
        }
        val updated = profile.copy(
            userId = currentUser.uid,
            email = profile.email.ifBlank { currentUser.email.orEmpty() },
            fullName = name.trim()
        )
        UserRepoImpl().editProfile(currentUser.uid, updated) { success, message ->
            if (success) saveLocal(context, updated)
            callback(success, message)
        }
    }

    private fun saveLocal(context: Context, user: UserModel) {
        profile = user
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_FULL_NAME, user.fullName)
            .putString(KEY_EMAIL, user.email)
            .apply()
    }
}
