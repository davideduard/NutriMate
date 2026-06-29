package com.example.nutrimate.exception

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(AppException::class)
    fun handleAppException(e: AppException): ResponseEntity<ErrorResponse> {
        if (e.status.is5xxServerError)
            logger.error("Application error [${e.status}]: ${e.message}")
        else
            logger.warn("Client error [${e.status}]: ${e.message}")
        return ResponseEntity.status(e.status).body(ErrorResponse(e.status.value(), e.message ?: Errors.UNEXPECTED.message!!))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidation(e: MethodArgumentNotValidException): ErrorResponse {
        logger.warn("Validation failed: ${e.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" }}")
        return ErrorResponse(400, Errors.INVALID_REQUEST.message!!)
    }

    @ExceptionHandler(BadCredentialsException::class, UsernameNotFoundException::class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    fun handleBadCredentials(e: Exception): ErrorResponse {
        logger.warn("Authentication failed: ${e.message}")
        return ErrorResponse(401, Errors.INVALID_CREDENTIALS.message!!)
    }

    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleGeneric(e: Exception): ErrorResponse {
        logger.error("Unexpected error: ${e.message}", e)
        return ErrorResponse(500, Errors.UNEXPECTED.message!!)
    }
}
