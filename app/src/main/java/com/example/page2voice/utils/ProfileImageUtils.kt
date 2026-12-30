package com.example.page2voice.utils

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class ProfileImageUtils(activity: ComponentActivity, onImageSelected: (Uri) -> Unit) {
    private val picker = activity.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onImageSelected(uri)
    }

    fun launchImagePicker() {
        picker.launch("image/*")
    }
}
