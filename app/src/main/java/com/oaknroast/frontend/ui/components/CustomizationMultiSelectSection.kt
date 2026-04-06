package com.oaknroast.frontend.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.dropdown.formatEnumLabel
import com.oaknroast.frontend.ui.components.text.SubtitleText

@Composable
fun CustomizationMultiSelectSection(
    allOptions: List<String>,
    selectedOptions: List<String>,
    onSelectionChanged: (List<String>) -> Unit
) {
    Column {
        SubtitleText(text = "Customizations")
        Spacer(modifier = Modifier.height(8.dp))

        allOptions.forEach { option ->
            val checked = selectedOptions.contains(option)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val updated = if (checked) {
                            selectedOptions - option
                        } else {
                            selectedOptions + option
                        }
                        onSelectionChanged(updated)
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = {
                        val updated = if (checked) {
                            selectedOptions - option
                        } else {
                            selectedOptions + option
                        }
                        onSelectionChanged(updated)
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(text = formatEnumLabel(option))
            }
        }
    }
}