package com.example.nutrimate.exception

import org.springframework.http.HttpStatus

object Errors {
    val INVALID_REQUEST    = AppException(HttpStatus.BAD_REQUEST,           "Invalid request")
    val EMAIL_IN_USE       = AppException(HttpStatus.CONFLICT,              "Email already in use")
    val USERNAME_IN_USE    = AppException(HttpStatus.CONFLICT,              "Username already in use")
    val INVALID_CREDENTIALS= AppException(HttpStatus.UNAUTHORIZED,          "Invalid email or password")
    val REGISTRATION_FAILED= AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Registration failed")
    val LLM_FAILED         = AppException(HttpStatus.INTERNAL_SERVER_ERROR, "LLM request failed")
    val MENU_EXTRACT_FAILED= AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Menu extraction failed")
    val UNEXPECTED         = AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error")
}
