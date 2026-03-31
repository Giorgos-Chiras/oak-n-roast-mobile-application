package com.oaknroast.backend.cashback.dto.request

data class QrPayload(
    val type: String,
    val accountId: Long? = null,
    val userCouponId: Long? = null
)
