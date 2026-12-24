package com.example.page2voice.repository

import android.content.Context
import android.net.Uri
import com.example.page2voice.model.DocumentCard

interface HomeRepo {
    fun getCurrentUserFirstName(callback: (String) -> Unit)
    fun observeDocuments(callback: (Boolean, String, List<DocumentCard>) -> Unit)
    fun stopObserving()
    fun uploadPdfDocument(context: Context, uri: Uri, callback: (Boolean, String) -> Unit)
    fun updatePlaybackState(documentId: String, isNowPlaying: Boolean, callback: (Boolean, String) -> Unit = { _, _ -> })
    fun deleteDocument(documentId: String, callback: (Boolean, String) -> Unit)
}
