package com.oaknroast.backend.cashback.dto.request



import com.oaknroast.backend.cashback.enums.CashbackLookupMethod
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class RedeemCashbackRequest(

    val customerUserId: Long? = null,

    val cashierUserId: Long? = null,

    @field:DecimalMin(value = "0.01", message = "Order total must be greater than zero")
    val orderTotal: BigDecimal? = null,

    val requestedAmount: BigDecimal? = null,

    val lookupMethod: CashbackLookupMethod? = null
)