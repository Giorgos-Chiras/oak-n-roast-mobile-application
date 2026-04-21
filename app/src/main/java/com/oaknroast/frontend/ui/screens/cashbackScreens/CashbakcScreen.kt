package com.oaknroast.frontend.ui.screens.cashbackScreens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.oaknroast.frontend.model.CashbackDTOs.CashbackTransactionFilter
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.cashback.CashbackBalanceHeader
import com.oaknroast.frontend.ui.components.cashback.CashbackFilterRow
import com.oaknroast.frontend.ui.components.cashback.CashbackQrCard
import com.oaknroast.frontend.ui.components.cashback.CashbackTransactionItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CashbackScreen(
    cashbackUiState: CashbackUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(CashbackTransactionFilter.ALL) }
    var isRefreshing by remember { mutableStateOf(false) }

    val filteredTransactions = when (cashbackUiState) {
        is CashbackUiState.Success -> {
            when (selectedFilter) {
                CashbackTransactionFilter.ALL -> cashbackUiState.transactions
                CashbackTransactionFilter.EARNED -> cashbackUiState.transactions.filter {
                    it.type.equals("EARN", ignoreCase = true)
                }
                CashbackTransactionFilter.REDEEMED -> cashbackUiState.transactions.filter {
                    it.type.equals("REDEEM", ignoreCase = true)
                }
            }
        }
        else -> emptyList()
    }

    val isLoading = cashbackUiState is CashbackUiState.Loading

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            if (!isRefreshing) {
                isRefreshing = true
                onRetry()
            }
        }
    )

    LaunchedEffect(cashbackUiState) {
        if (cashbackUiState is CashbackUiState.Success || cashbackUiState is CashbackUiState.Error) {
            if (isRefreshing) {
                delay(700)
                isRefreshing = false
            }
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                TitleText("Cashback")

                Spacer(modifier = Modifier.height(16.dp))

                when (cashbackUiState) {
                    CashbackUiState.Idle,
                    CashbackUiState.Loading -> {
                        if (!isRefreshing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    is CashbackUiState.Error -> {
                        SubtitleText(
                            text = cashbackUiState.message,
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

                    is CashbackUiState.Success -> {
                        CashbackBalanceHeader(
                            balance = cashbackUiState.account.balance
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        CashbackQrCard(
                            qrCodeBytes = cashbackUiState.qrCodeBytes
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        TitleText("History")

                        Spacer(modifier = Modifier.height(12.dp))

                        CashbackFilterRow(
                            selectedFilter = selectedFilter,
                            onFilterSelected = { selectedFilter = it }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (filteredTransactions.isEmpty()) {
                            BodyText("No cashback transactions yet.")
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                filteredTransactions.forEach { transaction ->
                                    CashbackTransactionItem(transaction = transaction)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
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