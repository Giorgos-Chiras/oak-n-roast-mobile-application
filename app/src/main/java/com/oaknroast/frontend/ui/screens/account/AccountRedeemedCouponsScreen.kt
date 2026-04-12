package com.oaknroast.frontend.ui.screens.account

import OakHeader
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.coupons.CouponListItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.viewmodel.coupon.CouponUiState
import androidx.compose.foundation.lazy.items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountRedeemedCouponsScreen(
    couponUiState: CouponUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit
) {
    HandleBackPress(onBack = onBackClick)

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OakHeader(onBackClick = onBackClick)

            Spacer(modifier = Modifier.height(16.dp))

            TitleText("Redeemed Coupons")

            Spacer(modifier = Modifier.height(16.dp))

            when (couponUiState) {
                CouponUiState.Idle,
                CouponUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is CouponUiState.Error -> {
                    Column {
                        SubtitleText(
                            text = couponUiState.message,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(onClick = onRetry) {
                            BodyText(
                                text = "Retry",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                is CouponUiState.Success -> {
                    val redeemedCoupons = couponUiState.userCoupons
                        .filter { it.redeemed }
                        .sortedByDescending { it.redeemedAt ?: "" }

                    if (redeemedCoupons.isEmpty()) {
                        BodyText("You have not redeemed any coupons yet.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(redeemedCoupons) { userCoupon ->
                                val couponDetails = couponUiState.allCoupons.find {
                                    it.id == userCoupon.couponId
                                }

                                CouponListItem(
                                    coupon = userCoupon,
                                    couponDetails = couponDetails,
                                    status = "Redeemed",
                                    onClick = {}
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}