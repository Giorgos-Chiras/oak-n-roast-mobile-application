package com.oaknroast.backend.cashback.dto.response

import java.math.BigDecimal

data class CashbackAccountResponse(
    val accountId: Long,
    val userId: Long,
    val balance: BigDecimal
)