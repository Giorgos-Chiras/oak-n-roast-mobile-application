package com.oaknroast.frontend.ui.components.error

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.theme.ErrorBackground
import com.oaknroast.frontend.ui.theme.ErrorBorder
import com.oaknroast.frontend.ui.theme.ErrorText

@Composable
fun AuthErrorMessage(
    message: String,
    modifier: Modifier = Modifier
) {
    val cleaned = message
        .replace("\"message\"", "")
        .replace("{", "")
        .replace("}", "")
        .replace(":", "")
        .trim()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = ErrorBackground,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = ErrorBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = cleaned,
            color = ErrorText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}