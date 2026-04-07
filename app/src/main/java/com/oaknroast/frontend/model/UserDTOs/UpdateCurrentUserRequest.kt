package com.oaknroast.frontend.model.UserDTOs

data class UpdateCurrentUserRequest(
    val fullName: String?,
    val email: String?
)