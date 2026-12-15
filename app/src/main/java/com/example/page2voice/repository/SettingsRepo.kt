package com.example.page2voice.repository

import com.example.page2voice.model.AppSettingsState

interface SettingsRepo {
    fun getSettings(): AppSettingsState
    fun syncFirebaseProfile(callback: (AppSettingsState) -> Unit)
    fun updateProfile(fullName: String, email: String, callback: (Boolean, String) -> Unit)
    fun updateLanguage(language: String)
    fun updateTheme(theme: String)
    fun updateFontSize(fontSize: String)
    fun updateVoice(voice: String)
    fun resetPreferences()
    fun logout(callback: (Boolean, String) -> Unit)
    fun deleteAccount(password: String, reason: String, callback: (Boolean, String) -> Unit)
}
