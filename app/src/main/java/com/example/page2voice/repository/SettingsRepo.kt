package com.example.page2voice.repository

import com.example.page2voice.model.SettingsModel

interface SettingsRepo {
    fun getSettings(): SettingsModel
    fun syncFirebaseProfile(callback: (SettingsModel) -> Unit)
    fun syncFirebaseSettings(callback: (SettingsModel) -> Unit)
    fun updateProfile(fullName: String, email: String, callback: (Boolean, String) -> Unit)
    fun updateLanguage(language: String, callback: (Boolean, String) -> Unit = { _, _ -> })
    fun updateTheme(theme: String, callback: (Boolean, String) -> Unit = { _, _ -> })
    fun updateFontSize(fontSize: String, callback: (Boolean, String) -> Unit = { _, _ -> })
    fun updateVoice(voice: String, callback: (Boolean, String) -> Unit = { _, _ -> })
    fun resetPreferences(callback: (Boolean, String) -> Unit = { _, _ -> })
    fun logout(callback: (Boolean, String) -> Unit)
    fun deleteAccount(password: String, reason: String, callback: (Boolean, String) -> Unit)
}
