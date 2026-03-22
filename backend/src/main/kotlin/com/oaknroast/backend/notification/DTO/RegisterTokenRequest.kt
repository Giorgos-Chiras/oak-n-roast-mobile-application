package com.oaknroast.backend.notification.DTO

data class RegisterTokenRequest(
    val userId: Long,
    val token: String
)