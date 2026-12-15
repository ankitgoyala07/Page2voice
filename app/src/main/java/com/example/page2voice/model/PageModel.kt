package com.example.page2voice.model

data class PageModel (
    var id: String ="",
    var pageIndex: Int = 0,
    var imagePath: String = "",
    var rotation: Int = 0,
    var ocrStatus: String = "PENDING",
    var ocrText: String = "",
    var errorReason: String? = null,
)