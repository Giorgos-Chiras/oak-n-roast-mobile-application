package com.oaknroast.backend.UserAndAuth.auth.DTO

data class AuthResponse(
    val registrationStatus: String, // ProceedOTP / Error
    val message: String
)