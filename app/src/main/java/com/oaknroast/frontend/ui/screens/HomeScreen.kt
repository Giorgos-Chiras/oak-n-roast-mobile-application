package com.oaknroast.frontend.ui.screens

import OakHeader
import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.cashback.CashbackCard
import com.oaknroast.frontend.ui.components.coupons.CouponEntryCard
import com.oaknroast.frontend.ui.components.orders.OngoingOrderBanner
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackUiState
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.SurfaceWhite

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    activeOrder: OrderDTO? = null,
    isLoadingActiveOrder: Boolean = false,
    cashbackUiState: CashbackUiState = CashbackUiState.Idle,
    onCashbackClick: () -> Unit = {},
    onCouponsClick: () -> Unit = {},
    onRetryCashback: () -> Unit = {},
    onViewOrderClick: () -> Unit = {},
    onCancelOrderClick: () -> Unit = {},
    isCancelling: Boolean = false
) {
    val hasActiveOrder = activeOrder != null &&
            activeOrder.orderStatus?.uppercase() !in setOf("COMPLETED", "CANCELLED")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        OakHeader()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            CashbackCard(
                cashbackUiState = cashbackUiState,
                onClick = onCashbackClick,
                onRetry = onRetryCashback
            )

            when {
                isLoadingActiveOrder -> {
                    ShimmerOrderBanner()
                }

                hasActiveOrder -> {
                    OngoingOrderBanner(
                        order = activeOrder!!,
                        onViewOrderClick = onViewOrderClick,
                        onCancelOrderClick = onCancelOrderClick,
                        isCancelling = isCancelling
                    )
                }
            }

            CouponEntryCard(
                onClick = onCouponsClick
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ShimmerOrderBanner() {
    val shimmerColors = listOf(
        SurfaceWhite.copy(alpha = 0.6f),
        SurfaceWhite.copy(alpha = 0.2f),
        SurfaceWhite.copy(alpha = 0.6f)
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "shimmerTranslate"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim, 0f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(brush)
    )
}