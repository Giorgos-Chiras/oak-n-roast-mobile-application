package com.oaknroast.frontend.ui.components.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextSecondary


@Composable
fun OrderStatusChip(status: String) {
    val background = when (status.uppercase()) {
        "COMPLETED" -> Color(0xFFE8F5E9)
        "CANCELLED" -> Color(0xFFFFEBEE)
        "READY" -> Color(0xFFE3F2FD)
        "PREPARING" -> Color(0xFFFFF3E0)
        "PENDING" -> OakOrange
        else -> Color(0xFFF5F5F5)
    }

    val textColor = when (status.uppercase()) {
        "COMPLETED" -> Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFC62828)
        "READY" -> Color(0xFF1565C0)
        "PREPARING" -> Color(0xFFEF6C00)
        "PENDING" -> Color(0xFF6A1B9A)
        else -> TextSecondary
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}