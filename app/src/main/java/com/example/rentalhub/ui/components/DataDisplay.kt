package com.example.rentalhub.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentalhub.theme.SurfaceBorder
import com.example.rentalhub.theme.SurfaceCard
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.theme.TextSecondary
import com.example.rentalhub.ui.theme.UiDimens

/** Section heading with a teal accent rule and an optional trailing action. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Teal)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
        trailing?.invoke()
    }
}

/** Card wrapper used for grouped content blocks across admin and tenant screens. */
@Composable
fun SurfaceCardBox(
    modifier: Modifier = Modifier,
    contentPadding: Dp = UiDimens.cardPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(UiDimens.cardRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** Compact label/value line used inside detail cards. */
@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}

/**
 * Horizontally scrollable table for report data.
 * [weights] are relative column widths applied against [minTableWidth].
 */
@Composable
fun DataTable(
    headers: List<String>,
    rows: List<List<String>>,
    weights: List<Float>,
    modifier: Modifier = Modifier,
    highlightLastColumn: Boolean = true,
    minTableWidth: Dp = 560.dp,
    onRowClick: ((Int) -> Unit)? = null
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(UiDimens.cardRadius))
            .background(SurfaceCard)
    ) {
        Column(modifier = Modifier.horizontalScroll(scrollState).width(minTableWidth)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceBorder.copy(alpha = 0.35f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                headers.forEachIndexed { index, header ->
                    Text(
                        text = header.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = if (index == headers.lastIndex) TextAlign.End else TextAlign.Start,
                        modifier = Modifier.weight(weights.getOrElse(index) { 1f })
                    )
                }
            }
            rows.forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (onRowClick != null) {
                                Modifier.clickable { onRowClick(rowIndex) }
                            } else {
                                Modifier
                            }
                        )
                        .background(
                            if (rowIndex % 2 == 1) SurfaceBorder.copy(alpha = 0.12f) else Color.Transparent
                        )
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    row.forEachIndexed { colIndex, cell ->
                        val isLast = colIndex == row.lastIndex
                        Text(
                            text = cell,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isLast && highlightLastColumn) Teal else TextSecondary,
                            fontWeight = if (isLast && highlightLastColumn) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = if (isLast) TextAlign.End else TextAlign.Start,
                            modifier = Modifier.weight(weights.getOrElse(colIndex) { 1f })
                        )
                    }
                }
            }
        }
    }
}

data class BarChartEntry(val label: String, val value: Double)

/**
 * Lightweight bar chart for collection trends — avoids pulling in a chart library
 * for what is a handful of bars.
 */
@Composable
fun MiniBarChart(
    entries: List<BarChartEntry>,
    modifier: Modifier = Modifier,
    barColors: List<Color> = listOf(Teal, com.example.rentalhub.theme.Blue),
    valueFormatter: (Double) -> String = { it.toInt().toString() }
) {
    if (entries.isEmpty()) return
    val max = entries.maxOf { it.value }.coerceAtLeast(1.0)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        entries.forEach { entry ->
            val fraction by animateFloatAsState(
                targetValue = (entry.value / max).toFloat().coerceIn(0.02f, 1f),
                animationSpec = tween(600),
                label = "bar-${entry.label}"
            )
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = valueFormatter(entry.value),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(Brush.verticalGradient(barColors))
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

/** Horizontal progress meter used for occupancy rate. */
@Composable
fun ProgressMeter(
    fraction: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = SurfaceBorder,
    colors: List<Color> = listOf(Teal, com.example.rentalhub.theme.Green)
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "progressMeter"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Brush.horizontalGradient(colors))
        )
    }
}
