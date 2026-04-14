package com.oaknroast.frontend.ui.components.AccountSettings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@Composable
fun DeleteAccountWarningDialog(
    phoneNumber: String,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = {
            TitleText(
                text = "Delete Account",
                color = OakOrange
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SubtitleText(
                    text = "You are about to request account deletion."
                )

                BodyText(
                    text = "A verification SMS will be sent to the phone number associated with your account:"
                )

                BodyText(
                    text = phoneNumber,
                    color = OakOrange
                )

                BodyText(
                    text = "Once verified, your account will be disabled immediately. Permanent deletion will follow according to the app's deletion policy."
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