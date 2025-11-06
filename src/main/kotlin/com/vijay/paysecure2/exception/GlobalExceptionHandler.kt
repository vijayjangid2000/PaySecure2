package com.vijay.paysecure2.exception

import app.generated.models.ErrorResponse
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException, req: HttpServletRequest): ResponseEntity<ErrorResponse> {
        ex.printStackTrace()
        return ResponseEntity.status(ex.status).body(
            ErrorResponse(
                exceptionClass = ex::class.java.name,
                exceptionMessage = ex.message,
                userErrorMessage = ex.userErrorMessage,
                customErrorCode = ex.customErrorCode
            )
        )
    }



    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatusException(ex: ResponseStatusException, req: HttpServletRequest): ResponseEntity<ErrorResponse> {
        ex.printStackTrace()
        val status = ex.statusCode
        return ResponseEntity.status(status).body(
            ErrorResponse(
                exceptionClass = ex::class.java.name,
                exceptionMessage = ex.reason ?: ex.message,
                userErrorMessage = null,
                customErrorCode = null
            )
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception, req: HttpServletRequest): ResponseEntity<ErrorResponse> {
        ex.printStackTrace()
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErrorResponse(
                exceptionClass = ex::class.java.name,
                exceptionMessage = ex.message,
                userErrorMessage = null,
                customErrorCode = null
            )
        )
    }
}

