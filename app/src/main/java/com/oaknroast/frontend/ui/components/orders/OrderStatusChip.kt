package com.oaknroast.frontend.ui.components.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.theme.*


@Composable
fun OrderStatusChip(status: String) {

    val baseColor = when (status.uppercase()) {
        "PENDING" -> OrderPending
        "PREPARING" -> OrderPreparing
        "READY" -> OrderReady
        "CANCELLED" -> OrderCancelled
        "COMPLETED" -> OrderCompleted
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val backgroundColor = WhitePrimary
    val textColor = baseColor

    Box(
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = baseColor.copy(alpha = 0.25f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}