package com.oaknroast.frontend.model.CouponDTOs.DTO

class UserCouponDTO(
    val id: Long,
    val couponId: Long,
    val couponName: String,
    val userId: Long,
    val userName: String,
    val redeemed: Boolean,
    val redeemedAt: String?
)