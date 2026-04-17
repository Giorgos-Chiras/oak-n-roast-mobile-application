package com.oaknroast.frontend.ui.components.update

import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun RequiredUpdateDialog(
    title: String,
    message: String,
    onUpdateNow: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            TitleText(
                text = title,
                color = OakOrange
            )
        },
        text = {
            SubtitleText(
                text = message,
                color = TextSecondary
            )
        },
        confirmButton = {
            PrimaryButton(
                text = "Update",
                onClick = onUpdateNow
            )
        },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(20.dp)
    )
}