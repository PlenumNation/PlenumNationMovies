package com.plenumnation.wala.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AdminBackground = Color(0xFF0A0B1E)
private val AdminSurface = Color(0xFF14162C)
private val AdminSurfaceElevated = Color(0xFF1B1E3B)
private val AdminBorder = Color(0xFF282B52)
private val AdminAccentPurple = Color(0xFF8B5CF6)
private val AdminAccentRed = Color(0xFFEF4444)
private val AdminAccentGold = Color(0xFFF59E0B)
private val AdminTextPrimary = Color(0xFFF8FAFC)
private val AdminTextSecondary = Color(0xFFA5B4FC)
private val AdminTextMuted = Color(0xFF94A3B8)

private val PlenumAdminDarkScheme = darkColorScheme(
    primary = AdminAccentPurple,
    onPrimary = Color.White,
    secondary = AdminAccentRed,
    onSecondary = Color.White,
    background = AdminBackground,
    onBackground = AdminTextPrimary,
    surface = AdminSurface,
    onSurface = AdminTextPrimary,
    surfaceVariant = AdminSurfaceElevated,
    onSurfaceVariant = AdminTextMuted,
    outline = AdminBorder
)

private data class AdminSection(
    val title: String,
    val detail: String,
    val icon: ImageVector,
    val accent: Color
)

private data class AdminKpi(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MaterialTheme(colorScheme = PlenumAdminDarkScheme) {
                AdminRoot()
            }
        }
    }
}

@Composable
private fun AdminHome() {
    val sections = remember {
        listOf(
            AdminSection(
                title = "Music & Songs",
                detail = "Upload, edit and remove audio catalogue items",
                icon = Icons.Rounded.MusicNote,
                accent = Color(0xFF9333EA)
            ),
            AdminSection(
                title = "Videos",
                detail = "Manage uploaded video catalogue",
                icon = Icons.Rounded.PlayCircle,
                accent = AdminAccentRed
            ),
            AdminSection(
                title = "YouTube",
                detail = "Manage permitted YouTube links and metadata",
                icon = Icons.Rounded.OndemandVideo,
                accent = Color(0xFFDC2626)
            ),
            AdminSection(
                title = "Users",
                detail = "Review accounts and block or unblock users",
                icon = Icons.Rounded.Group,
                accent = Color(0xFF3B82F6)
            ),
            AdminSection(
                title = "Premium & Payments",
                detail = "Plans: Rs. 99 monthly / Rs. 999 yearly; eSewa, Khalti and manual review",
                icon = Icons.Rounded.WorkspacePremium,
                accent = AdminAccentGold
            ),
            AdminSection(
                title = "Ads & AdMob",
                detail = "Configure ad placements and test mode",
                icon = Icons.Rounded.Campaign,
                accent = Color(0xFF22C55E)
            ),
            AdminSection(
                title = "Notifications",
                detail = "Prepare push notification campaigns",
                icon = Icons.Rounded.Notifications,
                accent = Color(0xFFFBBF24)
            ),
            AdminSection(
                title = "Analytics & Settings",
                detail = "View reports and configure app settings",
                icon = Icons.Rounded.Settings,
                accent = Color(0xFF94A3B8)
            )
        )
    }

    val kpis = remember {
        listOf(
            AdminKpi("Total Users", "—", Icons.Rounded.People, Color(0xFF3B82F6), Color(0xFF1D4ED8)),
            AdminKpi("Videos", "—", Icons.Rounded.PlayArrow, Color(0xFF9333EA), Color(0xFF6D28D9)),
            AdminKpi("Songs", "—", Icons.Rounded.MusicNote, Color(0xFF22C55E), Color(0xFF15803D)),
            AdminKpi("Premium", "—", Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B), Color(0xFFB45309))
        )
    }

    val heroRanges = remember { listOf("Today", "This Week", "This Month") }
    val chartRanges = remember { listOf("Last 7 Days", "Last 30 Days", "All Time") }

    var selectedHeroRange by remember { mutableStateOf(heroRanges.first()) }
    var selectedChartRange by remember { mutableStateOf(chartRanges.first()) }
    var selectedSection by remember { mutableStateOf<AdminSection?>(null) }

    Scaffold(
        containerColor = AdminBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminBackground,
                    titleContentColor = AdminTextPrimary
                ),
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 16.dp, end = 4.dp)) {
                        PlenumBrandBadge()
                    }
                },
                title = {
                    Text(
                        text = "Plenum Nation Admin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    Surface(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp),
                        shape = CircleShape,
                        color = AdminSurfaceElevated,
                        border = BorderStroke(1.dp, AdminBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Admin profile",
                                tint = AdminTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminBackground)
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "hero_banner") {
                AdminHeroCard(
                    selectedRange = selectedHeroRange,
                    ranges = heroRanges,
                    onRangeSelected = { selectedHeroRange = it }
                )
            }

            item(key = "kpi_row") {
                KpiRow(kpis = kpis)
            }

            item(key = "analytics_card") {
                AnalyticsPreviewCard(
                    selectedRange = selectedChartRange,
                    ranges = chartRanges,
                    onRangeSelected = { selectedChartRange = it }
                )
            }

            item(key = "selected_detail") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = selectedSection != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        val active = selectedSection
                        if (active != null) {
                            SectionDetailCard(
                                section = active,
                                onDismiss = { selectedSection = null }
                            )
                        }
                    }
                }
            }

            item(key = "section_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    sections.chunked(2).forEach { rowSections ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowSections.forEach { section ->
                                AdminSectionCard(
                                    section = section,
                                    isSelected = selectedSection?.title == section.title,
                                    onClick = {
                                        selectedSection = if (selectedSection?.title == section.title) {
                                            null
                                        } else {
                                            section
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowSections.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item(key = "scaffold_notice") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AdminSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, AdminBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = AdminTextSecondary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Firebase project: plenumnationwala",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = AdminTextPrimary
                            )
                            Text(
                                text = "Initial UI scaffold — secure sign-in, role checks and live data actions must be completed before production use.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AdminTextMuted,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PlenumBrandBadge() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AdminAccentRed, AdminAccentPurple)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "P",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

@Composable
private fun AdminHeroCard(
    selectedRange: String,
    ranges: List<String>,
    onRangeSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, AdminAccentPurple.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF5B21B6),
                            Color(0xFF4338CA),
                            Color(0xFF251A5C)
                        )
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
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Admin Dashboard",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Welcome to Plenum Nation Admin Panel",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            RangeChipDropdown(
                selected = selectedRange,
                options = ranges,
                onSelect = onRangeSelected,
                containerColor = Color.Black.copy(alpha = 0.24f),
                borderColor = Color.White.copy(alpha = 0.22f)
            )
        }
    }
}

@Composable
private fun RangeChipDropdown(
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    containerColor: Color,
    borderColor: Color
) {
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
                horizontalArrangement = Arrangement.spacedBy(2.dp)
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
            containerColor = AdminSurfaceElevated
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = AdminTextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun KpiRow(kpis: List<AdminKpi>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        kpis.forEach { kpi ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(kpi.startColor, kpi.endColor)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = kpi.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = kpi.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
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
private fun AnalyticsPreviewCard(
    selectedRange: String,
    ranges: List<String>,
    onRangeSelected: (String) -> Unit
) {
    val days = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = AdminSurface,
        border = BorderStroke(1.dp, AdminBorder)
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
                        .background(AdminAccentPurple.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShowChart,
                        contentDescription = null,
                        tint = Color(0xFFC4B5FD),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "Platform Analytics",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                RangeChipDropdown(
                    selected = selectedRange,
                    options = ranges,
                    onSelect = onRangeSelected,
                    containerColor = AdminSurfaceElevated,
                    borderColor = AdminBorder
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val horizontalLines = 3
                    val gridColor = AdminBorder.copy(alpha = 0.65f)

                    for (i in 0..horizontalLines) {
                        val y = height * (i.toFloat() / horizontalLines.toFloat())
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val baselineY = height * 0.68f
                    val path = Path().apply {
                        moveTo(0f, baselineY)
                        lineTo(width, baselineY)
                    }
                    drawPath(
                        path = path,
                        color = AdminAccentPurple.copy(alpha = 0.45f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                Surface(
                    modifier = Modifier.align(Alignment.Center),
                    shape = CircleShape,
                    color = AdminSurfaceElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, AdminBorder)
                ) {
                    Text(
                        text = "Live metrics pending Firebase sync",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminTextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminSectionCard(
    section: AdminSection,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) section.accent.copy(alpha = 0.85f) else AdminBorder
    val containerColor = if (isSelected) AdminSurfaceElevated else AdminSurface

    Surface(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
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
                    .background(section.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = section.icon,
                    contentDescription = null,
                    tint = section.accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = section.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = AdminTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SectionDetailCard(
    section: AdminSection,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AdminSurfaceElevated,
        border = BorderStroke(1.dp, section.accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(section.accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = section.icon,
                    contentDescription = null,
                    tint = section.accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextPrimary
                )
                Text(
                    text = section.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminTextMuted
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close details",
                    tint = AdminTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
