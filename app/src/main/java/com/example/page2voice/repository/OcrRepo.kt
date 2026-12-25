package com.example.page2voice.repository

import com.example.page2voice.model.PageModel

interface OcrRepo {
    fun recognizeText(
        page: PageModel,
        language: String,
        callback: (Boolean, String, String) -> Unit
    )
}