package com.oaknroast.backend.user.dto

import com.oaknroast.backend.user.model.AccountStatus
import com.oaknroast.backend.user.model.Role

data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val phoneNumber: String,
    val role: Role,
    val status: AccountStatus
)