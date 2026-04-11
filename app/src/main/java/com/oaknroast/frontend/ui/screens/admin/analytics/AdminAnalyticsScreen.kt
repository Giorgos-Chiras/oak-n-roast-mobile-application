package com.oaknroast.frontend.ui.screens.admin.analytics


import OakHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.Analytics.*
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsMode
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsUiState
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsWidgetType


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import java.math.RoundingMode

@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onPhoneNumberChange: (String) -> Unit,
    onLoadAllAnalytics: () -> Unit,
    onLoadUserAnalytics: () -> Unit,
    onHideWidget: (AnalyticsWidgetType) -> Unit,
    onUnhideWidget: (AnalyticsWidgetType) -> Unit,
    onDismissError: () -> Unit
) {
    val hidden = uiState.hiddenWidgets
    val allData = uiState.allAnalytics
    val userData = uiState.userAnalytics

    val totalSpending = when (uiState.mode) {
        AnalyticsMode.ALL_USERS -> allData?.totalSpending
        AnalyticsMode.SPECIFIC_USER -> userData?.totalSpending
    }

    val cashbackRedeemed = when (uiState.mode) {
        AnalyticsMode.ALL_USERS -> allData?.totalCashbackRedeem
        AnalyticsMode.SPECIFIC_USER -> userData?.redeemedCashbackTotal
    }

    val mostOrderedItem = when (uiState.mode) {
        AnalyticsMode.ALL_USERS -> allData?.mostOrderedItem
        AnalyticsMode.SPECIFIC_USER -> userData?.mostOrderedItem
    }

    val couponUsage = when (uiState.mode) {
        AnalyticsMode.ALL_USERS -> allData?.eachCouponUsage.orEmpty()
        AnalyticsMode.SPECIFIC_USER -> userData?.individualCouponUsage.orEmpty()
    }

    val itemPopularity = allData?.itemOrderPopularity.orEmpty()
    val mostCommonOrder = allData?.mostCommonOrder

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TitleText(text = "Analytics")
            BodyText(text = "View all users analytics or fetch analytics for a specific user.")

            AnalyticsControlsCard(
                phoneNumber = uiState.phoneNumber,
                isLoading = uiState.isLoading,
                onPhoneNumberChange = onPhoneNumberChange,
                onLoadAllAnalytics = onLoadAllAnalytics,
                onLoadUserAnalytics = onLoadUserAnalytics
            )

            uiState.errorMessage?.let { error ->
                AnalyticsErrorCard(
                    message = error,
                    onDismiss = onDismissError
                )
            }

            if (!hidden.contains(AnalyticsWidgetType.TOTAL_SPENDING)) {
                AnalyticsMetricCard(
                    title = "Total Spending",
                    value = totalSpending?.let {
                        "€${it.setScale(2, RoundingMode.HALF_UP).toPlainString()}"
                    } ?: "—",
                    onHide = { onHideWidget(AnalyticsWidgetType.TOTAL_SPENDING) }
                )
            }

            if (!hidden.contains(AnalyticsWidgetType.CASHBACK_REDEEMED)) {
                AnalyticsMetricCard(
                    title = "Cashback Redeemed",
                    value = cashbackRedeemed?.let {
                        "€${it.setScale(2, RoundingMode.HALF_UP).toPlainString()}"
                    } ?: "—",
                    onHide = { onHideWidget(AnalyticsWidgetType.CASHBACK_REDEEMED) }
                )
            }

            if (!hidden.contains(AnalyticsWidgetType.MOST_ORDERED_ITEM) && mostOrderedItem != null) {
                MostOrderedItemCard(
                    itemName = mostOrderedItem.name ?: "Unknown Item",
                    itemCategory = mostOrderedItem.category,
                    onHide = { onHideWidget(AnalyticsWidgetType.MOST_ORDERED_ITEM) }
                )
            }

            if (
                uiState.mode == AnalyticsMode.ALL_USERS &&
                !hidden.contains(AnalyticsWidgetType.ITEM_POPULARITY)
            ) {
                ItemPopularityPieChartCard(
                    entries = itemPopularity,
                    onHide = { onHideWidget(AnalyticsWidgetType.ITEM_POPULARITY) }
                )
            }

            if (!hidden.contains(AnalyticsWidgetType.COUPON_USAGE)) {
                CouponUsagePieChartCard(
                    entries = couponUsage,
                    onHide = { onHideWidget(AnalyticsWidgetType.COUPON_USAGE) }
                )
            }

            if (
                uiState.mode == AnalyticsMode.ALL_USERS &&
                !hidden.contains(AnalyticsWidgetType.MOST_COMMON_ORDER) &&
                mostCommonOrder != null
            ) {
                MostCommonOrderCard(
                    items = mostCommonOrder,
                    onHide = { onHideWidget(AnalyticsWidgetType.MOST_COMMON_ORDER) }
                )
            }

            HiddenAnalyticsSection(
                hiddenTitles = hidden.map { it.title },
                onUnhide = { title ->
                    AnalyticsWidgetType.entries
                        .firstOrNull { it.title == title }
                        ?.let(onUnhideWidget)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun AnalyticsControlsCard(
    phoneNumber: String,
    isLoading: Boolean,
    onPhoneNumberChange: (String) -> Unit,
    onLoadAllAnalytics: () -> Unit,
    onLoadUserAnalytics: () -> Unit
) {
    AnalyticsSectionCard(
        title = "Analytics Controls"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onLoadAllAnalytics,
                enabled = !isLoading,
                contentPadding = PaddingValues(0.dp)
            ) {
                androidx.compose.material3.Text(
                    text = "All Users Analytics",
                    color = OakOrange,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            NumberTextField(
                value = phoneNumber,
                onValueChange = onPhoneNumberChange,
                modifier = Modifier.fillMaxWidth(),
                label = "Phone Number",
                placeholder = "Enter phone number"
            )

            TextButton(
                onClick = onLoadUserAnalytics,
                enabled = !isLoading && phoneNumber.isNotBlank(),
                contentPadding = PaddingValues(0.dp)
            ) {
                androidx.compose.material3.Text(
                    text = if (isLoading) "Loading..." else "Get Analytics",
                    color = OakOrange,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun AnalyticsErrorCard(
    message: String,
    onDismiss: () -> Unit
) {
    AnalyticsSectionCard(
        title = "Error"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SubtitleText(
                text = message,
                color = MaterialTheme.colorScheme.error
            )

            TextButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(0.dp)
            ) {
                androidx.compose.material3.Text(
                    text = "Dismiss",
                    color = OakOrange,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}