package com.example.page2voice.repository

import android.content.Context
import android.net.Uri

interface ProfileImageRepo {

    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (String?) -> Unit
    )

    fun getFileNameFromUri(context: Context,
                           imageUri: Uri): String?
}
