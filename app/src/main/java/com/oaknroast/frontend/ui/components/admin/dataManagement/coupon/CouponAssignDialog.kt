package com.oaknroast.frontend.ui.components.admin.dataManagement.coupon


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange


@Composable
fun CouponAssignDialog(
    couponName: String,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onAssignToAllClick: () -> Unit,
    onAssignToSelectedClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Assign Coupon") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SubtitleText(text = couponName)

                PrimaryButton(
                    text = if (isSaving) "Please wait..." else "Assign to All Customers",
                    onClick = onAssignToAllClick,
                    modifier = Modifier.fillMaxWidth()
                )

                SecondaryButton(
                    text = "Assign to Selected Customers",
                    onClick = onAssignToSelectedClick,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            SecondaryButton(
                text = "Close",
                onClick = onDismiss
            )
        }
    )
}

@Composable
private fun ModernAssignSectionCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}