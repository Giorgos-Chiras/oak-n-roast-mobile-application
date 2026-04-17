package com.oaknroast.frontend.ui.components.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.theme.*

@Composable
fun CancelOrderDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    title: String = "Cancel order",
    message: String = "Are you sure you want to cancel this order?",
    confirmText: String = "Yes, cancel",
    dismissText: String = "Keep order",
    isSubmitting: Boolean = false
) {
    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },

        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },

        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },

        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrderCancelled,
                    contentColor = Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(confirmText)
                }
            }
        },

        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = OakOrange
                )
            ) {
                Text(dismissText)
            }
        },

        shape = RoundedCornerShape(20.dp),
        containerColor = SurfaceWhite
    )
}