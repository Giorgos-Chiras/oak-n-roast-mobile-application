package com.oaknroast.backend.UserAndAuth.user.DTO

import com.oaknroast.backend.UserAndAuth.user.model.AccountStatus
import com.oaknroast.backend.UserAndAuth.user.model.Role

data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val phoneNumber: String,
    val role: Role,
    val status: AccountStatus
)