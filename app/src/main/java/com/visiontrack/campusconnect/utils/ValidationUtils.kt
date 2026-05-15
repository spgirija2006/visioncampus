package com.visiontrack.campusconnect.utils

import android.util.Patterns

object ValidationUtils {
    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        if (password.length < 8) return false
        
        var hasUppercase = false
        var hasSpecial = false
        
        for (char in password) {
            if (char.isUpperCase()) hasUppercase = true
            if (!char.isLetterOrDigit()) hasSpecial = true
        }
        
        return hasUppercase && hasSpecial
    }
}
