package com.example.nutrimate.utils

import com.example.nutrimate.exception.AppException
import org.springframework.http.HttpStatus

object PasswordValidator {
    fun validate(password: String) {
        if (password.isBlank()) throw AppException(HttpStatus.BAD_REQUEST, "Password must not be blank")
        if (password.length < 8) throw AppException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters")
    }
}
