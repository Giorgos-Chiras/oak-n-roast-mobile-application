package com.oaknroast.backend.cashback.dto.response

import java.math.BigDecimal

data class CashbackPreviewResponse(
    val userId: Long,
    val availableBalance: BigDecimal,
    val redeemableAmount: BigDecimal,
    val remainingBalance: BigDecimal
)