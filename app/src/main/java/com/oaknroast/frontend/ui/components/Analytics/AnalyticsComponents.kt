package com.oaknroast.frontend.ui.components.Analytics

import androidx.compose.foundation.layout.ColumnScope
import kotlin.collections.take

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.AnalyticsDto.CouponUsageDTO
import com.oaknroast.frontend.model.AnalyticsDto.OrderItemCountDTO
import com.oaknroast.frontend.model.AnalyticsDto.OrderedItemSanitizedDTO
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary


@Composable
fun AnalyticsSectionCard(
    title: String,
    onHide: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(
                    text = title,
                    color = TextPrimary
                )

                if (onHide != null) {
                    TextButton(onClick = onHide) {
                        androidx.compose.material3.Text(
                            text = "Hide",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OakOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(10.dp))
            content()
        }
    }
}

@Composable
fun AnalyticsMetricCard(
    title: String,
    value: String,
    onHide: (() -> Unit)? = null
) {
    AnalyticsSectionCard(
        title = title,
        onHide = onHide
    ) {
        androidx.compose.material3.Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MostOrderedItemCard(
    itemName: String,
    itemCategory: String?,
    onHide: (() -> Unit)? = null
) {
    AnalyticsSectionCard(
        title = "Most Ordered Item",
        onHide = onHide
    ) {
        androidx.compose.material3.Text(
            text = itemName,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        if (!itemCategory.isNullOrBlank()) {
            Spacer(modifier = Modifier.size(6.dp))
            BodyText(text = itemCategory)
        }
    }
}

@Composable
fun MostCommonOrderCard(
    items: List<OrderedItemSanitizedDTO>,
    onHide: (() -> Unit)? = null
) {
    AnalyticsSectionCard(
        title = "Most Common Order",
        onHide = onHide
    ) {
        if (items.isEmpty()) {
            BodyText(text = "No data available.")
            return@AnalyticsSectionCard
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items.forEach { item ->
                Column {
                    SubtitleText(
                        text = "${item.menuItem.name ?: "Item"} x${item.quantity}",
                        color = TextPrimary
                    )

                    if (item.customizations.isNotEmpty()) {
                        Spacer(modifier = Modifier.size(4.dp))
                        BodyText(
                            text = item.customizations.joinToString(", ") { it.name ?: "Customization" }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HiddenAnalyticsSection(
    hiddenTitles: List<String>,
    onUnhide: (String) -> Unit
) {
    AnalyticsSectionCard(
        title = "Hidden Analytics"
    ) {
        if (hiddenTitles.isEmpty()) {
            BodyText(text = "No hidden widgets.")
            return@AnalyticsSectionCard
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(hiddenTitles) { title ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = OakOrange.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BodyText(text = title, color = TextPrimary)

                        TextButton(
                            onClick = { onUnhide(title) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            androidx.compose.material3.Text(
                                text = "Unhide",
                                color = OakOrange,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsLegendItem(
    color: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            SubtitleText(text = label, color = TextPrimary)
            BodyText(text = value)
        }
    }
}

@Composable
fun ItemPopularityPieChartCard(
    entries: List<OrderItemCountDTO>,
    onHide: (() -> Unit)? = null
) {
    val chartData = entries.take(6).map {
        PieChartEntry(
            label = it.item.menuItem.name ?: "Item",
            value = it.count.toFloat()
        )
    }

    PieChartAnalyticsCard(
        title = "Item Popularity",
        entries = chartData,
        valueFormatter = { "${it.toInt()} orders" },
        onHide = onHide
    )
}

@Composable
fun CouponUsagePieChartCard(
    entries: List<CouponUsageDTO>,
    onHide: (() -> Unit)? = null
) {
    val chartData = entries.take(6).map {
        PieChartEntry(
            label = it.coupon.name,
            value = it.usageCount.toFloat()
        )
    }

    PieChartAnalyticsCard(
        title = "Coupon Usage",
        entries = chartData,
        valueFormatter = { "${it.toInt()} uses" },
        onHide = onHide
    )
}

data class PieChartEntry(
    val label: String,
    val value: Float
)

@Composable
fun PieChartAnalyticsCard(
    title: String,
    entries: List<PieChartEntry>,
    valueFormatter: (Float) -> String,
    onHide: (() -> Unit)? = null
) {
    AnalyticsSectionCard(
        title = title,
        onHide = onHide
    ) {
        if (entries.isEmpty()) {
            BodyText(text = "No data available.")
            return@AnalyticsSectionCard
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimplePieChart(entries = entries)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                entries.forEachIndexed { index, entry ->
                    AnalyticsLegendItem(
                        color = pieChartColors[index % pieChartColors.size],
                        label = entry.label,
                        value = valueFormatter(entry.value)
                    )
                }
            }
        }
    }
}

private val pieChartColors = listOf(
    OakOrange,
    Color(0xFFD97706),
    Color(0xFFB45309),
    Color(0xFFFB923C),
    Color(0xFFF59E0B),
    Color(0xFFFFB86B)
)

@Composable
fun SimplePieChart(
    entries: List<PieChartEntry>,
    modifier: Modifier = Modifier
) {
    val total = entries.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)

    Canvas(
        modifier = modifier.size(180.dp)
    ) {
        var startAngle = -90f

        entries.forEachIndexed { index, entry ->
            val sweep = (entry.value / total) * 360f
            drawArc(
                color = pieChartColors[index % pieChartColors.size],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height)
            )
            startAngle += sweep
        }

        drawCircle(
            color = SurfaceWhite,
            radius = size.minDimension * 0.26f,
            center = center
        )

        drawArc(
            color = OakOrange.copy(alpha = 0.15f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}