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
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
fun DeleteAccountWarningDialog(
    phoneNumber: String,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            TitleText(
                text = "Delete Account",
                color = TextPrimary
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        text = {
            Column {
                SubtitleText(
                    text = "You are about to request account deletion.",
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = "A verification SMS will be sent to the phone number associated with your account.",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = phoneNumber,
                    color = OakOrange
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = "Once verified, your account will be disabled immediately. Permanent deletion will follow after 14 days.",
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Send SMS",
                onClick = onContinue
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