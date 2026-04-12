package com.oaknroast.backend.adminAnalytics.DTO

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import java.math.BigDecimal


data class UserAnalyticsDTO(
    val totalSpending: BigDecimal,
    val redeemedCashbackTotal: BigDecimal,
    val mostOrderedItem: MenuItemDTO?,
    val individualCouponUsage: List<CouponUsageDTO>
)