package com.plenumnation.wala.admin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plenumnation.wala.admin.model.AnalyticsPoint
import com.plenumnation.wala.admin.ui.theme.LocalAdminPalette
import kotlin.math.roundToInt

@Composable
fun AdminBrandBadge(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    val palette = LocalAdminPalette.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val crown = Path().apply {
            moveTo(w * 0.20f, h * 0.24f)
            lineTo(w * 0.27f, h * 0.08f)
            lineTo(w * 0.39f, h * 0.18f)
            lineTo(w * 0.48f, h * 0.04f)
            lineTo(w * 0.58f, h * 0.18f)
            lineTo(w * 0.69f, h * 0.09f)
            lineTo(w * 0.74f, h * 0.24f)
            close()
        }
        drawPath(crown, color = palette.accentGold)

        val shield = Path().apply {
            moveTo(w * 0.18f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.58f)
            lineTo(w * 0.18f, h * 0.94f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.linearGradient(listOf(palette.accentRed, palette.accentPurple))
        )

        val inner = Path().apply {
            moveTo(w * 0.35f, h * 0.45f)
            lineTo(w * 0.63f, h * 0.58f)
            lineTo(w * 0.35f, h * 0.73f)
            close()
        }
        drawPath(inner, color = Color.White.copy(alpha = 0.94f))
    }
}

@Composable
fun AdminBackTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    val palette = LocalAdminPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        actions()
    }
}

@Composable
fun AdminHeroBannerCard(
    selectedRange: String,
    ranges: List<String>,
    onRangeSelected: (String) -> Unit
) {
    val palette = LocalAdminPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF5B21B6), Color(0xFF4338CA), Color(0xFF251A5C))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Admin Dashboard",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Welcome to Plenum Nation Admin Panel",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            RangeDropdownChip(
                selected = selectedRange,
                options = ranges,
                onSelect = onRangeSelected,
                containerColor = Color.Black.copy(alpha = 0.25f),
                borderColor = Color.White.copy(alpha = 0.25f)
            )
        }
    }
}

@Composable
fun RangeDropdownChip(
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    containerColor: Color,
    borderColor: Color
) {
    val palette = LocalAdminPalette.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = selected,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Select range",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = palette.surfaceElevated
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, color = palette.textPrimary) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

data class AdminKpiSpec(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

@Composable
fun AdminKpiRow(kpis: List<AdminKpiSpec>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        kpis.forEach { kpi ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(kpi.startColor, kpi.endColor)))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 6.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(kpi.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Text(
                        text = kpi.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = kpi.value,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAnalyticsChartCard(
    points: List<AnalyticsPoint>,
    selectedRange: String,
    ranges: List<String>,
    onRangeSelected: (String) -> Unit
) {
    val palette = LocalAdminPalette.current
    val maxVal = (points.maxOfOrNull { it.value } ?: 100f).coerceAtLeast(10f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accentPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShowChart,
                        contentDescription = null,
                        tint = palette.accentPurple,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Platform Analytics",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                RangeDropdownChip(
                    selected = selectedRange,
                    options = ranges,
                    onSelect = onRangeSelected,
                    containerColor = palette.surfaceElevated,
                    borderColor = palette.border
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.height(130.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    val topLabel = formatCompactCount(maxVal.roundToInt())
                    val midLabel = formatCompactCount((maxVal / 2f).roundToInt())
                    Text(topLabel, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                    Text(midLabel, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                    Text("0", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    val w = size.width
                    val h = size.height
                    val gridColor = palette.border.copy(alpha = 0.65f)
                    for (i in 0..3) {
                        val y = h * (i / 3f)
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                    }
                    if (points.size >= 2) {
                        val stepX = w / (points.size - 1).coerceAtLeast(1)
                        val coords = points.mapIndexed { idx, pt ->
                            val x = idx * stepX
                            val norm = (pt.value / maxVal).coerceIn(0f, 1f)
                            val y = h - (norm * (h * 0.85f)) - h * 0.05f
                            Offset(x, y)
                        }

                        val strokePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 0 until coords.lastIndex) {
                                val p0 = coords[i]
                                val p1 = coords[i + 1]
                                val cx = (p0.x + p1.x) / 2f
                                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                            }
                        }
                        val fillPath = Path().apply {
                            addPath(strokePath)
                            lineTo(coords.last().x, h)
                            lineTo(coords.first().x, h)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(palette.accentPurple.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = strokePath,
                            color = palette.accentPurple,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        coords.forEach { pt ->
                            drawCircle(Color.White, radius = 4.dp.toPx(), center = pt)
                            drawCircle(palette.accentPurple, radius = 2.5.dp.toPx(), center = pt)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    Text(pt.label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                }
            }
        }
    }
}

@Composable
fun AdminModuleTileCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAdminPalette.current
    Surface(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = CircleShape,
                    color = palette.accentRed
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

private fun formatCompactCount(num: Int): String = when {
    num >= 1000 -> "${(num / 100) / 10.0}K".replace(".0", "")
    else -> num.toString()
}
