package com.oaknroast.backend.cashback.exception


import com.oaknroast.backend.cashback.exception.CashbackException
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

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {
        ex.printStackTrace()

        return ResponseEntity(
            ErrorResponse(ex.message ?: "Internal server error"),
            HttpStatus.INTERNAL_SERVER_ERROR
        )
    }
}