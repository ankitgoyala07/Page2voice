package com.example.page2voice.model

data class UserModel(
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val profilePictureUrl: String? = null

) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "email" to email,
            "fullName" to fullName,
            "profilePictureUrl" to profilePictureUrl
        )
    }
}

