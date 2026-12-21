package com.example.campushub

object AuthManager {

    fun validateLogin(
        email: String,
        password: String
    ): String? {

        if (email.isBlank()) {
            return "Please enter your email"
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            return "Please enter a valid email"
        }

        if (password.isBlank()) {
            return "Please enter your password"
        }

        if (password.length < 6) {
            return "Password must be at least 6 characters"
        }

        return null
    }

    fun validateRegister(
        name: String,
        email: String,
        password: String
    ): String? {

        if (name.isBlank()) {
            return "Please enter your full name"
        }

        if (validateLogin(email, password) != null) {
            return validateLogin(email, password)
        }

        return null
    }
}