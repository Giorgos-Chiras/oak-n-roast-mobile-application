package com.oaknroast.frontend.viewmodel.Analytics

import com.oaknroast.frontend.model.AnalyticsDto.AllAnalyticsDTO
import com.oaknroast.frontend.model.AnalyticsDto.OrderedItemSanitizedDTO
import com.oaknroast.frontend.model.AnalyticsDto.UserAnalyticsDTO


enum class AnalyticsMode {
    ALL_USERS,
    SPECIFIC_USER
}

enum class AnalyticsWidgetType(val title: String) {
    TOTAL_SPENDING("Total Spending"),
    CASHBACK_REDEEMED("Cashback Redeemed"),
    MOST_ORDERED_ITEM("Most Ordered Item"),
    ITEM_POPULARITY("Item Popularity"),
    COUPON_USAGE("Coupon Usage"),
    MOST_COMMON_ORDER("Most Common Order")
}

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val phoneNumber: String = "",
    val mode: AnalyticsMode = AnalyticsMode.ALL_USERS,
    val allAnalytics: AllAnalyticsDTO? = null,
    val userAnalytics: UserAnalyticsDTO? = null,
    val mostCommonOrder: List<OrderedItemSanitizedDTO>? = null,
    val hiddenWidgets: Set<AnalyticsWidgetType> = emptySet(),
    val errorMessage: String? = null
)