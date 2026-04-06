package com.oaknroast.frontend.ui.components.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField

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
    showTypeAndCustomizations: Boolean = true,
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
    var type by remember { mutableStateOf(initialType) }
    val selectedCustomizations = remember {
        mutableStateListOf<String>().apply { addAll(initialCustomizations) }
    }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Name",
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Description",
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = price,
                    onValueChange = { price = it },
                    label = "Base Price",
                    modifier = Modifier.fillMaxWidth()
                )

                EnumSelectionField(
                    label = "Category",
                    selectedValue = category,
                    options = availableCategories,
                    onValueSelected = { category = it }
                )

                if (showTypeAndCustomizations) {
                    EnumSelectionField(
                        label = "Type",
                        selectedValue = type,
                        options = availableTypes,
                        onValueSelected = { type = it }
                    )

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

                SubtitleText(text = "Image")

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Choose Image",
                        onClick = { imagePickerLauncher.launch("image/*") }
                    )

                    if (selectedImageUri != null || !initialImagePath.isNullOrBlank()) {
                        val previewModel: Any = selectedImageUri ?: initialImagePath.orEmpty()

                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Selected image",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                text = if (isSaving) "Saving..." else confirmText,
                onClick = {
                    onConfirm(
                        name,
                        description,
                        price,
                        category,
                        type,
                        selectedCustomizations.toList(),
                        selectedImageUri

                    )
                }
            )
        },
        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss
            )
        }
    )
}

@Composable
private fun EnumSelectionField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        SubtitleText(text = label)
        Spacer(modifier = Modifier.height(6.dp))

        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedValue.isBlank()) {
                        "Select $label"
                    } else {
                        formatEnumLabel(selectedValue)
                    },
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(formatEnumLabel(option)) },
                        onClick = {
                            onValueSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizationsSelectionSection(
    availableCustomizations: List<String>,
    selectedCustomizations: List<String>,
    onToggle: (String) -> Unit
) {
    Column {
        SubtitleText(text = "Customizations")
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableCustomizations.forEach { customization ->
                val isSelected = selectedCustomizations.contains(customization)

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .clickable { onToggle(customization) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggle(customization) }
                    )

                    Text(text = formatEnumLabel(customization))

                    if (isSelected) {
                        Spacer(modifier = Modifier.height(0.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private fun formatEnumLabel(value: String): String {
    return value
        .lowercase()
        .split("_")
        .joinToString(" ") { part ->
            part.replaceFirstChar { first -> first.uppercase() }
        }
}