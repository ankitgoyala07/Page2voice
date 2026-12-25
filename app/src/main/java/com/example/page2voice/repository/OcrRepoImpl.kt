package com.example.page2voice.repository

import android.graphics.BitmapFactory
import com.example.page2voice.model.PageModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.example.page2voice.model.OcrTextValidator

class OcrRepoImpl : OcrRepo {
    val latinRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    val devanagariRecognizer =
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())

    override fun recognizeText(
        page: PageModel,
        language: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        val recognizer = when (language) {
            "en" -> latinRecognizer
            "ne" -> devanagariRecognizer
            else -> {
                callback(false, "Unsupported language", "")
                return
            }
        }

        val bitmap = BitmapFactory.decodeFile(page.imagePath)
        if (bitmap == null) {
            callback(false, "Could not open image", "")
            return
        }

        val rotation = ((page.rotation % 360) + 360) % 360
        val image = InputImage.fromBitmap(bitmap, rotation)

        recognizer.process(image).addOnCompleteListener {
            if (it.isSuccessful) {
                val text = it.result.text
                if (!OcrTextValidator.isReadable(text, language)) {
                    callback(false, "No readable text found", "")
                } else {
                    callback(true, "Text recognized", text)
                }
            } else {
                callback(false, "${it.exception?.message}", "")
            }
        }
    }
}