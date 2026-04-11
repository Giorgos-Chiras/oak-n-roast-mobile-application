package com.oaknroast.backend.adminAnalytics.DTO

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import java.math.BigDecimal



data class AllAnalyticsDTO(
    val totalSpending: BigDecimal,
    val totalCashbackRedeem: BigDecimal,
    val mostOrderedItem: MenuItemDTO?,
    val itemOrderPopularity: List<OrderItemCountDTO>,
    val eachCouponUsage: List<CouponUsageDTO>,
    val mostCommonOrder: List<OrderedItemSanitizedDTO>?
)