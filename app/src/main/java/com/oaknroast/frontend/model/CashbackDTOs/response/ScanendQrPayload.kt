package com.oaknroast.frontend.model.CashbackDTOs.response

data class ScannedQrPayload(
    val type: String,
    val accountId: Long? = null,
    val userCouponId: Long? = null
)