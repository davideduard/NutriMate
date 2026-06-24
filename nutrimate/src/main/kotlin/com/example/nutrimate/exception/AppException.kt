package com.example.nutrimate.exception

import org.springframework.http.HttpStatus

class AppException(val status: HttpStatus, message: String) : RuntimeException(message)

data class ErrorResponse(val status: Int, val message: String)
