package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CashbackDTOs.CashbackTransactionFilter
import com.oaknroast.frontend.ui.components.text.BodyText

@Composable
fun CashbackFilterRow(
    selectedFilter: CashbackTransactionFilter,
    onFilterSelected: (CashbackTransactionFilter) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CashbackFilterChip(
            text = "All",
            selected = selectedFilter == CashbackTransactionFilter.ALL,
            onClick = { onFilterSelected(CashbackTransactionFilter.ALL) }
        )
        CashbackFilterChip(
            text = "Earned",
            selected = selectedFilter == CashbackTransactionFilter.EARNED,
            onClick = { onFilterSelected(CashbackTransactionFilter.EARNED) }
        )
        CashbackFilterChip(
            text = "Redeemed",
            selected = selectedFilter == CashbackTransactionFilter.REDEEMED,
            onClick = { onFilterSelected(CashbackTransactionFilter.REDEEMED) }
        )
    }
}

@Composable
fun CashbackFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            BodyText(
                text = text,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}