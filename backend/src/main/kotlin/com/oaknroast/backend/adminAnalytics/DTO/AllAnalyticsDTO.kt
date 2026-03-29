package com.oaknroast.backend.adminAnalytics.DTO

import com.oaknroast.backend.coupons.model.Coupon
import java.math.BigDecimal
import com.oaknroast.backend.menu.model.MenuItem

typealias OrderItemCount = Pair<OrderedItemSanitized, Long>
typealias CouponUsage = Pair<Coupon, Long>
// menuItem, customizations, quantity
// typealias OrderedItemSanitized = Triple<MenuItem, List<Customization>, Int>

class AllAnalyticsDTO(
    val totalSpending: BigDecimal?,
    val totalCashbackRedeem: BigDecimal?,
    val mostOrderedItem: MenuItem?,
    val itemOrderPopularity: List<OrderItemCount>,
    val eachCouponUsage: List<CouponUsage>,
    val mostCommonOrder: List<OrderedItemSanitized>?
)