package com.oaknroast.frontend.model.CashbackDTOs.request

import java.math.BigDecimal


data class RedeemCashbackRequest(

    val customerUserId: Long? = null,

    val cashierUserId: Long? = null,

    val orderTotal: BigDecimal? = null,

    val requestedAmount: BigDecimal? = null,

    val lookupMethod: String? = null
)