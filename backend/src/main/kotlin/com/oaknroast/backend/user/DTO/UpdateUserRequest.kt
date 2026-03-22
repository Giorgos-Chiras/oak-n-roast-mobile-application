package com.oaknroast.backend.user.DTO

import com.oaknroast.backend.user.enums.AccountStatus
import com.oaknroast.backend.user.enums.Role

data class UpdateUserRequest(
    val fullName: String?,
    val email: String?,
    val role: Role?,
    val status: AccountStatus?
)