package com.oaknroast.backend.cashback.dto.response

import java.math.BigDecimal

data class CashbackLookupResponse(
    val userId: Long,
    val customerName: String,
    val phoneNumber: String,
    val availableBalance: BigDecimal
)