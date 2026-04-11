package com.oaknroast.frontend.model.AnalyticsDto

import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import java.math.BigDecimal


data class UserAnalyticsDTO(
    val totalSpending: BigDecimal,
    val redeemedCashbackTotal: BigDecimal,
    val mostOrderedItem: MenuItemDTO?,
    val individualCouponUsage: List<CouponUsageDTO>
)