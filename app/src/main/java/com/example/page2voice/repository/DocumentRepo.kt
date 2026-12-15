package com.example.page2voice.repository

import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel

interface DocumentRepo {
    fun createDocument(
        document: DocumentModel,
        pages: List<PageModel>,
        callback: (Boolean, String, String?) -> Unit
    )
}