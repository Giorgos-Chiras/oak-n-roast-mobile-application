package com.oaknroast.backend.user.dto

data class UpdateMeRequest(
    val username: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null
)