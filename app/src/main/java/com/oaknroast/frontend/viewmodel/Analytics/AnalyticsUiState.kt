package com.oaknroast.frontend.viewmodel.Analytics

import com.oaknroast.frontend.model.AnalyticsDto.AllAnalyticsDTO
import com.oaknroast.frontend.model.AnalyticsDto.UserAnalyticsDTO
import com.oaknroast.frontend.ui.components.dropdown.CountryCode


enum class AnalyticsMode {
    ALL_USERS,
    SPECIFIC_USER
}

enum class AnalyticsWidgetType(val title: String) {
    TOTAL_SPENDING("Total Spending"),
    CASHBACK_REDEEMED("Cashback Redeemed"),
    MOST_ORDERED_ITEM("Most Ordered Item"),
    ITEM_POPULARITY("Item Popularity"),
    ITEM_CATEGORY_BAR("Item Categories"),
    COUPON_USAGE("Coupon Usage"),
    MOST_COMMON_ORDER("Most Common Order")
}

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val isCreatingReport: Boolean = false,
    val phoneNumber: String = "",
    val selectedCountry: CountryCode = CountryCode("🇨🇾", "Cyprus", "+357"),
    val mode: AnalyticsMode = AnalyticsMode.ALL_USERS,
    val allAnalytics: AllAnalyticsDTO? = null,
    val userAnalytics: UserAnalyticsDTO? = null,
    val hiddenWidgets: Set<AnalyticsWidgetType> = emptySet(),
    val errorMessage: String? = null,
    val reportMessage: String? = null
)