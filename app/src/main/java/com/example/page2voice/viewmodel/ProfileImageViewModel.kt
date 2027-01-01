package com.example.page2voice.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.page2voice.repository.ProfileImageRepo
import com.example.page2voice.repository.ProfileImageRepoImpl
import com.example.page2voice.repository.ProfileRepo

class ProfileImageViewModel : ViewModel() {
    private val repo: ProfileImageRepo = ProfileImageRepoImpl()

    var selectedImage by mutableStateOf<Uri?>(null)
        private set

    var uploading by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    fun uploadImage(context: Context, uri: Uri) {
        if (uploading) return
        val appContext = context.applicationContext
        selectedImage = uri
        uploading = true
        repo.uploadImage(appContext, uri) { imageUrl ->
            if (imageUrl.isNullOrBlank()) {
                finishUpload("Could not upload profile photo")
            } else {
                ProfileRepo.updateImage(appContext, imageUrl) { _, resultMessage ->
                    finishUpload(resultMessage)
                }
            }
        }
    }

    private fun finishUpload(resultMessage: String) {
        selectedImage = null
        uploading = false
        message = resultMessage
    }

    fun clearMessage() {
        message = null
    }
}
