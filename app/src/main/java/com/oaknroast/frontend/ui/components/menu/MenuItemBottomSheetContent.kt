package com.oaknroast.frontend.ui.components.menu


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.R
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.buildImageUrl

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MenuItemBottomSheetContent(
    menuItem: MenuItemDTO,
    availableCustomizations: List<CustomizationDTO>,
    onAddToCart: (List<CustomizationDTO>, Int, String) -> Unit,
    onClose: () -> Unit
) {
    val groupedCustomizations = remember(availableCustomizations) {
        availableCustomizations.groupBy { it.type }
    }

    var selectedByType by remember(availableCustomizations) {
        mutableStateOf(
            buildDefaultCustomizationSelections(groupedCustomizations)
        )
    }

    var quantity by remember { mutableStateOf(1) }
    var note by remember { mutableStateOf("") }

    val visibleGroupedCustomizations = remember(groupedCustomizations, selectedByType) {
        groupedCustomizations.filterKeys { type ->
            shouldShowCustomizationGroup(
                type = type,
                groupedCustomizations = groupedCustomizations,
                selectedByType = selectedByType
            )
        }
    }

    val visibleTypes = visibleGroupedCustomizations.keys

    val selectedCustomizations = availableCustomizations.filter { customization ->
        val id = customization.id ?: return@filter false
        customization.type in visibleTypes &&
                selectedByType[customization.type] == id
    }

    val totalPrice =
        (menuItem.basePrice + selectedCustomizations.sumOf { it.price }) * quantity

    val expandedSections = remember(visibleGroupedCustomizations.keys) {
        mutableStateMapOf<String, Boolean>().apply {
            visibleGroupedCustomizations.keys.forEachIndexed { index, type ->
                put(type, false)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = 12.dp)
            ) {
                AsyncImage(
                    model = buildImageUrl(menuItem.imagePath),
                    contentDescription = menuItem.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(id = R.drawable.pattern_bean),
                    error = painterResource(id = R.drawable.pattern_bean),
                    fallback = painterResource(id = R.drawable.pattern_bean)
                )

                Spacer(modifier = Modifier.height(16.dp))

                TitleText(
                    text = menuItem.name ?: "Menu Item",
                    color = OakOrange
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = menuItem.description ?: "No description available"
                )

                if (visibleGroupedCustomizations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))

                    TitleText(
                        text = "Customizations",
                        color = OakOrange
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    visibleGroupedCustomizations.forEach { (type, customizationsOfType) ->
                        val isExpanded = expandedSections[type] == true
                        val selectedId = selectedByType[type]
                        val selectedCustomization =
                            customizationsOfType.firstOrNull { it.id == selectedId }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(SurfaceWhite)
                                .border(
                                    width = 1.dp,
                                    color = BorderLight,
                                    shape = RoundedCornerShape(18.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedSections[type] = !isExpanded
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SubtitleText(
                                        text = type.prettyCustomizationName(),
                                        color = TextPrimary
                                    )

                                    if (selectedCustomization != null) {
                                        val subtitle = buildString {
                                            append(selectedCustomization.name)
                                            if (selectedCustomization.price > 0) {
                                                append(" • +€${"%.2f".format(selectedCustomization.price)}")
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        BodyText(
                                            text = subtitle,
                                            color = OakOrange
                                        )
                                    } else if (type.isSyrupCategory()) {
                                        Spacer(modifier = Modifier.height(2.dp))

                                        BodyText(
                                            text = "No Syrup",
                                            color = TextMuted
                                        )
                                    }
                                }

                                Text(
                                    text = if (isExpanded) "−" else "+",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OakOrange
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            start = 12.dp,
                                            end = 12.dp,
                                            bottom = 12.dp
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    customizationsOfType.forEachIndexed { index, customization ->
                                        val id = customization.id ?: return@forEachIndexed
                                        val currentSelectedId = selectedByType[type]
                                        val isSelected = currentSelectedId == id
                                        val isOptionalCategory = type.isSyrupCategory()

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.background)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) OakOrange else BorderLight,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    selectedByType = selectedByType.toMutableMap().apply {
                                                        if (isOptionalCategory && currentSelectedId == id) {
                                                            remove(type)
                                                        } else {
                                                            put(type, id)
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = {
                                                    selectedByType = selectedByType.toMutableMap().apply {
                                                        if (isOptionalCategory && currentSelectedId == id) {
                                                            remove(type)
                                                        } else {
                                                            put(type, id)
                                                        }
                                                    }
                                                },
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = OakOrange,
                                                    unselectedColor = BorderMedium
                                                )
                                            )

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(start = 8.dp)
                                            ) {
                                                SubtitleText(
                                                    text = customization.name,
                                                    color = TextPrimary
                                                )

                                                if (customization.price > 0) {
                                                    BodyText(
                                                        text = "+€${"%.2f".format(customization.price)}",
                                                        color = OakOrange
                                                    )
                                                } else if (type.isSyrupCategory() && index == 0) {
                                                    BodyText(
                                                        text = "Optional",
                                                        color = TextMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                }

                TitleText(
                    text = "Quantity",
                    color = OakOrange
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (quantity > 1) quantity-- },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, OakOrange),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceWhite,
                            contentColor = OakOrange
                        )
                    ) {
                        SubtitleText(
                            text = "-",
                            color = OakOrange
                        )
                    }

                    SubtitleText(
                        text = quantity.toString(),
                        color = TextPrimary
                    )

                    OutlinedButton(
                        onClick = { quantity++ },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, OakOrange),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceWhite,
                            contentColor = OakOrange
                        )
                    ) {
                        SubtitleText(
                            text = "+",
                            color = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TitleText(
                    text = "Note",
                    color = OakOrange
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = {
                        Text(
                            text = "Add a note...",
                            color = TextMuted
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OakOrange,
                        unfocusedBorderColor = BorderLight,
                        cursorColor = OakOrange,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                TitleText(
                    text = "€${"%.2f".format(totalPrice)}",
                    color = OakOrange
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = "Close",
                onClick = onClose,
                modifier = Modifier.weight(1f)
            )

            PrimaryButton(
                text = "Add to Cart",
                onClick = {
                    onAddToCart(selectedCustomizations, quantity, note)
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
@Composable
private fun CustomizationCategoryHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 2.dp)
    )
}

fun String.prettyCustomizationName(): String {
    return lowercase()
        .split("_")
        .joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        }
}

private fun buildDefaultCustomizationSelections(
    groupedCustomizations: Map<String, List<CustomizationDTO>>
): Map<String, Long> {
    val defaults = mutableMapOf<String, Long>()

    groupedCustomizations.forEach { (type, options) ->
        if (!type.isSyrupCategory()) {
            options.firstOrNull()?.id?.let { firstId ->
                defaults[type] = firstId
            }
        }
    }

    return defaults
}
fun shouldShowCustomizationGroup(
    type: String,
    groupedCustomizations: Map<String, List<CustomizationDTO>>,
    selectedByType: Map<String, Long>
): Boolean {
    if (type == "SUGAR_TYPE") {
        val sugarOptions = groupedCustomizations["SUGAR"].orEmpty()

        if (sugarOptions.isEmpty()) return true

        val firstSugarId = sugarOptions.firstOrNull()?.id
        val selectedSugarId = selectedByType["SUGAR"]

        return selectedSugarId != null && selectedSugarId != firstSugarId
    }

    if (type == "MILK_TYPE") {
        val milkOptions = groupedCustomizations["MILK"].orEmpty()

        if (milkOptions.isEmpty()) return true

        val firstMilkId = milkOptions.firstOrNull()?.id
        val selectedMilkId = selectedByType["MILK"]

        return selectedMilkId != null && selectedMilkId != firstMilkId
    }

    return true
}

private fun String.isSyrupCategory(): Boolean {
    return equals("SYRUP", ignoreCase = true)
}

private fun String.isSugarCategory(): Boolean {
    return equals("SUGAR", ignoreCase = true)
}

private fun String.isSugarTypeCategory(): Boolean {
    return equals("SUGAR_TYPE", ignoreCase = true) ||
            equals("SUGAR TYPE", ignoreCase = true)
}