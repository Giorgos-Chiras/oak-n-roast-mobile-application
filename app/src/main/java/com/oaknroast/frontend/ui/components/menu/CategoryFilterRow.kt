package com.oaknroast.frontend.ui.components.menu


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextOnPrimary
import com.oaknroast.frontend.ui.theme.TextPrimary

@Composable
fun CategoryFilterBar(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 0.dp,
        shadowElevation = 4.dp,
        color = SurfaceWhite,
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEach { category ->
                val selected = category.equals(selectedCategory, ignoreCase = true)

                FilterChip(
                    selected = selected,
                    onClick = { onCategorySelected(category) },
                    shape = RoundedCornerShape(22.dp),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = if (selected) OakOrange else OakOrange.copy(alpha = 0.45f),
                        selectedBorderColor = OakOrange,
                        borderWidth = 1.2.dp
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OakOrange,
                        selectedLabelColor = TextOnPrimary,
                        containerColor = SurfaceWhite,
                        labelColor = TextPrimary
                    ),
                    label = {
                        SubtitleText(
                            text = if (category == "ALL") "All" else category.prettyCategoryName(),
                            color = if (selected) TextOnPrimary else TextPrimary
                        )
                    }
                )
            }
        }
    }
}

fun String.prettyCategoryName(): String {
    return lowercase()
        .split("_")
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}