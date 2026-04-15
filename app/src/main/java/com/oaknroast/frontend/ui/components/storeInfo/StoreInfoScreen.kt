package com.oaknroast.frontend.ui.components.storeInfo


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.OakOrange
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
            }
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
