package com.oaknroast.frontend.ui.screens.couponScreens

import OakHeader
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.coupons.CouponDetailsBottomSheet
import com.oaknroast.frontend.ui.components.coupons.CouponListItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.utils.getCouponPriority
import com.oaknroast.frontend.utils.getCouponStatus
import com.oaknroast.frontend.viewmodel.coupon.CouponUiState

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

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OakHeader()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TitleText("My Coupons")

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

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
                    val sortedCoupons = couponUiState.userCoupons.sortedBy { userCoupon ->
                        val couponDetails = couponUiState.allCoupons.find {
                            it.id == userCoupon.couponId
                        }
                        getCouponPriority(userCoupon, couponDetails)
                    }

                    if (sortedCoupons.isEmpty()) {
                        BodyText("You do not have any coupons yet.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(sortedCoupons) { userCoupon ->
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
    }
}