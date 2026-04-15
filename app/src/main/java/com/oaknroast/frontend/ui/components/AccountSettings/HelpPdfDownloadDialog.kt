package com.oaknroast.frontend.ui.components.AccountSettings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary


@Composable
fun HelpPdfDownloadDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            TitleText(
                text = title,
                color = TextPrimary
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        text = {
            Column {
                SubtitleText(
                    text = "A PDF guide will be downloaded.",
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = message,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Download",
                onClick = onConfirm
            )
        },
        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss
            )
        }
    )
}