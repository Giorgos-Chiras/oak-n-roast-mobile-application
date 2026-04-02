package com.oaknroast.frontend.ui.components.cashier

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.screens.cashier.PreviousOrderSearchMode

@Composable
fun PreviousOrderSearchModeSelector(
    selectedMode: PreviousOrderSearchMode,
    onModeSelected: (PreviousOrderSearchMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PrimaryButton(
            text = "Search by Date",
            onClick = { onModeSelected(PreviousOrderSearchMode.DATE) },
            containerColor = if (selectedMode == PreviousOrderSearchMode.DATE) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier.weight(1f)
        )

        PrimaryButton(
            text = "Search by Phone",
            onClick = { onModeSelected(PreviousOrderSearchMode.PHONE) },
            containerColor = if (selectedMode == PreviousOrderSearchMode.PHONE) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier.weight(1f)
        )
    }
}