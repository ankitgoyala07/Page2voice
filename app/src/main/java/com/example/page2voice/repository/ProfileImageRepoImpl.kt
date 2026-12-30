package com.example.page2voice.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.util.Log
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import java.util.concurrent.Executors

class ProfileImageRepoImpl : ProfileImageRepo {
    private val cloudinary = Cloudinary(
        mapOf(
            "cloud_name" to "qol3zwwb",
            "api_key" to "264456657567583",
            "api_secret" to "dOAHE3vZMo9axk_LzbFU_ASI6bE"
        )
    )
    override fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        val executor = Executors.newSingleThreadExecutor()
        executor.execute {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                    ?: throw IllegalArgumentException("Could not open selected image")
                val response = inputStream.use {
                    cloudinary.uploader().upload(it, ObjectUtils.asMap("resource_type", "image"))
                }
                val imageUrl = response["secure_url"] as? String
                if (imageUrl.isNullOrBlank()) {
                    Log.w("ProfileImageUpload", "Upload response did not contain a secure URL")
                }

                Handler(Looper.getMainLooper()).post {
                    callback(imageUrl)
                }

            } catch (e: Exception) {
                Log.e("ProfileImageUpload", "Profile photo upload failed", e)
                Handler(Looper.getMainLooper()).post {
                    callback(null)
                }
            } finally {
                executor.shutdown()
            }
        }
    }

    override fun getFileNameFromUri(context: Context, imageUri: Uri): String? {
        var fileName: String? = null
        val cursor: Cursor? = context.contentResolver.query(imageUri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = it.getString(nameIndex)
                }
            }
        }
        return fileName
    }
}
