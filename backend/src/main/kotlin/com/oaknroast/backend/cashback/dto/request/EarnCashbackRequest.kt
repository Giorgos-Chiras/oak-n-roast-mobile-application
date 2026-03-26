package com.oaknroast.backend.cashback.dto.request

import com.oaknroast.backend.cashback.enums.CashbackLookupMethod
import jakarta.validation.constraints.DecimalMin
import java.math.BigDecimal

data class EarnCashbackRequest(

    val customerUserId: Long? = null,

    val cashierUserId: Long? = null,

    @field:DecimalMin(value = "0.01", message = "Order total must be greater than zero")
    val orderTotal: BigDecimal? = null,

    val lookupMethod: CashbackLookupMethod? = null
)