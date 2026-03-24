package com.oaknroast.backend.adminAnalytics.DTO

import java.math.BigDecimal
import com.oaknroast.backend.menu.model.MenuItem
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem

typealias OrderItemCount = Pair<OrderedItemSanitized, Long>
typealias CouponSavings = Pair<Coupon, BigDecimal>
// menuItem, customizations, quantity
// typealias OrderedItemSanitized = Triple<MenuItem, List<Customization>, Int>

class AllAnalyticsDTO(
    val totalSpending: BigDecimal?,
    val totalCashbackRedeem: BigDecimal?,
    val mostOrderedItem: MenuItem?,
    val itemOrderPopularity: List<OrderItemCount>,
    val eachCouponSavings: List<CouponSavings>,
    val mostCommonOrder: List<OrderedItemSanitized>
)