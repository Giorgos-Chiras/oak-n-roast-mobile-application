package com.oaknroast.frontend.ui.screens.cashier

import OakHeader
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.ui.components.cashback.CashbackActionCard
import com.oaknroast.frontend.ui.components.coupons.CouponActionCard
import com.oaknroast.frontend.ui.components.text.TitleText
import java.math.BigDecimal

@Composable
fun CashierActionScreen(
    cashbackResult: CashbackLookupResponse?,
    couponResult: CouponLookupResponse?,
    onBackClick: () -> Unit,
    onEarnClick: suspend (userId: Long, amount: BigDecimal) -> Result<String>,
    onRedeemClick: suspend (userId: Long, amount: BigDecimal) -> Result<String>,
    onUseCouponClick: (userCouponId: Long) -> Unit,
    isSubmitting: Boolean = false
) {
    var showCouponDescription by remember { mutableStateOf(false) }

    OakHeader(onBackClick = onBackClick)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        when {
            cashbackResult != null -> {
                TitleText(text = "Cashback Details")

                Spacer(modifier = Modifier.height(16.dp))

                CashbackActionCard(
                    data = cashbackResult,
                    isLoading = isSubmitting,
                    onEarnClick = { amount ->
                        onEarnClick(cashbackResult.userId, amount)
                    },
                    onRedeemClick = { amount ->
                        val result = onRedeemClick(cashbackResult.userId, amount)

                        result.map {
                            BigDecimal(cashbackResult.availableBalance.toString()).min(amount)
                        }
                    }
                )
            }

            couponResult != null -> {
                TitleText(text = "Coupon Details")

                Spacer(modifier = Modifier.height(16.dp))

                CouponActionCard(
                    data = couponResult,
                    showRedemptionDescription = showCouponDescription,
                    onConfirmUse = {
                        onUseCouponClick(couponResult.userCouponId)
                        showCouponDescription = true
                    },
                    onCancel = onBackClick
                )
            }

            else -> {
                TitleText(text = "No details found")
            }
        }
    }
}