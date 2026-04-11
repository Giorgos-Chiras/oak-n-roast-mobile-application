package com.oaknroast.frontend.model.AnalyticsDto

import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import java.math.BigDecimal


data class AllAnalyticsDTO(
    val totalSpending: BigDecimal,
    val totalCashbackRedeem: BigDecimal,
    val mostOrderedItem: MenuItemDTO?,
    val itemOrderPopularity: List<OrderItemCountDTO>,
    val eachCouponUsage: List<CouponUsageDTO>,
    val mostCommonOrder: List<OrderedItemSanitizedDTO>?
)