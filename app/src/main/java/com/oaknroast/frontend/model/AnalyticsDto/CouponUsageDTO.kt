package com.oaknroast.frontend.model.AnalyticsDto

import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO


data class CouponUsageDTO(
    val coupon: CouponDTO,
    val usageCount: Long
)