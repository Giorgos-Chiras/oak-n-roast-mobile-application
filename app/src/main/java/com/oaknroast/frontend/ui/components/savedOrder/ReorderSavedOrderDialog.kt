package com.oaknroast.frontend.ui.components.savedOrder

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.checkout.PickupTimeSelector
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary
import java.time.LocalDateTime


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReorderSavedOrderDialog(
    savedOrderName: String,
    order: OrderDTO,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalDateTime?) -> Unit
) {
    val pickupOptions = remember {
        listOf("ASAP", "In 15 min", "In 30 min", "In 45 min", "In 1 hour")
    }

    var selectedTime by remember { mutableStateOf("ASAP") }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(selectedTime.toPickupDateTime())
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OakOrange,
                    contentColor = SurfaceWhite
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = SurfaceWhite
                    )
                } else {
                    Text("Confirm Reorder")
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
                Text("Cancel")
            }
        },
        title = {
            Text(
                text = "Reorder \"$savedOrderName\"?",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "Choose a pickup time before placing this saved order.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = buildString {
                        append(
                            order.items.take(3).joinToString(" • ") {
                                "${it.quantity}x ${it.menuItemName ?: "Item"}"
                            }
                        )
                        if (order.items.size > 3) {
                            append(" • +${order.items.size - 3} more")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                PickupTimeSelector(
                    options = pickupOptions,
                    selectedTime = selectedTime,
                    onTimeSelected = { selectedTime = it }
                )
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = SurfaceWhite
    )
}

@RequiresApi(Build.VERSION_CODES.O)
private fun String.toPickupDateTime(): LocalDateTime? {
    val now = LocalDateTime.now()

    return when (this) {
        "ASAP" -> now.plusMinutes(10)
        "15 min" -> now.plusMinutes(15)
        "30 min" -> now.plusMinutes(30)
        "45 min" -> now.plusMinutes(45)
        "1 hour" -> now.plusHours(1)
        else -> null
    }
}