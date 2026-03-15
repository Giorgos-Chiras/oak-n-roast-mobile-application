package com.oaknroast.backend.adminAnalytics.DTO

import java.math.BigDecimal
import com.oaknroast.backend.menu.model.MenuItem

class UserAnalyticsDTO(
    val totalSpending: BigDecimal?,
    val redeemedCashbackTotal: BigDecimal?,
    val mostOrderedItem: MenuItem?,
    val individualCouponSavings: List<CouponSavings>
)
