package com.plenumnation.wala.admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.plenumnation.wala.admin.BuildConfig
import com.plenumnation.wala.admin.ui.components.AdminAnalyticsChartCard
import com.plenumnation.wala.admin.ui.components.AdminBrandBadge
import com.plenumnation.wala.admin.ui.components.AdminHeroBannerCard
import com.plenumnation.wala.admin.ui.components.AdminKpiRow
import com.plenumnation.wala.admin.ui.components.AdminKpiSpec
import com.plenumnation.wala.admin.ui.components.AdminModuleTileCard
import com.plenumnation.wala.admin.ui.theme.LocalAdminPalette
import com.plenumnation.wala.admin.viewmodel.PlenumAdminUiState

@Composable
fun AdminDashboardScreen(
    uiState: PlenumAdminUiState,
    onSelectHeroRange: (String) -> Unit,
    onSelectChartRange: (String) -> Unit,
    onSync: () -> Unit,
    onOpenSongs: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenYoutube: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenAdMob: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAnalyticsSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    val palette = LocalAdminPalette.current
    var showProfileDialog by remember { mutableStateOf(false) }

    val heroRanges = remember { listOf("Today", "This Week", "This Month") }
    val chartRanges = remember { listOf("Last 7 Days", "Last 30 Days", "All Time") }

    val kpis = listOf(
        AdminKpiSpec("Total Users", uiState.totalUsers.toString(), Icons.Rounded.People, Color(0xFF3B82F6), Color(0xFF1D4ED8)),
        AdminKpiSpec("Videos", uiState.totalVideosAndMovies.toString(), Icons.Rounded.PlayArrow, Color(0xFF9333EA), Color(0xFF6D28D9)),
        AdminKpiSpec("Songs", uiState.totalSongs.toString(), Icons.Rounded.MusicNote, Color(0xFF22C55E), Color(0xFF15803D)),
        AdminKpiSpec("Premium", uiState.totalPremiumUsers.toString(), Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B), Color(0xFFB45309))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminBrandBadge(size = 34.dp)
                    Text(
                        text = "Plenum Nation Admin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onSync) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Sync Firebase",
                            tint = if (uiState.isSyncing) palette.accentPurple else palette.textSecondary
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { showProfileDialog = true },
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Admin Profile",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "hero_banner") {
            AdminHeroBannerCard(
                selectedRange = uiState.heroRange,
                ranges = heroRanges,
                onRangeSelected = onSelectHeroRange
            )
        }

        item(key = "kpi_row") {
            AdminKpiRow(kpis = kpis)
        }

        item(key = "analytics_card") {
            AdminAnalyticsChartCard(
                points = uiState.analyticsSeries,
                selectedRange = uiState.chartRange,
                ranges = chartRanges,
                onRangeSelected = onSelectChartRange
            )
        }

        item(key = "module_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminModuleTileCard(
                        title = "Music & Songs",
                        icon = Icons.Rounded.MusicNote,
                        accent = Color(0xFF9333EA),
                        badgeText = uiState.totalSongs.toString(),
                        onClick = onOpenSongs,
                        modifier = Modifier.weight(1f)
                    )
                    AdminModuleTileCard(
                        title = "Videos",
                        icon = Icons.Rounded.PlayCircle,
                        accent = palette.accentRed,
                        badgeText = uiState.totalVideosAndMovies.toString(),
                        onClick = onOpenVideos,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminModuleTileCard(
                        title = "YouTube",
                        icon = Icons.Rounded.OndemandVideo,
                        accent = Color(0xFFDC2626),
                        badgeText = uiState.totalYoutube.toString(),
                        onClick = onOpenYoutube,
                        modifier = Modifier.weight(1f)
                    )
                    AdminModuleTileCard(
                        title = "Users",
                        icon = Icons.Rounded.Group,
                        accent = Color(0xFF3B82F6),
                        badgeText = if (uiState.blockedUsersCount > 0) "${uiState.blockedUsersCount} blk" else null,
                        onClick = onOpenUsers,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminModuleTileCard(
                        title = "Premium & Payments",
                        icon = Icons.Rounded.WorkspacePremium,
                        accent = palette.accentGold,
                        badgeText = if (uiState.pendingPaymentsCount > 0) "${uiState.pendingPaymentsCount} due" else null,
                        onClick = onOpenPayments,
                        modifier = Modifier.weight(1f)
                    )
                    AdminModuleTileCard(
                        title = "Ads & AdMob",
                        icon = Icons.Rounded.Campaign,
                        accent = palette.accentGreen,
                        onClick = onOpenAdMob,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminModuleTileCard(
                        title = "Notifications",
                        icon = Icons.Rounded.Notifications,
                        accent = Color(0xFFFBBF24),
                        badgeText = uiState.notifications.size.toString(),
                        onClick = onOpenNotifications,
                        modifier = Modifier.weight(1f)
                    )
                    AdminModuleTileCard(
                        title = "Analytics & Settings",
                        icon = Icons.Rounded.Settings,
                        accent = Color(0xFF94A3B8),
                        onClick = onOpenAnalyticsSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "sync_status_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = if (uiState.backendConnected) palette.accentGreen else palette.accentGold
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Firebase: ${BuildConfig.FIREBASE_PROJECT_ID}",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${uiState.syncStatusNote} • Revenue: Rs. ${uiState.totalRevenueNpr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
            }
        }

        item(key = "bottom_pad") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showProfileDialog) {
        val session = uiState.session
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Administrator Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Name: ${session?.displayName ?: "Admin"}", fontWeight = FontWeight.Bold)
                    Text("Email: ${session?.email ?: "—"}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = if (session?.firebaseClaimVerified == true) "Firebase Claim: admin=true verified" else "Mode: Local Operator Workspace",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (session?.firebaseClaimVerified == true) palette.accentGreen else palette.accentGold
                    )
                    Text("Firebase Project: ${BuildConfig.FIREBASE_PROJECT_ID}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProfileDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(" Sign Out", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("Close") }
            }
        )
    }
}
