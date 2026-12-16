package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldSubtleTint
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyMutedSurface
import com.example.ui.theme.NavySurfaceStroke
import com.example.ui.theme.SlateWhite
import java.util.Locale

@Composable
fun EliteCard(
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (highlightGold) EliteGold.copy(alpha = 0.65f) else NavySurfaceStroke
    val containerColor = if (highlightGold) NavyCardElevated else NavyCard
    val cardModifier = if (onClick != null) {
        modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)
    } else {
        modifier
    }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (highlightGold) 1.2.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = EliteWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(12.dp),
                color = GoldSubtleTint,
                border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrightGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun GoldProgressRing(
    progress: Float,
    centerText: String,
    centerLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 9.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "ringProgress"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = NavyMutedSurface,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(DeepGold, EliteGold, BrightGold, EliteGold)
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = EliteWhite,
                maxLines = 1
            )
            if (centerLabel.isNotBlank()) {
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateWhite,
                    maxLines = 1
                )
            }
        }
    }
}

data class BarChartDatum(
    val label: String,
    val value: Float,
    val valueText: String
)

@Composable
fun GoldBarChart(
    data: List<BarChartDatum>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 140.dp
) {
    val maxVal = (data.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { item ->
                val ratio = (item.value / maxVal).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = item.valueText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.value > 0f) BrightGold else SlateWhite.copy(alpha = 0.5f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Canvas(
                        modifier = Modifier
                            .width(18.dp)
                            .height(chartHeight - 40.dp)
                    ) {
                        drawRoundRect(
                            color = NavyMutedSurface,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                        )
                        if (ratio > 0f) {
                            val barHeight = (size.height * ratio).coerceAtLeast(10.dp.toPx())
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(BrightGold, EliteGold, DeepGold)
                                ),
                                topLeft = Offset(0f, size.height - barHeight),
                                size = Size(size.width, barHeight),
                                cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateWhite,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

data class LineChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun GoldLineChart(
    points: List<LineChartPoint>,
    unitSuffix: String,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 150.dp
) {
    if (points.isEmpty()) return
    val minVal = points.minOf { it.value }
    val maxVal = points.maxOf { it.value }
    val span = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Min ${String.format(Locale.US, "%.1f", minVal)} $unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = SlateWhite
            )
            Text(
                text = "Latest ${String.format(Locale.US, "%.1f", points.last().value)} $unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = BrightGold
            )
            Text(
                text = "Max ${String.format(Locale.US, "%.1f", maxVal)} $unitSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = SlateWhite
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
        ) {
            val padX = 16.dp.toPx()
            val padY = 16.dp.toPx()
            val usableW = (size.width - padX * 2).coerceAtLeast(1f)
            val usableH = (size.height - padY * 2).coerceAtLeast(1f)

            // Horizontal subtle grid lines
            for (g in 0..2) {
                val y = padY + (usableH / 2f) * g
                drawLine(
                    color = NavySurfaceStroke.copy(alpha = 0.6f),
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, p ->
                val x = if (points.size == 1) size.width / 2f
                else padX + (idx.toFloat() / (points.size - 1)) * usableW
                val normY = ((p.value - minVal) / span).coerceIn(0f, 1f)
                val y = padY + usableH * (1f - normY)
                Offset(x, y)
            }

            if (coords.size > 1) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, size.height - padY)
                    lineTo(coords.first().x, size.height - padY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(EliteGold.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    color = BrightGold,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = NavyAbyss, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = BrightGold, radius = 4.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = points.first().label, style = MaterialTheme.typography.labelSmall, color = SlateWhite)
            if (points.size > 2) {
                Text(text = points[points.size / 2].label, style = MaterialTheme.typography.labelSmall, color = SlateWhite)
            }
            if (points.size > 1) {
                Text(text = points.last().label, style = MaterialTheme.typography.labelSmall, color = SlateWhite)
            }
        }
    }
}

@Composable
fun MuscleGroupBadge(
    muscleGroup: String,
    size: Dp = 44.dp
) {
    val icon: ImageVector = when (muscleGroup) {
        "Cardio" -> Icons.AutoMirrored.Filled.DirectionsRun
        "Abs" -> Icons.Filled.SelfImprovement
        "Full Body" -> Icons.Filled.SportsGymnastics
        "Legs" -> Icons.Filled.AccessibilityNew
        "Shoulders", "Chest", "Back" -> Icons.Filled.FitnessCenter
        else -> Icons.Filled.Bolt
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(GoldSubtleTint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "$muscleGroup icon",
            tint = BrightGold,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    EliteCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GoldSubtleTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BrightGold,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = EliteWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateWhite
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(14.dp),
                    color = EliteGold
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyAbyss,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
