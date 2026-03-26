package com.oaknroast.backend.cashback.dto.request

import jakarta.validation.constraints.NotBlank


data class CashbackLookupByPhoneRequest(
    @field:NotBlank(message = "Phone number is required")
    val phoneNumber: String = ""
)