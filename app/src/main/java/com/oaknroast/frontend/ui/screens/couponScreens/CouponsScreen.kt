package com.oaknroast.frontend.ui.screens.couponScreens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.coupons.CouponDetailsBottomSheet
import com.oaknroast.frontend.ui.components.coupons.CouponListItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.utils.getCouponPriority
import com.oaknroast.frontend.utils.getCouponStatus
import com.oaknroast.frontend.utils.isCouponExpired
import com.oaknroast.frontend.viewmodel.coupon.CouponUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CouponsScreen(
    couponUiState: CouponUiState,
    selectedCouponQr: ByteArray?,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onCouponClick: (UserCouponDTO) -> Unit,
    onDismissCouponDetails: () -> Unit
) {
    var selectedCoupon by remember { mutableStateOf<UserCouponDTO?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val isLoading = couponUiState is CouponUiState.Loading

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            onRetry()
        }
    )

    LaunchedEffect(isLoading) {
        if (!isLoading) {
            isRefreshing = false
        }
    }

    HandleBackPress(
        onBack = onBackClick
    )

    AppBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pullRefresh(pullRefreshState)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                TitleText("My Coupons")

                Spacer(modifier = Modifier.height(16.dp))

                when (couponUiState) {
                    CouponUiState.Idle,
                    CouponUiState.Loading -> {
                        if (!isRefreshing) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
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
                        val validCoupons = couponUiState.userCoupons
                            .filter { userCoupon ->
                                val couponDetails = couponUiState.allCoupons.find {
                                    it.id == userCoupon.couponId
                                }

                                couponDetails != null &&
                                        !userCoupon.redeemed &&
                                        couponDetails.valid &&
                                        !isCouponExpired(couponDetails.expiryDate)
                            }
                            .sortedBy { userCoupon ->
                                val couponDetails = couponUiState.allCoupons.find {
                                    it.id == userCoupon.couponId
                                }
                                getCouponPriority(userCoupon, couponDetails)
                            }

                        if (validCoupons.isEmpty()) {
                            BodyText("You do not have any valid coupons right now.")
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(validCoupons) { userCoupon ->
                                    val couponDetails = couponUiState.allCoupons.find {
                                        it.id == userCoupon.couponId
                                    }

                                    val status = getCouponStatus(userCoupon, couponDetails)

                                    CouponListItem(
                                        coupon = userCoupon,
                                        couponDetails = couponDetails,
                                        status = status,
                                        onClick = {
                                            selectedCoupon = userCoupon
                                            onCouponClick(userCoupon)
                                        }
                                    )
                                }
                            }
                        }

                        selectedCoupon?.let { userCoupon ->
                            val couponDetails = couponUiState.allCoupons.find {
                                it.id == userCoupon.couponId
                            }

                            CouponDetailsBottomSheet(
                                userCoupon = userCoupon,
                                coupon = couponDetails,
                                qrBytes = selectedCouponQr,
                                onDismiss = {
                                    selectedCoupon = null
                                    onDismissCouponDetails()
                                }
                            )
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = OakOrange
            )
        }
    }
}