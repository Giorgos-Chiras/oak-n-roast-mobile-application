package com.oaknroast.frontend.ui.components.menu


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.utils.buildImageUrl

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MenuItemBottomSheetContent(
    menuItem: MenuItemDTO,
    availableCustomizations: List<CustomizationDTO>,
    onAddToCart: (List<CustomizationDTO>, Int, String) -> Unit,
    onClose: () -> Unit
) {
    var selectedByType by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var quantity by remember { mutableStateOf(1) }
    var note by remember { mutableStateOf("") }

    val groupedCustomizations = availableCustomizations.groupBy { it.type }

    val selectedCustomizations = availableCustomizations.filter { customization ->
        val id = customization.id ?: return@filter false
        selectedByType[customization.type] == id
    }

    val totalPrice =
        (menuItem.basePrice + selectedCustomizations.sumOf { it.price }) * quantity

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

        TitleText(
            text = menuItem.name ?: "Menu Item"
        )

        Spacer(modifier = Modifier.height(8.dp))

        BodyText(
            text = menuItem.description ?: "No description available"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TitleText(text = "Customizations")

        Spacer(modifier = Modifier.height(8.dp))

        if (groupedCustomizations.isEmpty()) {
            BodyText(text = "No customizations available")
        } else {
            groupedCustomizations.forEach { (type, customizationsOfType) ->
                SubtitleText(
                    text = type.prettyCustomizationName(),
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    customizationsOfType.forEach { customization ->
                        val id = customization.id ?: return@forEach
                        val selectedId = selectedByType[type]
                        val isSelected = selectedId == id

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedByType = selectedByType.toMutableMap().apply {
                                        put(type, id)
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedByType = selectedByType.toMutableMap().apply {
                                        if (selectedByType[type] == id) {
                                            remove(type)
                                        } else {
                                            put(type, id)
                                        }

                                    }
                                }
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp)
                            ) {
                                SubtitleText(
                                    text = customization.name,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                if (customization.price > 0) {
                                    BodyText(
                                        text = "+€${"%.2f".format(customization.price)}",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        TitleText(text = "Quantity")

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { if (quantity > 1) quantity-- }
            ) {
                SubtitleText(
                    text = "-",
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            SubtitleText(
                text = quantity.toString(),
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedButton(
                onClick = { quantity++ }
            ) {
                SubtitleText(
                    text = "+",
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TitleText(text = "Note")

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = note,
            onValueChange = { note = it },
            placeholder = "Add a note...",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        SubtitleText(
            text = "Total: €${"%.2f".format(totalPrice)}",
            color = MaterialTheme.colorScheme.primary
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
                SubtitleText(
                    text = "Close",
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = {
                    onAddToCart(selectedCustomizations, quantity, note)
                },
                modifier = Modifier.weight(1f)
            ) {
                SubtitleText(
                    text = "Add to Cart",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

fun String.prettyCustomizationName(): String {
    return lowercase()
        .split("_")
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}