package com.oaknroast.frontend.ui.components.storeInfo

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
fun ContactUsCard(
    phoneNumber: String?,
    emailAddress: String?
) {
    val context = LocalContext.current

    val onCallClick: () -> Unit = {
        phoneNumber?.takeIf { it.isNotBlank() }?.let { phone ->
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
            }
            context.startActivity(intent)
        }
    }

    val onEmailClick: () -> Unit = {
        emailAddress?.takeIf { it.isNotBlank() }?.let { email ->
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
            }
            context.startActivity(intent)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            OakOrange.copy(alpha = 0.10f),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = OakOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }

                TitleText(
                    text = "Contact Us",
                    color = TextPrimary
                )
            }

            HorizontalDivider(color = OakOrange.copy(alpha = 0.08f))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ContactInfoRow(
                    icon = Icons.Default.Phone,
                    label = "Phone",
                    value = phoneNumber ?: "Not available"
                )

                ContactInfoRow(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = emailAddress ?: "Not available"
                )

                if (!phoneNumber.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onCallClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OakOrange
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = OakOrange
                        )

                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call Store")
                    }
                }

                if (!emailAddress.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onEmailClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OakOrange
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = OakOrange
                        )

                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Email")
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                OakOrange.copy(alpha = 0.03f),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OakOrange,
            modifier = Modifier.size(18.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SubtitleText(
                text = label,
                color = TextSecondary
            )

            BodyText(
                text = value,
                color = TextPrimary
            )
        }
    }
}