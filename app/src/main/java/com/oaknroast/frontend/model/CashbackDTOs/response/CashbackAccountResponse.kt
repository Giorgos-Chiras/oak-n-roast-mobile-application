package com.oaknroast.frontend.model.CashbackDTOs.response

import java.math.BigDecimal

data class CashbackAccountResponse(
    val accountId: Long,
    val userId: Long,
    val balance: BigDecimal
)