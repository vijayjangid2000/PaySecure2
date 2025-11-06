package com.vijay.paysecure2.exception

import app.generated.models.CustomErrorCode
import org.springframework.http.HttpStatus

class AppException(
    val status: HttpStatus,
    message: String? = null,
    val userErrorMessage: String? = null,
    val customErrorCode: CustomErrorCode? = null
) : RuntimeException(message)

