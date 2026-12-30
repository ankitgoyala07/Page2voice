package com.example.page2voice.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.SettingsModel
import com.example.page2voice.repository.SettingsRepo

class SettingsViewModel(val repo: SettingsRepo) : ViewModel() {

    var settings by mutableStateOf(repo.getSettings())
        private set


    fun updateLanguage(language: String) {
        repo.updateLanguage(language)
        settings = repo.getSettings()
    }

    fun updateTheme(theme: String) {
        repo.updateTheme(theme)
        settings = repo.getSettings()
    }

    fun updateFontSize(fontSize: String) {
        repo.updateFontSize(fontSize)
        settings = repo.getSettings()
    }

    fun updateVoice(voice: String) {
        repo.updateVoice(voice)
        settings = repo.getSettings()
    }

    fun resetPreferences() {
        repo.resetPreferences()
        settings = repo.getSettings()
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        repo.logout(callback)
    }

    fun deleteAccount(password: String, reason: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAccount(password, reason, callback)
    }
}
