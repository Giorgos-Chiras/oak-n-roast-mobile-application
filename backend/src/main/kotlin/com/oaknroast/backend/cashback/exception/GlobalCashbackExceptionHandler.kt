package com.oaknroast.backend.cashback.exception


import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

data class ErrorResponse(
    val message: String
)

@RestControllerAdvice
class GlobalCashbackExceptionHandler {

    @ExceptionHandler(CashbackException::class)
    fun handleCashbackException(ex: CashbackException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(ex.message ?: "Cashback error"),
            HttpStatus.BAD_REQUEST
        )
    }

}