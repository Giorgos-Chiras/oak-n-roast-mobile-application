package com.oaknroast.backend.auth.DTO

data class RegisterRequest(
    val firebaseIdToken: String,
    val fullName: String,
    val email: String,
)