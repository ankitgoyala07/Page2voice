package com.example.page2voice.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.page2voice.repository.SettingsRepo

class SettingsViewModel(val repo: SettingsRepo) : ViewModel() {

    var settings by mutableStateOf(repo.getSettings())
        private set

    fun getInitials(): String {
        val parts = settings.fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "U"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }

    fun syncProfile() {
        repo.syncFirebaseProfile { updated ->
            settings = updated
        }
    }

    fun syncSettings() {
        repo.syncFirebaseSettings { updated ->
            settings = updated
        }
    }

    fun updateProfile(fullName: String, email: String, callback: (Boolean, String) -> Unit) {
        repo.updateProfile(fullName, email) { success, msg ->
            settings = repo.getSettings()
            callback(success, msg)
        }
    }

    fun updateLanguage(language: String, callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repo.updateLanguage(language, callback)
        settings = repo.getSettings()
    }

    fun updateTheme(theme: String, callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repo.updateTheme(theme, callback)
        settings = repo.getSettings()
    }

    fun updateFontSize(fontSize: String, callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repo.updateFontSize(fontSize, callback)
        settings = repo.getSettings()
    }

    fun updateVoice(voice: String, callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repo.updateVoice(voice, callback)
        settings = repo.getSettings()
    }

    fun resetPreferences(callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repo.resetPreferences(callback)
        settings = repo.getSettings()
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        repo.logout(callback)
    }

    fun deleteAccount(password: String, reason: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAccount(password, reason, callback)
    }
}
