package com.oaknroast.backend.UserAndAuth.user.DTO

data class UpdateMeRequest(
    val username: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null
)