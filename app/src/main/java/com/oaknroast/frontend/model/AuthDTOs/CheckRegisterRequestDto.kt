package com.oaknroast.frontend.model.AuthDTOs

data class CheckRegisterRequestDto(
    val email: String,
    val phoneNumber: String
)