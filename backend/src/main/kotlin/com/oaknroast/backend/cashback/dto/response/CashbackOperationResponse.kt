package com.oaknroast.backend.cashback.dto.response

import java.math.BigDecimal

data class CashbackOperationResponse(
    val userId: Long,
    val transactionAmount: BigDecimal,
    val newBalance: BigDecimal,
    val message: String
)