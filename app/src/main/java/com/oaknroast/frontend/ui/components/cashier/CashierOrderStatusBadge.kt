package com.oaknroast.frontend.ui.components.cashier

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CashierOrderStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, borderColor, textColor) = when (status.uppercase()) {
        "PENDING" -> Triple(Color(0xFFFFF3E0), Color(0xFFF39C12), Color(0xFFB26A00))
        "PREPARING" -> Triple(Color(0xFFE3F2FD), Color(0xFF1E88E5), Color(0xFF1565C0))
        "READY" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Color(0xFF1B5E20))
        "COMPLETED" -> Triple(Color(0xFFF3F4F6), Color(0xFF757575), Color(0xFF616161))
        "CANCELLED" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), Color(0xFF8E0000))
        else -> Triple(Color.LightGray, Color.Gray, Color.DarkGray)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = status.lowercase().replaceFirstChar { it.titlecase() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}