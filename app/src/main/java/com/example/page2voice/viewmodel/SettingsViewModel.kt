package com.example.page2voice.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.page2voice.repository.SettingsRepo

class SettingsViewModel(val repo: SettingsRepo) : ViewModel() {

    var settings by mutableStateOf(repo.getSettings())
        private set


    fun syncSettings() {
        repo.syncFirebaseSettings { updated ->
            settings = updated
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
