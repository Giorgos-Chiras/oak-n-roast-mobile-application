package com.oaknroast.frontend.reports


import OakHeader
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.Analytics.CategoryBarChartCard
import com.oaknroast.frontend.ui.components.Analytics.CouponUsagePieChartCard
import com.oaknroast.frontend.ui.components.Analytics.ItemPopularityPieChartCard
import com.oaknroast.frontend.ui.components.Analytics.MostCommonOrderCard
import com.oaknroast.frontend.ui.components.menu.prettyCategoryName
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsMode
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsUiState
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsWidgetType
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AnalyticsReportContent(
    uiState: AnalyticsUiState,
    modifier: Modifier = Modifier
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
    val mostCommonOrder = allData?.mostCommonOrder.orEmpty()

    val generatedAt = SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale.getDefault()
    ).format(Date())

    val totalCouponUses = couponUsage.sumOf { it.usageCount }
    val totalTrackedItemOrders = itemPopularity.sumOf { it.count }

    val hasSpendingSection = !hidden.contains(AnalyticsWidgetType.TOTAL_SPENDING) ||
            !hidden.contains(AnalyticsWidgetType.CASHBACK_REDEEMED)

    val hasCouponSection = !hidden.contains(AnalyticsWidgetType.COUPON_USAGE)

    val hasOrderSection = !hidden.contains(AnalyticsWidgetType.MOST_ORDERED_ITEM) ||
            (uiState.mode == AnalyticsMode.ALL_USERS && (
                    !hidden.contains(AnalyticsWidgetType.ITEM_POPULARITY) ||
                            !hidden.contains(AnalyticsWidgetType.ITEM_CATEGORY_BAR) ||
                            !hidden.contains(AnalyticsWidgetType.MOST_COMMON_ORDER)
                    ))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        ReportHeader(
            generatedAt = generatedAt,
            modeText = if (uiState.mode == AnalyticsMode.ALL_USERS) "All Users" else "Specific User"
        )

        if (hasSpendingSection) {
            ReportSectionHeader(
                label = "01",
                title = "Spending & Cashback"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hidden.contains(AnalyticsWidgetType.TOTAL_SPENDING)) {
                    ReportStatTile(
                        modifier = Modifier.weight(1f),
                        label = "Total Spending",
                        value = totalSpending?.let {
                            "€${it.setScale(2, RoundingMode.HALF_UP).toPlainString()}"
                        } ?: "—"
                    )
                }

                if (!hidden.contains(AnalyticsWidgetType.CASHBACK_REDEEMED)) {
                    ReportStatTile(
                        modifier = Modifier.weight(1f),
                        label = "Cashback Redeemed",
                        value = cashbackRedeemed?.let {
                            "€${it.setScale(2, RoundingMode.HALF_UP).toPlainString()}"
                        } ?: "—"
                    )
                }
            }

            if (
                !hidden.contains(AnalyticsWidgetType.TOTAL_SPENDING) &&
                !hidden.contains(AnalyticsWidgetType.CASHBACK_REDEEMED) &&
                totalSpending != null &&
                cashbackRedeemed != null
            ) {

            }
        }

        if (hasCouponSection) {
            ReportSectionHeader(
                label = "02",
                title = "Coupons"
            )

            if (couponUsage.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReportStatTile(
                        modifier = Modifier.weight(1f),
                        label = "Total Coupon Uses",
                        value = totalCouponUses.toString(),
                        caption = "Across all coupon types"
                    )

                    ReportStatTile(
                        modifier = Modifier.weight(1f),
                        label = "Distinct Coupons",
                        value = couponUsage.size.toString(),
                        caption = "Unique coupons redeemed"
                    )
                }
            }

            CouponUsagePieChartCard(
                entries = couponUsage,
                reportMode = true
            )

            ReportTableCard(
                headers = listOf("Rank", "Coupon", "Uses", "Share"),
                rows = couponUsage
                    .sortedByDescending { it.usageCount }
                    .mapIndexed { index, entry ->
                        val share = if (totalCouponUses > 0) {
                            "%.1f%%".format((entry.usageCount.toDouble() / totalCouponUses.toDouble()) * 100.0)
                        } else "—"
                        listOf(
                            (index + 1).toString(),
                            entry.coupon.name,
                            entry.usageCount.toString(),
                            share
                        )
                    }
            )
        }

        if (hasOrderSection) {
            ReportSectionHeader(
                label = "03",
                title = "Orders"
            )

            if (!hidden.contains(AnalyticsWidgetType.MOST_ORDERED_ITEM) && mostOrderedItem != null) {
                ReportHighlightCard(
                    label = "Most Ordered Item",
                    value = mostOrderedItem.name ?: "—"
                )
            }

            if (
                uiState.mode == AnalyticsMode.ALL_USERS &&
                !hidden.contains(AnalyticsWidgetType.ITEM_POPULARITY) &&
                itemPopularity.isNotEmpty()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReportStatTile(
                        modifier = Modifier.weight(1f),
                        label = "Total Item Orders",
                        value = totalTrackedItemOrders.toString(),
                        caption = "Tracked across all items"
                    )

                    ReportStatTile(
                        modifier = Modifier.weight(1f),
                        label = "Distinct Items",
                        value = itemPopularity.size.toString(),
                        caption = "Unique items ordered"
                    )
                }

                ItemPopularityPieChartCard(
                    entries = itemPopularity,
                    reportMode = true
                )

                ReportTableCard(
                    headers = listOf("Rank", "Item", "Category", "Orders", "Share"),
                    rows = itemPopularity
                        .sortedByDescending { it.count }
                        .mapIndexed { index, entry ->
                            val share = if (totalTrackedItemOrders > 0) {
                                "%.1f%%".format((entry.count.toDouble() / totalTrackedItemOrders.toDouble()) * 100.0)
                            } else "—"
                            listOf(
                                (index + 1).toString(),
                                entry.item.menuItem.name ?: "Item",
                                entry.item.menuItem.category.prettyCategoryName() ?: "—",
                                entry.count.toString(),
                                share
                            )
                        }
                )
            }

            if (
                uiState.mode == AnalyticsMode.ALL_USERS &&
                !hidden.contains(AnalyticsWidgetType.ITEM_CATEGORY_BAR)
            ) {
                CategoryBarChartCard(
                    entries = itemPopularity,
                    reportMode = true
                )
            }

            if (
                uiState.mode == AnalyticsMode.ALL_USERS &&
                !hidden.contains(AnalyticsWidgetType.MOST_COMMON_ORDER) &&
                mostCommonOrder.isNotEmpty()
            ) {

                MostCommonOrderCard(
                    items = mostCommonOrder,
                    reportMode = true
                )
            }
        }

        ReportFooter()
    }
}


@Composable
private fun ReportSectionHeader(
    label: String,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(OakOrange, shape = RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = OakOrange.copy(alpha = 0.18f)
        )
    }
}


@Composable
private fun ReportStatTile(
    label: String,
    value: String,
    caption: String? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = OakOrange
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            if (caption != null)
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.5f)
                )
        }
    }
}


@Composable
private fun ReportHighlightCard(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OakOrange.copy(alpha = 0.07f)),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = OakOrange
            )
        }
    }
}


@Composable
private fun ReportTableCard(
    headers: List<String>,
    rows: List<List<String>>
) {
    if (rows.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OakOrange.copy(alpha = 0.10f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                headers.forEachIndexed { index, header ->
                    Text(
                        text = header.uppercase(),
                        modifier = Modifier.weight(columnWeight(headers.size, index)),
                        style = MaterialTheme.typography.labelSmall,
                        color = OakOrange
                    )
                }
            }


            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (index % 2 == 0) OakOrange.copy(alpha = 0.025f) else SurfaceWhite
                        )
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEachIndexed { colIndex, value ->
                        Text(
                            text = value,
                            modifier = Modifier.weight(columnWeight(row.size, colIndex)),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun columnWeight(totalColumns: Int, index: Int): Float = when {
    totalColumns == 2 && index == 0 -> 1.4f
    totalColumns == 3 && index == 1 -> 1.6f
    totalColumns == 4 && index == 1 -> 1.4f
    totalColumns == 4 && index == 2 -> 1.1f
    totalColumns == 5 && index == 1 -> 1.4f
    totalColumns == 5 && index == 2 -> 1.1f
    else -> 1f
}


@Composable
private fun ReportHeader(
    generatedAt: String,
    modeText: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OakHeader()

            HorizontalDivider(color = OakOrange.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Analytics Report",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = modeText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OakOrange
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Generated",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary.copy(alpha = 0.4f)
                    )
                    Text(
                        text = generatedAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}


@Composable
private fun ReportFooter() {
    HorizontalDivider(color = OakOrange.copy(alpha = 0.12f))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Oak n' Roast — Internal Use Only",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary.copy(alpha = 0.35f)
        )
        Text(
            text = "Confidential",
            style = MaterialTheme.typography.labelSmall,
            color = OakOrange.copy(alpha = 0.5f)
        )
    }
}