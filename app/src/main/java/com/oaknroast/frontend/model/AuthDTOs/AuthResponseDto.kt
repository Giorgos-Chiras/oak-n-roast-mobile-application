package com.oaknroast.frontend.model.AuthDTOs

data class AuthResponseDto(
    val token: String,
    val user: UserDto
)