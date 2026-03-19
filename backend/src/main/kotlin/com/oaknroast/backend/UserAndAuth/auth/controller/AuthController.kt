package com.oaknroast.backend.UserAndAuth.auth.controller

import com.oaknroast.backend.UserAndAuth.auth.DTO.AuthResponse
import com.oaknroast.backend.UserAndAuth.auth.DTO.LoginRequest
import com.oaknroast.backend.UserAndAuth.auth.DTO.RegisterRequest
import com.oaknroast.backend.UserAndAuth.auth.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = ["*"])
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.register(request))
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.login(request))
    }
}