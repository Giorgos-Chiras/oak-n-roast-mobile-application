package com.oaknroast.frontend.ui.components.orders

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OrderCancelled
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
fun CancelOrderDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isSubmitting: Boolean = false
) {
    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        containerColor = MaterialTheme.colorScheme.background,

        title = {
            TitleText(
                text = "Cancel order",
                color = TextPrimary
            )
        },

        text = {
            Column {
                SubtitleText(
                    text = "Are you sure you want to cancel this order?",
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = "This action cannot be undone.",
                    color = TextSecondary
                )
            }
        },

        confirmButton = {
            PrimaryButton(
                text = "Yes, cancel",
                onClick = onConfirm,
                enabled = !isSubmitting,
                isLoading = isSubmitting,
                containerColor = OrderCancelled,
                contentColor = Color.White
            )
        },

        dismissButton = {
            SecondaryButton(
                text = "Keep order",
                onClick = onDismiss,
                enabled = !isSubmitting
            )
        }
    )
}