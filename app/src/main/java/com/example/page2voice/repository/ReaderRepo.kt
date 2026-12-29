package com.example.page2voice.repository

import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.ReadingProgressModel

interface ReaderRepo {
    fun getDocument(documentId: String, callback: (Boolean, String, DocumentModel?) -> Unit)
    fun getProgress(documentId: String, callback: (Boolean, String, ReadingProgressModel) -> Unit)
    fun saveProgress(documentId: String, progress: ReadingProgressModel, callback: (Boolean, String) -> Unit)
}