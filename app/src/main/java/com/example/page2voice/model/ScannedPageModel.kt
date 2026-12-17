package com.example.page2voice.model

import java.util.UUID

data class ScannedPageModel(
    val id: String = UUID.randomUUID().toString(),
    val filePath: String,
    val rotationDegrees: Int = 0,
    val capturedAt: Long = System.currentTimeMillis()
)
