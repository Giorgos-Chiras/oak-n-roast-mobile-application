package com.oaknroast.backend.auth.controller


import com.oaknroast.backend.auth.DTO.*
import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.auth.service.AuthService
import com.oaknroast.backend.user.exception.DuplicateEmailException
import com.oaknroast.backend.user.exception.DuplicatePhoneNumberException
import com.oaknroast.backend.user.exception.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService,
    private val currentUserService: CurrentUserService
) {

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.register(request))
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.login(request))
    }

    @PostMapping("/check-login")
    fun checkLogin(@RequestBody request: CheckLoginRequest): ResponseEntity<Unit> {
        authService.checkLogin(request)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/check-register")
    fun checkRegister(@RequestBody request: CheckRegisterRequest): ResponseEntity<Unit> {
        authService.checkRegister(request)
        return ResponseEntity.ok().build()
    }

    @ControllerAdvice
    class AuthControllerHandler() {
        @ExceptionHandler(DuplicateEmailException::class, DuplicatePhoneNumberException::class)
        fun handleConflict(ex: RuntimeException): ResponseEntity<ErrorResponse> {
            return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(
                    ErrorResponse(
                        message = ex.message ?: "Duplicate value"
                    )
                )
        }
    }
}