package com.oaknroast.backend.user.DTO

data class UpdateCurrentUserRequest(
    val fullName: String?,
    val email: String?
)