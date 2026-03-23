package com.oaknroast.frontend.model.AuthDTOs

data class RegisterRequestDto(
    val firebaseIdToken: String,
    val fullName: String,
    val email: String
)
