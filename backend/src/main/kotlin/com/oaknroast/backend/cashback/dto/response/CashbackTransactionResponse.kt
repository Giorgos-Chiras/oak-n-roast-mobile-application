package com.oaknroast.backend.cashback.dto.response

import com.oaknroast.backend.cashback.enums.CashbackLookupMethod
import com.oaknroast.backend.cashback.enums.CashbackTransactionType
import java.math.BigDecimal
import java.time.LocalDateTime

data class CashbackTransactionResponse(
    val transactionId: Long,
    val customerUserId: Long,
    val cashierUserId: Long?,
    val type: CashbackTransactionType,
    val lookupMethod: CashbackLookupMethod,
    val amount: BigDecimal,
    val orderTotal: BigDecimal,
    val cashbackRateUsed: BigDecimal?,
    val createdAt: LocalDateTime
)