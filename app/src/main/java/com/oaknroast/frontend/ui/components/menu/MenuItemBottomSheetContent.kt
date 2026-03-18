package com.oaknroast.frontend.ui.components.menu


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.utils.buildImageUrl

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MenuItemBottomSheetContent(
    menuItem: MenuItemDTO,
    onAddToCart: (List<String>, Int) -> Unit,
    onClose: () -> Unit
) {
    var selectedCustomizations by remember { mutableStateOf(setOf<String>()) }
    var quantity by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        AsyncImage(
            model = buildImageUrl(menuItem.imagePath),
            contentDescription = menuItem.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = menuItem.name ?: "Menu Item",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = menuItem.description ?: "No description available",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Customizations",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (menuItem.customization.isEmpty()) {
            Text(
                text = "No customizations available",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                menuItem.customization.forEach { option ->
                    val isSelected = option in selectedCustomizations

                    AssistChip(
                        onClick = {
                            selectedCustomizations =
                                if (isSelected) selectedCustomizations - option
                                else selectedCustomizations + option
                        },
                        label = {
                            Text(
                                text = option.prettyCustomizationName(),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Quantity",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { if (quantity > 1) quantity-- }
            ) {
                Text(
                    text = "-",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedButton(
                onClick = { quantity++ }
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Total: €${"%.2f".format(menuItem.basePrice * quantity)}",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TextButton(
                onClick = onClose,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            PrimaryButton(
                onClick = { onAddToCart(selectedCustomizations.toList(), quantity) },
                modifier = Modifier.weight(1f),
                text = "Add to Cart"
            )

        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

fun String.prettyCustomizationName(): String {
    return lowercase()
        .split("_")
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}