package com.oaknroast.backend.adminAnalytics.DTO

import com.oaknroast.backend.coupons.DTO.CouponDTO


data class CouponUsageDTO(
    val coupon: CouponDTO,
    val usageCount: Long
)