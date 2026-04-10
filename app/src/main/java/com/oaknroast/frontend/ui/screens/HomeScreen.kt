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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.cashback.CashbackCard
import com.oaknroast.frontend.ui.components.coupons.CouponEntryCard
import com.oaknroast.frontend.ui.components.orders.OngoingOrderBanner
import com.oaknroast.frontend.ui.components.savedOrder.SaveOrderDialog
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackUiState
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersUiState


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    activeOrder: OrderDTO? = null,
    isLoadingActiveOrder: Boolean = false,
    cashbackUiState: CashbackUiState = CashbackUiState.Idle,
    savedOrdersUiState: SavedOrdersUiState = SavedOrdersUiState(),
    onCashbackClick: () -> Unit = {},
    onCouponsClick: () -> Unit = {},
    onRetryCashback: () -> Unit = {},
    onViewOrderClick: () -> Unit = {},
    onCancelOrderClick: () -> Unit = {},
    onSaveOrderConfirm: (String) -> Unit = {},
    onDismissSaveMessages: () -> Unit = {},
    isCancelling: Boolean = false
) {
    val hasActiveOrder = activeOrder != null &&
            activeOrder.orderStatus?.uppercase() !in setOf("COMPLETED", "CANCELLED")

    var showSaveOrderDialog by remember { mutableStateOf(false) }
    var showSaveSuccessDialog by remember { mutableStateOf(false) }

    LaunchedEffect(savedOrdersUiState.successMessage) {
        if (savedOrdersUiState.successMessage == "Order saved successfully.") {
            showSaveOrderDialog = false
            showSaveSuccessDialog = true

        }
    }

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

                hasActiveOrder && activeOrder != null -> {
                    OngoingOrderBanner(
                        order = activeOrder,
                        onViewOrderClick = onViewOrderClick,
                        onCancelOrderClick = onCancelOrderClick,
                        onSaveOrderClick = {
                            onDismissSaveMessages()
                            showSaveOrderDialog = true
                        },
                        isCancelling = isCancelling,
                        isSavingOrder = savedOrdersUiState.isSaving
                    )
                }
            }

            CouponEntryCard(
                onClick = onCouponsClick
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showSaveOrderDialog && activeOrder != null) {
        SaveOrderDialog(
            title = "Save Order",
            confirmText = "Save",
            initialName = "",
            isSaving = savedOrdersUiState.isSaving,
            errorMessage = savedOrdersUiState.errorMessage,
            onDismiss = {
                showSaveOrderDialog = false
                onDismissSaveMessages()
            },
            onConfirm = { name ->
                onSaveOrderConfirm(name)
            }
        )
    }

    if (showSaveSuccessDialog) {
        SuccessDialog(
            title = "Order Saved",
            message = "Your order was saved successfully for quick reordering later.",
            onDismiss = {
                showSaveSuccessDialog = false
                onDismissSaveMessages()
            }
        )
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