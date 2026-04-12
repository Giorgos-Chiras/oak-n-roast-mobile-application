package com.oaknroast.frontend.ui.components.Analytics

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.AnalyticsDto.CouponUsageDTO
import com.oaknroast.frontend.model.AnalyticsDto.OrderItemCountDTO
import com.oaknroast.frontend.model.AnalyticsDto.OrderedItemSanitizedDTO
import com.oaknroast.frontend.ui.components.menu.CategoryFilterBar
import com.oaknroast.frontend.ui.components.menu.prettyCategoryName
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary

@Composable
fun AnalyticsSectionCard(
    title: String,
    onHide: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    reportMode: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (reportMode) 0.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )

                if (onHide != null && !reportMode) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onHide)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Hide",
                            style = MaterialTheme.typography.labelMedium,
                            color = OakOrange.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun AnalyticsMetricCard(
    title: String,
    value: String,
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    AnalyticsSectionCard(
        title = title,
        onHide = onHide,
        reportMode = reportMode
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MostOrderedItemCard(
    itemName: String,
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    AnalyticsSectionCard(
        title = "Most Ordered Item",
        onHide = onHide,
        reportMode = reportMode
    ) {
        Text(
            text = itemName,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MostCommonOrderCard(
    items: List<OrderedItemSanitizedDTO>,
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    AnalyticsSectionCard(
        title = "Most Common Order",
        onHide = onHide,
        reportMode = reportMode
    ) {
        if (items.isEmpty()) {
            Text(
                text = "No data available.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.5f)
            )
            return@AnalyticsSectionCard
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${item.menuItem.name ?: "Item"} ×${item.quantity}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (item.customizations.isNotEmpty()) {
                            Text(
                                text = item.customizations.joinToString(" · ") { it.name ?: "Customization" },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                if (item != items.last()) {
                    HorizontalDivider(color = OakOrange.copy(alpha = 0.08f))
                }
            }
        }
    }
}

@Composable
fun ReportActionCard(
    isCreating: Boolean,
    onCreateReport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Analytics Report",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Export visible widgets as PDF",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onCreateReport,
                enabled = !isCreating,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OakOrange,
                    contentColor = Color.White,
                    disabledContainerColor = OakOrange.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (isCreating) "Creating..." else "Create PDF",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun HiddenAnalyticsSection(
    hiddenTitles: List<String>,
    onUnhide: (String) -> Unit
) {
    if (hiddenTitles.isEmpty()) return

    AnalyticsSectionCard(title = "Hidden Widgets") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            hiddenTitles.forEach { title ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OakOrange.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onUnhide(title) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Unhide",
                            style = MaterialTheme.typography.labelMedium,
                            color = OakOrange,
                            fontWeight = FontWeight.SemiBold
                        )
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary.copy(alpha = 0.55f),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ItemPopularityPieChartCard(
    entries: List<OrderItemCountDTO>,
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    var showExplorer by remember { mutableStateOf(false) }

    val visibleEntries = if (reportMode) entries.take(10) else entries.take(5)

    val chartData = visibleEntries.map {
        PieChartEntry(
            label = it.item.menuItem.name ?: "Item",
            value = it.count.toFloat()
        )
    }

    AnalyticsSectionCard(
        title = "Item Popularity",
        onHide = onHide,
        reportMode = reportMode
    ) {
        if (entries.isEmpty()) {
            Text(
                text = "No data available.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.5f)
            )
            return@AnalyticsSectionCard
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimplePieChart(entries = chartData)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chartData.forEachIndexed { index, entry ->
                    AnalyticsLegendItem(
                        color = pieChartColors[index % pieChartColors.size],
                        label = entry.label,
                        value = "${entry.value.toInt()} orders"
                    )
                }
            }

            if (!reportMode && entries.size > 5) {
                OutlinedButton(
                    onClick = { showExplorer = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Text(
                        text = "View All ${entries.size} Items",
                        color = OakOrange,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (!reportMode && showExplorer) {
        ItemPopularityExplorerSheet(
            entries = entries,
            onDismiss = { showExplorer = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemPopularityExplorerSheet(
    entries: List<OrderItemCountDTO>,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(entries) {
        listOf("All") + entries
            .mapNotNull { it.item.menuItem.category }
            .distinct()
            .sorted()
    }

    val filteredEntries = remember(entries, searchQuery, selectedCategory) {
        entries.filter { entry ->
            val matchesCategory = selectedCategory == "All" ||
                    entry.item.menuItem.category == selectedCategory

            val query = searchQuery.trim().lowercase()
            val matchesSearch = query.isBlank() ||
                    (entry.item.menuItem.name?.lowercase()?.contains(query) == true) ||
                    (entry.item.menuItem.description?.lowercase()?.contains(query) == true)

            matchesCategory && matchesSearch
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Item Popularity",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            CategoryFilterBar(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Search",
                placeholder = "Search menu items",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${filteredEntries.size} items",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredEntries) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, OakOrange.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.item.menuItem.name ?: "Item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${entry.count} orders",
                            style = MaterialTheme.typography.bodySmall,
                            color = OakOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBarChartCard(
    entries: List<OrderItemCountDTO>,
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    val grouped = remember(entries) {
        entries
            .groupBy { it.item.menuItem.category.prettyCategoryName() }
            .mapValues { (_, values) -> values.sumOf { it.count } }
            .toList()
            .sortedByDescending { it.second }
    }

    AnalyticsSectionCard(
        title = "Orders by Category",
        onHide = onHide,
        reportMode = reportMode
    ) {
        if (grouped.isEmpty()) {
            Text(
                text = "No data available.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.5f)
            )
            return@AnalyticsSectionCard
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            grouped.forEachIndexed { index, (category, count) ->
                CategoryBarRow(
                    label = category,
                    value = count.toFloat(),
                    maxValue = grouped.maxOf { it.second }.toFloat().coerceAtLeast(1f),
                    color = pieChartColors[index % pieChartColors.size]
                )
            }
        }
    }
}

@Composable
private fun CategoryBarRow(
    label: String,
    value: Float,
    maxValue: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value.toInt().toString(),
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary.copy(alpha = 0.55f),
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(OakOrange.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value / maxValue)
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun CouponUsagePieChartCard(
    entries: List<CouponUsageDTO>,
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    val visibleEntries = if (reportMode) entries.take(10) else entries.take(6)

    val chartData = visibleEntries.map {
        PieChartEntry(
            label = it.coupon.name,
            value = it.usageCount.toFloat()
        )
    }

    PieChartAnalyticsCard(
        title = "Coupon Usage",
        entries = chartData,
        valueFormatter = { "${it.toInt()} uses" },
        onHide = onHide,
        reportMode = reportMode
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
    onHide: (() -> Unit)? = null,
    reportMode: Boolean = false
) {
    AnalyticsSectionCard(
        title = title,
        onHide = onHide,
        reportMode = reportMode
    ) {
        if (entries.isEmpty()) {
            Text(
                text = "No data available.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.5f)
            )
            return@AnalyticsSectionCard
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimplePieChart(entries = entries)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
    Color(0xFFE76F51),
    Color(0xFF2A9D8F),
    Color(0xFFE9C46A),
    Color(0xFF457B9D),
    Color(0xFF8D99AE),
    Color(0xFFF4A261),
    Color(0xFF6D597A),
    Color(0xFF6A994E)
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
            color = OakOrange.copy(alpha = 0.12f),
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