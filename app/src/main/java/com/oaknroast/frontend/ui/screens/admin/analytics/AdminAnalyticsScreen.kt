package com.oaknroast.frontend.ui.screens.admin.analytics


import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.oaknroast.frontend.reports.AnalyticsReportContent
import com.oaknroast.frontend.reports.PdfOpener
import com.oaknroast.frontend.ui.components.Analytics.*
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.dropdown.CountryCode
import com.oaknroast.frontend.ui.components.dropdown.CountryCodeDropdown
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsMode
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsUiState
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsWidgetType
import java.io.File
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onPhoneNumberChange: (String) -> Unit,
    onCountryChange: (CountryCode) -> Unit,
    onLoadAllAnalytics: () -> Unit,
    onLoadUserAnalytics: () -> Unit,
    onHideWidget: (AnalyticsWidgetType) -> Unit,
    onUnhideWidget: (AnalyticsWidgetType) -> Unit,
    onDismissError: () -> Unit,
    onDismissReportMessage: () -> Unit,
    onCreateReport: (android.content.Context, View, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current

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

    var reportUiState by remember { mutableStateOf<AnalyticsUiState?>(null) }
    var pendingReportAction by remember { mutableStateOf<((View) -> Unit)?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            when (uiState.mode) {
                AnalyticsMode.ALL_USERS -> onLoadAllAnalytics()
                AnalyticsMode.SPECIFIC_USER -> onLoadUserAnalytics()
            }
        }
    )

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            isRefreshing = false
        }
    }

    val hasSpendingSection = !hidden.contains(AnalyticsWidgetType.TOTAL_SPENDING) ||
            !hidden.contains(AnalyticsWidgetType.CASHBACK_REDEEMED)

    val hasCouponSection = !hidden.contains(AnalyticsWidgetType.COUPON_USAGE)

    val hasOrderSection = (!hidden.contains(AnalyticsWidgetType.MOST_ORDERED_ITEM) && mostOrderedItem != null) ||
            (uiState.mode == AnalyticsMode.ALL_USERS && (
                    !hidden.contains(AnalyticsWidgetType.ITEM_POPULARITY) ||
                            !hidden.contains(AnalyticsWidgetType.ITEM_CATEGORY_BAR) ||
                            (!hidden.contains(AnalyticsWidgetType.MOST_COMMON_ORDER) && mostCommonOrder != null)
                    ))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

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
                    selectedCountry = uiState.selectedCountry,
                    isLoading = uiState.isLoading,
                    onPhoneNumberChange = onPhoneNumberChange,
                    onCountryChange = onCountryChange,
                    onLoadAllAnalytics = onLoadAllAnalytics,
                    onLoadUserAnalytics = onLoadUserAnalytics
                )

                ReportActionCard(
                    isCreating = uiState.isCreatingReport,
                    onCreateReport = {
                        if (uiState.isCreatingReport) return@ReportActionCard
                        reportUiState = uiState
                        pendingReportAction = { view ->
                            onCreateReport(context, view) { filePath ->
                                PdfOpener.openPdf(context, File(filePath))
                            }
                        }
                    }
                )

                uiState.errorMessage?.let { error ->
                    AnalyticsErrorCard(
                        message = error,
                        onDismiss = onDismissError
                    )
                }

                if (hasSpendingSection) {
                    TitleText(text = "Spending & Cashback")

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
                }

                if (hasCouponSection) {
                    TitleText(text = "Coupons")

                    CouponUsagePieChartCard(
                        entries = couponUsage,
                        onHide = { onHideWidget(AnalyticsWidgetType.COUPON_USAGE) }
                    )
                }

                if (hasOrderSection) {
                    TitleText(text = "Orders")

                    if (!hidden.contains(AnalyticsWidgetType.MOST_ORDERED_ITEM) && mostOrderedItem != null) {
                        MostOrderedItemCard(
                            itemName = mostOrderedItem.name ?: "Unknown Item",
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

                    if (
                        uiState.mode == AnalyticsMode.ALL_USERS &&
                        !hidden.contains(AnalyticsWidgetType.ITEM_CATEGORY_BAR)
                    ) {
                        CategoryBarChartCard(
                            entries = itemPopularity,
                            onHide = { onHideWidget(AnalyticsWidgetType.ITEM_CATEGORY_BAR) }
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

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            contentColor = OakOrange
        )

        val capturedState = reportUiState
        val capturedAction = pendingReportAction
        if (capturedState != null && capturedAction != null) {
            AndroidView(
                factory = { ctx ->
                    ComposeView(ctx).apply {
                        alpha = 0.01f
                        setContent {
                            AnalyticsReportContent(
                                uiState = capturedState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                            )
                        }
                        post {
                            capturedAction(this)
                            reportUiState = null
                            pendingReportAction = null
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .align(Alignment.TopStart)
            )
        }

        if (uiState.isCreatingReport) {
            AnalyticsReportLoadingOverlay()
        }
    }
}
@Composable
private fun AnalyticsControlsCard(
    phoneNumber: String,
    selectedCountry: CountryCode,
    isLoading: Boolean,
    onPhoneNumberChange: (String) -> Unit,
    onCountryChange: (CountryCode) -> Unit,
    onLoadAllAnalytics: () -> Unit,
    onLoadUserAnalytics: () -> Unit
) {
    val countryOptions = remember {
        listOf(
            CountryCode("🇨🇾", "Cyprus", "+357"),
            CountryCode("🇬🇷", "Greece", "+30")
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "All Users",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary.copy(alpha = 0.5f)
                )

                PrimaryButton(
                    text = if (isLoading) "Loading..." else "Load All Analytics",
                    onClick = onLoadAllAnalytics,
                    enabled = !isLoading
                )
            }

            HorizontalDivider(color = OakOrange.copy(alpha = 0.08f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Specific User",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    CountryCodeDropdown(
                        selectedCountry = selectedCountry,
                        options = countryOptions,
                        onCountrySelected = onCountryChange,
                        modifier = Modifier
                            .width(128.dp)
                            .padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    NumberTextField(
                        value = phoneNumber,
                        onValueChange = { onPhoneNumberChange(it.filter(Char::isDigit)) },
                        label = "Phone number",
                        placeholder = "Enter phone number",
                        modifier = Modifier.weight(1f)
                    )
                }

                SecondaryButton(
                    text = if (isLoading) "Loading..." else "Get User Analytics",
                    onClick = onLoadUserAnalytics,
                    enabled = !isLoading && phoneNumber.isNotBlank()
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "⚠",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }

            SecondaryButton(
                text = "Dismiss",
                onClick = onDismiss,
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
                contentColor = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun AnalyticsReportLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = OakOrange,
                    strokeWidth = 3.dp
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Creating Report",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Preparing your PDF, please wait...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}


