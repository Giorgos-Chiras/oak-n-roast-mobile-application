package com.oaknroast.backend.coupons.DTO

import java.time.LocalDateTime

class UserCouponDTO(
    val id: Long,
    val couponId: Long,
    val couponName: String,
    val userId: Long,
    val userName: String,
    val redeemed: Boolean,
    val redeemedAt: LocalDateTime?
)