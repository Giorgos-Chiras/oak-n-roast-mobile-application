package com.oaknroast.frontend.ui.components.text

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.theme.*

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    readOnly: Boolean = false
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        readOnly = readOnly,
        enabled = !readOnly,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = if (readOnly) TextMuted else TextPrimary
        ),
        label = label?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        },
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = OakOrange,

            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,

            focusedBorderColor = OakOrange,
            unfocusedBorderColor = OakOrange.copy(alpha = 0.6f),

            focusedLabelColor = OakOrange,
            unfocusedLabelColor = TextSecondary,

            disabledTextColor = TextSecondary,
            disabledBorderColor = OakOrange.copy(alpha = 0.4f),
            disabledLabelColor = TextSecondary
        )
    )
}