package com.example.page2voice.model

data class ReadingProgressModel(
    var pageIndex: Int = 0,
    var sentenceIndex: Int = 0,
    var speed: Float = 1.25f,
    var voice: String = "Maya",
){
    fun toMap(): Map<String, Any?>{
        return mapOf(
            "pageIndex" to pageIndex,
            "sentenceIndex" to sentenceIndex,
            "speed" to speed,
            "voice" to voice,
        )
    }
}