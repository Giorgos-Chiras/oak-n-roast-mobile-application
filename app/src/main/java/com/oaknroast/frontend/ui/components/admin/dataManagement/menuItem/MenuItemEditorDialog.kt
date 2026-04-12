package com.oaknroast.frontend.ui.components.admin.dataManagement.menuItem

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.oaknroast.frontend.ui.components.EnumSelectionField
import com.oaknroast.frontend.ui.components.ModernSectionCard
import com.oaknroast.frontend.ui.components.admin.dataManagement.customization.CustomizationsSelectionSection
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.utils.buildImageUrl

@Composable
fun MenuItemEditorDialog(
    title: String,
    confirmText: String,
    initialName: String,
    initialDescription: String,
    initialPrice: String,
    initialCategory: String,
    initialType: String,
    initialCustomizations: List<String>,
    initialImagePath: String? = null,
    availableCategories: List<String>,
    availableTypes: List<String>,
    availableCustomizations: List<String>,
    isSaving: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        description: String,
        price: String,
        category: String,
        type: String,
        customizations: List<String>,
        imageUri: Uri?
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }
    var price by remember { mutableStateOf(initialPrice) }
    var category by remember { mutableStateOf(initialCategory) }
    val selectedCustomizations = remember {
        mutableStateListOf<String>().apply { addAll(initialCustomizations) }
    }
    var type by remember {
        mutableStateOf(
            if (initialType.isNotBlank()) {
                initialType
            } else {
                inferMenuItemTypeFromCustomizations(initialCustomizations, availableTypes)
            }
        )
    }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var localValidationMessage by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    LaunchedEffect(selectedCustomizations.toList()) {
        type = inferMenuItemTypeFromCustomizations(
            selectedCustomizations = selectedCustomizations,
            availableTypes = availableTypes
        )
    }

    val isDrinkType = type.contains("DRINK", ignoreCase = true)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            tonalElevation = 0.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        TitleText(text = title)
                        Spacer(modifier = Modifier.height(4.dp))
                        SubtitleText(
                            text = if (title.contains("Edit", ignoreCase = true)) {
                                "Update menu item details"
                            } else {
                                "Add a new menu item"
                            }
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                ModernSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localValidationMessage = null
                            },
                            label = "Item Name",
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = description,
                            onValueChange = {
                                description = it
                                localValidationMessage = null
                            },
                            label = "Description",
                            modifier = Modifier.fillMaxWidth()
                        )

                        NumberTextField(
                            value = price,
                            onValueChange = {
                                price = it
                                localValidationMessage = null
                            },
                            label = "Base Price",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ModernSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        EnumSelectionField(
                            label = "Category",
                            selectedValue = category,
                            options = availableCategories,
                            onValueSelected = {
                                category = it
                                localValidationMessage = null
                            }
                        )

                        Text(
                            text = "Type: ${formatEnumLabel(type)}",
                            color = OakOrange,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = if (isDrinkType) {
                                "This item is treated as a drink because it has customizations."
                            } else {
                                "This item is treated as a menu item because it has no customizations."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ModernSectionCard {
                    Column {
                        SubtitleText(text = "Customizations")
                        Spacer(modifier = Modifier.height(10.dp))

                        CustomizationsSelectionSection(
                            availableCustomizations = availableCustomizations,
                            selectedCustomizations = selectedCustomizations,
                            onToggle = { customization ->
                                if (selectedCustomizations.contains(customization)) {
                                    selectedCustomizations.remove(customization)
                                } else {
                                    selectedCustomizations.add(customization)
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ModernSectionCard {
                    Column {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(OakOrange.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    selectedImageUri != null -> {
                                        AsyncImage(
                                            model = selectedImageUri,
                                            contentDescription = "Selected image",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(18.dp)),
                                            contentScale = ContentScale.Fit
                                        )
                                    }

                                    !initialImagePath.isNullOrBlank() -> {
                                        AsyncImage(
                                            model = buildImageUrl(initialImagePath),
                                            contentDescription = "Current image",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(18.dp)),
                                            contentScale = ContentScale.Fit
                                        )
                                    }

                                    else -> {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = null,
                                            tint = OakOrange
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                SecondaryButton(
                                    text = if (selectedImageUri == null && initialImagePath.isNullOrBlank()) {
                                        "Choose Image"
                                    } else {
                                        "Change Image"
                                    },
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    modifier = Modifier.fillMaxWidth(),

                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (selectedImageUri != null) {
                                        "New image selected"
                                    } else if (!initialImagePath.isNullOrBlank()) {
                                        "Using current image"
                                    } else {
                                        "No image selected"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                val combinedError = localValidationMessage ?: errorMessage
                if (!combinedError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = combinedError,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = if (isSaving) "Saving..." else confirmText,
                        onClick = {
                            val parsedPrice = price.toDoubleOrNull()

                            localValidationMessage = when {
                                name.isBlank() -> "Name is required"
                                parsedPrice == null -> "Please enter a valid price"
                                category.isBlank() -> "Please select a category"
                                else -> null
                            }

                            if (localValidationMessage == null) {
                                onConfirm(
                                    name.trim(),
                                    description.trim(),
                                    price.trim(),
                                    category,
                                    type,
                                    selectedCustomizations.toList(),
                                    selectedImageUri
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}


internal fun formatEnumLabel(value: String): String {
    return value
        .lowercase()
        .split("_")
        .joinToString(" ") { part ->
            part.replaceFirstChar { first -> first.uppercase() }
        }
}

private fun inferMenuItemTypeFromCustomizations(
    selectedCustomizations: List<String>,
    availableTypes: List<String>
): String {
    val hasCustomizations = selectedCustomizations.isNotEmpty()

    return if (hasCustomizations) {
        availableTypes.firstOrNull { it.contains("DRINK", ignoreCase = true) }
            ?: availableTypes.firstOrNull()
            ?: ""
    } else {
        availableTypes.firstOrNull { it.contains("MENU", ignoreCase = true) }
            ?: availableTypes.firstOrNull { it.contains("ITEM", ignoreCase = true) }
            ?: availableTypes.firstOrNull()
            ?: ""
    }
}