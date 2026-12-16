package com.example.page2voice.model

/** Temporary signup form data. Passwords are sent only to Firebase Authentication. */
data class SignUpForm(
    val fullName: String,
    val email: String,
    val password: String,
    val confirmPassword: String
) {
    fun validationError(): String? = when {
        fullName.isBlank() -> "Enter your full name"
        email.isBlank() -> "Enter your email"
        password.isBlank() -> "Enter a password"
        password != confirmPassword -> "Passwords do not match"
        else -> null
    }

    fun toUserModel(userId: String) = UserModel(
        userId = userId,
        email = email.trim(),
        fullName = fullName.trim()
    )
}
