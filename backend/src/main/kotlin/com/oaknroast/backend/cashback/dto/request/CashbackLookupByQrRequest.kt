package com.oaknroast.backend.cashback.dto.request

import jakarta.validation.constraints.NotBlank


data class CashbackLookupByQrRequest(
    @field:NotBlank(message = "QR code data is required")
    val qrCodeData: String = ""
)