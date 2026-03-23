package com.oaknroast.backend.auth.DTO

data class CheckRegisterRequest(
    val email: String,
    val phoneNumber: String
)