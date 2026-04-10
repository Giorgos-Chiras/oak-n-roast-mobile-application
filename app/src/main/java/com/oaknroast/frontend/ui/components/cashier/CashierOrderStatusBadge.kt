package com.oaknroast.frontend.ui.components.cashier

//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.dp
//
//
//@Composable
//fun CashierOrderStatusBadge(
//    status: String,
//    modifier: Modifier = Modifier
//) {
//    val colors = cashierStatusColors(status)
//
//    Surface(
//        modifier = modifier,
//        shape = RoundedCornerShape(100),
//        color = colors.container,
//        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.35f))
//    ) {
//        Row(
//            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(8.dp)
//                    .clip(CircleShape)
//                    .background(colors.border)
//            )
//
//            Spacer(modifier = Modifier.width(8.dp))
//
//            Text(
//                text = status.lowercase().replaceFirstChar { it.titlecase() },
//                style = MaterialTheme.typography.labelLarge,
//                color = colors.text
//            )
//        }
//    }
//}
//
//@Composable
//internal fun cashierStatusColors(status: String): CashierStatusColors {
//    return when (status.uppercase()) {
//        "PENDING" -> CashierStatusColors(
//            container = Color(0xFFFFF4E5),
//            border = Color(0xFFE6A23C),
//            text = Color(0xFF9A6700)
//        )
//
//        "PREPARING" -> CashierStatusColors(
//            container = Color(0xFFEAF3FF),
//            border = MaterialTheme.colorScheme.primary,
//            text = MaterialTheme.colorScheme.primary
//        )
//
//        "READY" -> CashierStatusColors(
//            container = Color(0xFFEAF8EE),
//            border = Color(0xFF43A047),
//            text = Color(0xFF2E7D32)
//        )
//
//        "COMPLETED" -> CashierStatusColors(
//            container = Color(0xFFF4F4F5),
//            border = Color(0xFF9E9E9E),
//            text = Color(0xFF616161)
//        )
//
//        "CANCELLED" -> CashierStatusColors(
//            container = Color(0xFFFDECEC),
//            border = Color(0xFFD9534F),
//            text = Color(0xFFB3261E)
//        )
//
//        else -> CashierStatusColors(
//            container = MaterialTheme.colorScheme.surfaceVariant,
//            border = MaterialTheme.colorScheme.outline,
//            text = MaterialTheme.colorScheme.onSurfaceVariant
//        )
//    }
//}
//
//data class CashierStatusColors(
//    val container: Color,
//    val border: Color,
//    val text: Color
//)
//
//
//internal fun statusSuccess(): Color = Color(0xFF3FA55B)
//
//internal fun statusDanger(): Color = Color(0xFFD9534F)