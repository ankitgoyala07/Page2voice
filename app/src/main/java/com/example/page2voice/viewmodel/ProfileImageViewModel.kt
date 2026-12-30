package com.example.page2voice.viewmodel
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.page2voice.repository.CommonRepository

class ProfileImageViewModel(val repo: ProfileViewModel) : ViewModel() {

    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (String?) -> Unit
    ){
        repo.uploadProfileImage(context,imageUri,callback)
    }
}