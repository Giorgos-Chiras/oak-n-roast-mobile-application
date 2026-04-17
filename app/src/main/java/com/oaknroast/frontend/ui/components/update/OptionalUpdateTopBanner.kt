package com.oaknroast.frontend.ui.components.update

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
fun OptionalUpdateTopBanner(
    visible: Boolean,
    title: String,
    message: String,
    onDownloadClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWhite)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TitleText(
                        text = title,
                        color = OakOrange
                    )

                    SubtitleText(
                        text = message,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismissClick
                        ) {
                            Text("Dismiss")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onDownloadClick,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Download")
                        }
                    }
                }
            }
        }
    }
}