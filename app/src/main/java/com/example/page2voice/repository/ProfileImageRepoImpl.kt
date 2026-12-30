package com.example.page2voice.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import java.util.concurrent.Executors

class ProfileImageRepoImpl : ProfileImageRepo {
    private val cloudinary = Cloudinary(
        mapOf(
            "cloud_name" to "replace with yours....",
            "api_key" to "replace with yours....",
            "api_secret" to "replace with yours...."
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

                Handler(Looper.getMainLooper()).post {
                    callback(imageUrl)
                }

            } catch (e: Exception) {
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
