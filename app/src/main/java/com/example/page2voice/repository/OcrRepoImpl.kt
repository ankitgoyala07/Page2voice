package com.example.page2voice.repository

import com.example.page2voice.model.PageModel
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class OcrRepoImpl : OcrRepo {
    val latinRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    val devanagariRecognizer =
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())

    override fun recognizeText(
        page: PageModel,
        language: String,
        callback: (Boolean, String, String) -> Unit
    ) {
    }
}
