package com.oaknroast.backend.coupons.DTO

data class CouponLookupResponse(
    val userCouponId: Long,
    val couponId: Long,
    val couponName: String,
    val customerName: String,
    val userId: Long,
    val redeemed: Boolean,
    val redeemedAt: String?,
    val valid: Boolean,
    val expiryDate: String?,
    val description: String?,
    val redemptionDescription: String
)