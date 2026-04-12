package com.oaknroast.frontend.ui.components.storeInfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary


@Composable
fun OpeningHoursCard(hours: List<Pair<String, String>>) {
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
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = OakOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }

                TitleText(
                    text = "Opening Hours",
                    color = TextPrimary
                )
            }

            HorizontalDivider(color = OakOrange.copy(alpha = 0.08f))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                hours.forEachIndexed { index, (day, time) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (index % 2 == 0) OakOrange.copy(alpha = 0.03f)
                                else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SubtitleText(
                            text = day,
                            color = TextSecondary
                        )

                        BodyText(
                            text = time,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

internal fun formatOpeningHours(openingHours: String?): List<Pair<String, String>> {
    if (openingHours.isNullOrBlank()) {
        return listOf("Opening Hours" to "Not available")
    }

    return openingHours
        .split(",")
        .mapNotNull { rawPart ->
            val part = rawPart.trim()
            when {
                part.startsWith("Mon-Fri", ignoreCase = true) ->
                    "Mon – Fri" to part.removePrefix("Mon-Fri").trim()
                part.startsWith("Sat", ignoreCase = true) ->
                    "Saturday" to part.removePrefix("Sat").trim()
                part.startsWith("Sun", ignoreCase = true) ->
                    "Sunday" to part.removePrefix("Sun").trim()
                else -> null
            }
        }
        .map { (day, time) ->
            day to time
                .removePrefix(":")
                .trim()
                .replace("-", " - ")
        }
        .ifEmpty { listOf("Opening Hours" to openingHours) }
}