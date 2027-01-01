package com.example.page2voice.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.UserModel
import com.example.page2voice.repository.ProfileRepo

class ProfileViewModel : ViewModel() {
    val profile: UserModel
        get() = ProfileRepo.profile

    fun loadProfile(context: Context) {
        ProfileRepo.sync(context.applicationContext)
    }

    fun updateName(context: Context, name: String, callback: (Boolean, String) -> Unit) {
        ProfileRepo.updateName(context.applicationContext, name, callback)
    }
}
