package com.oaknroast.backend.auth.controller

import com.oaknroast.backend.auth.DTO.AuthResponse
import com.oaknroast.backend.auth.DTO.AuthUserDto
import com.oaknroast.backend.auth.DTO.LoginRequest
import com.oaknroast.backend.auth.DTO.RegisterRequest
import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.auth.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


import org.springframework.security.core.Authentication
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
}