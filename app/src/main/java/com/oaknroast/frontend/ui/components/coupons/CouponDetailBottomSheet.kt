package com.oaknroast.frontend.ui.components.coupons

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.WhitePrimary
import com.oaknroast.frontend.utils.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponDetailsBottomSheet(
    userCoupon: UserCouponDTO,
    coupon: CouponDTO?,
    qrBytes: ByteArray?,
    onDismiss: () -> Unit
) {
    val qrImage = remember(qrBytes) { qrBytes?.toImageBitmapOrNull() }

    val isExpired = remember(coupon?.expiryDate) {
        isCouponExpired(coupon?.expiryDate)
    }

    val isAvailable = !userCoupon.redeemed && (coupon?.valid != false) && !isExpired
    val statusText = getCouponStatus(userCoupon, coupon)

    val statusColor = when (statusText) {
        "Redeemed" -> Color(0xFF757575)
        "Expired", "Unavailable" -> Color(0xFFC62828)
        else -> Color(0xFF2E7D32)
    }

    val statusBackground = when (statusText) {
        "Redeemed" -> Color(0xFFF1F1F1)
        "Expired", "Unavailable" -> Color(0xFFFFEBEE)
        else -> WhitePrimary
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    //TODO: Add close button
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 4.dp,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TitleText(
                            text = userCoupon.couponName,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(statusBackground)
                                .border(
                                    width = 1.dp,
                                    color = statusColor,
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            BodyText(
                                text = statusText,
                                color = statusColor
                            )
                        }

                        coupon?.description?.takeIf { it.isNotBlank() }?.let {
                            Spacer(modifier = Modifier.height(16.dp))
                            BodyText(
                                text = it,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 4.dp,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TitleText(
                            text = "Scan at checkout",
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                if (qrImage != null && isAvailable) {
                                    Image(
                                        bitmap = qrImage,
                                        contentDescription = "Coupon QR Code",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp)
                                    )
                                } else {
                                    BodyText(
                                        text = when {
                                            userCoupon.redeemed -> "Coupon already redeemed"
                                            coupon?.valid == false -> "Coupon unavailable"
                                            isExpired -> "Coupon expired"
                                            else -> "QR code unavailable"
                                        },
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        BodyText(
                            text = when {
                                userCoupon.redeemed -> "This coupon has already been used."
                                coupon?.valid == false -> "This coupon is not currently valid."
                                isExpired -> "This coupon is no longer valid."
                                else -> "Show this QR code to the cashier to redeem your coupon."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 4.dp,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        TitleText(
                            text = "Coupon Info",
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Spacer(modifier = Modifier.height(10.dp))

                        DetailRow(
                            label = "Status",
                            value = statusText,
                            valueColor = statusColor
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        DetailRow(
                            label = "Expires",
                            value = formatCouponExpiryDate(coupon?.expiryDate)
                        )

                        if (userCoupon.redeemedAt != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            DetailRow(
                                label = "Redeemed At",
                                value = formatCouponDateTime(userCoupon.redeemedAt)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}