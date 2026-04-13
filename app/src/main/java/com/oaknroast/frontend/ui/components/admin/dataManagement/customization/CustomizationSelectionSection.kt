package com.oaknroast.frontend.ui.components.admin.dataManagement.customization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.admin.dataManagement.menuItem.formatEnumLabel
import com.oaknroast.frontend.ui.theme.OakOrange


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationsSelectionSection(
    availableCustomizations: List<String>,
    selectedCustomizations: List<String>,
    onToggle: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        availableCustomizations.forEach { customization ->
            val selected = selectedCustomizations.contains(customization)

            FilterChip(
                selected = selected,
                onClick = { onToggle(customization) },
                label = {
                    Text(text = formatEnumLabel(customization))
                },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = OakOrange.copy(alpha = 0.12f),
                    selectedLabelColor = OakOrange
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = OakOrange.copy(alpha = 0.35f),
                    selectedBorderColor = OakOrange
                )
            )
        }
    }
}