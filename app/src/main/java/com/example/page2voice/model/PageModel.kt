package com.example.page2voice.model

data class PageModel (
    var id: String ="",
    var pageIndex: Int = 0,
    var imagePath: String = "",
    var rotation: Int = 0,
    var ocrStatus: String = "PENDING",
    var ocrText: String = "",
    var errorReason: String? = null,
){
    fun toMap(): Map<String, Any?>{
        return mapOf(
            "pageIndex" to pageIndex,
            "imagePath" to imagePath,
            "rotation" to rotation,
            "ocrStatus" to ocrStatus,
            "ocrText" to ocrText,
            "errorReason" to errorReason,
        )
    }
}