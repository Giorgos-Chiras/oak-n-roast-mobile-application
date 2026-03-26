package com.oaknroast.frontend.model.CashbackDTOs.response


import java.math.BigDecimal

data class CashbackTransactionResponse(
    val transactionId: Long,
    val customerUserId: Long,
    val cashierUserId: Long?,
    val type: String,
    val lookupMethod: String,
    val amount: BigDecimal,
    val orderTotal: BigDecimal,
    val cashbackRateUsed: BigDecimal?,
    val createdAt: String,
)