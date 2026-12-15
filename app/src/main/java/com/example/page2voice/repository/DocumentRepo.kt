package com.example.page2voice.repository

import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel

interface DocumentRepo {
    fun createDocument(
        document: DocumentModel,
        pages: List<PageModel>,
        callback: (Boolean, String, String?) -> Unit
    )


    fun getPages(
        documentId: String,
        callback: (Boolean, String, List<PageModel>) -> Unit
    )


    fun updateLanguage(documentId: String, language: String, callback: (Boolean, String) -> Unit)
    fun updateStatus(documentId: String, status: String, callback: (Boolean, String) -> Unit)
    fun savePageOcr(documentId: String, pageId: String, text: String, callback: (Boolean, String) -> Unit)
    fun markPageFailed(documentId: String, pageId: String, reason: String, callback: (Boolean, String) -> Unit)
}