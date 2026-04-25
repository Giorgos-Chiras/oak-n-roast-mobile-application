package com.oaknroast.frontend.ui.components.storeInfo


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoUiState
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoViewModel


@Composable
fun StoreInfoScreen(
    viewModel: StoreInfoViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
        ) {
            when (val state = uiState) {
                is StoreInfoUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = OakOrange)
                    }
                }

                is StoreInfoUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EmptyStateCard(state.message)
                            PrimaryButton(
                                text = "Retry",
                                onClick = { viewModel.loadStoreInfo() }
                            )
                        }
                    }
                }

                is StoreInfoUiState.Success -> {
                    StoreInfoContent(storeInfo = state.storeInfo)
                }
            }
        }
    }
}

@Composable
private fun StoreInfoContent(storeInfo: StoreInfoDTO) {
    val openingHoursRows = formatOpeningHours(storeInfo.openingHours)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            CashbackHeroCard(
                cashbackRate = storeInfo.cashbackRate.stripTrailingZeros().toPlainString()
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AddressCard(address = storeInfo.address ?: "Address not available")

                ContactUsCard(
                    phoneNumber = storeInfo.phoneNumber,
                    emailAddress = storeInfo.emailAddress
                )

                OpeningHoursCard(hours = openingHoursRows)

                AboutUsCard()
            }
        }
    }
}

@Composable
private fun AboutUsCard() {
    val teamMembers = listOf(
        "Giorgos Chiras", "Sofia Kalaitsidou", "Xenia Paschali", "Michalis Gavriel", "Alkiviades Ellinides"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, OakOrange.copy(alpha = 0.18f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = OakOrange,
                    modifier = Modifier.size(20.dp)
                )
                TitleText(text = "About the Development Team", color = TextPrimary)
            }

            BodyText(
                text = "This system was developed by third-year students of the Department of Electrical Engineering, Computer Engineering and Informatics at the Cyprus University of Technology, under the supervision of Professor Andreas S. Andreou, as part of the course \"Software Engineering  Project and Professional Practice\" of the Computer Engineering and Informatics degree.",
                color = TextSecondary
            )

            HorizontalDivider(
                color = OakOrange.copy(alpha = 0.12f),
                thickness = 1.dp
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SubtitleText(text = "Development Team", color = TextPrimary)

                teamMembers.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(OakOrange, shape = CircleShape)
                        )
                        BodyText(text = member, color = TextSecondary)
                    }
                }
            }

            HorizontalDivider(
                color = OakOrange.copy(alpha = 0.12f),
                thickness = 1.dp
            )

            BodyText(
                text = "Limassol, May 2026\nCopyright © Cyprus University of Technology",
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun CashbackHeroCard(cashbackRate: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        OakOrange,
                        OakOrange.copy(alpha = 0.88f),
                        Color(0xFFB85C38)
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .offset(x = 34.dp, y = (-18).dp)
                .background(
                    Color.White.copy(alpha = 0.06f),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-24).dp, y = 24.dp)
                .background(
                    Color.White.copy(alpha = 0.05f),
                    shape = CircleShape
                )
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.18f)
            ) {
                SubtitleText(
                    text = "Rewards",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            TitleText(
                text = "Earn $cashbackRate% cashback",
                color = Color.White
            )

            BodyText(
                text = "On every eligible purchase at Oak n' Roast.",
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}