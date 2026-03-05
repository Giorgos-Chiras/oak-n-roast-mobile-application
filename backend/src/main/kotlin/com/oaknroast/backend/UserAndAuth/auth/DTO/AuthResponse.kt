package com.oaknroast.backend.auth.DTO

data class AuthResponse(
    val registrationStatus: String, // ProceedOTP / Error
    val message: String
)