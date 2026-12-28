package com.plenumnation.wala.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.plenumnation.wala.BuildConfig
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.MediaType
import com.plenumnation.wala.model.PaymentGateway
import com.plenumnation.wala.model.PaymentStatus
import com.plenumnation.wala.model.SubscriptionPlan
import com.plenumnation.wala.ui.theme.LocalPlenumPalette
import com.plenumnation.wala.viewmodel.PlenumUserUiState

@Composable
fun FavoritesWatchlistScreen(
    uiState: PlenumUserUiState,
    onBack: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onRemoveWatchlist: (String) -> Unit
) {
    val palette = LocalPlenumPalette.current
    var tabIndex by remember { mutableIntStateOf(0) }
    val itemsList = if (tabIndex == 0) {
        uiState.catalog.filter { uiState.favoriteIds.contains(it.id) }
    } else {
        uiState.catalog.filter { uiState.watchlistIds.contains(it.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Text("Favorites & Watchlist", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        }

        TabRow(selectedTabIndex = tabIndex, containerColor = palette.surfaceElevated, modifier = Modifier.clip(RoundedCornerShape(12.dp))) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Favorites (${uiState.favoriteIds.size})") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Watchlist (${uiState.watchlistIds.size})") })
        }

        if (itemsList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (tabIndex == 0) "No favorites yet. Tap the heart on any movie or song." else "Your watchlist is empty.",
                    color = palette.textMuted
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(itemsList, key = { "fw_${tabIndex}_${it.id}" }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenMedia(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(Color(item.paletteStartHex), Color(item.paletteEndHex)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${item.type.name} • ${item.artistOrDirector}", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                            }
                            IconButton(onClick = {
                                if (tabIndex == 0) onRemoveFavorite(item.id) else onRemoveWatchlist(item.id)
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = palette.accentRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WatchHistoryScreen(
    uiState: PlenumUserUiState,
    onBack: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val palette = LocalPlenumPalette.current
    val items = uiState.continueWatchingItems

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                }
                Text("Watch History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            }
            if (items.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text("Clear All", color = palette.accentRed)
                }
            }
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No watch history yet.", color = palette.textMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { "wh_${it.first.id}" }) { (media, entry) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenMedia(media) },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(listOf(Color(media.paletteStartHex), Color(media.paletteEndHex)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(media.title, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text("${(entry.progressFraction * 100).toInt()}% watched", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                                }
                                IconButton(onClick = { onRemoveItem(media.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = palette.textMuted)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { entry.progressFraction },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                color = palette.accentRed,
                                trackColor = palette.border
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    uiState: PlenumUserUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenLinkedMedia: (MediaItem) -> Unit
) {
    val palette = LocalPlenumPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                }
                Text("Notifications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            }
            if (uiState.unreadNotificationCount > 0) {
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", color = palette.accentPurple)
                }
            }
        }

        if (uiState.notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("You're all caught up!", color = palette.textMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.notifications, key = { "nt_${it.id}" }) { notif ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onMarkRead(notif.id)
                                val linked = uiState.catalog.firstOrNull { it.id == notif.mediaId }
                                if (linked != null) onOpenLinkedMedia(linked)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (notif.isRead) palette.surface else palette.surfaceElevated,
                        border = BorderStroke(1.dp, if (notif.isRead) palette.border else palette.accentPurple.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.accentPurple.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = palette.accentPurple)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(notif.title, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(notif.message, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                            }
                            if (!notif.isRead) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(palette.accentRed))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumMembershipScreen(
    uiState: PlenumUserUiState,
    onBack: () -> Unit,
    onSubmitPayment: (SubscriptionPlan, PaymentGateway, String, String) -> Unit
) {
    val palette = LocalPlenumPalette.current
    val config = uiState.platformConfig
    var selectedPlan by remember { mutableStateOf(SubscriptionPlan.MONTHLY) }
    var selectedGateway by remember { mutableStateOf(PaymentGateway.ESEWA) }
    var txRef by remember { mutableStateOf("") }
    var proofNote by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Text("Plenum Nation VIP", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Color(0xFF4338CA), Color(0xFF1E1B4B))))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = palette.accentGold)
                    Text(
                        text = if (uiState.currentUser?.isPremium == true) "Active VIP Member (${uiState.currentUser.premiumPlan.label})" else "Upgrade to Plenum Premium",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = "Ad-free 4K movies, exclusive VIP titles, lossless music & priority support.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlanOptionCard(
                title = "Monthly",
                price = "Rs. ${config.monthlyPriceNpr}",
                subtitle = "30 Days Access",
                selected = selectedPlan == SubscriptionPlan.MONTHLY,
                onClick = { selectedPlan = SubscriptionPlan.MONTHLY },
                modifier = Modifier.weight(1f)
            )
            PlanOptionCard(
                title = "Yearly",
                price = "Rs. ${config.yearlyPriceNpr}",
                subtitle = "Best Value • Save 16%",
                selected = selectedPlan == SubscriptionPlan.YEARLY,
                onClick = { selectedPlan = SubscriptionPlan.YEARLY },
                modifier = Modifier.weight(1f)
            )
        }

        Text("Select Payment Gateway", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaymentGateway.entries.forEach { gw ->
                FilterChip(
                    selected = selectedGateway == gw,
                    onClick = { selectedGateway = gw },
                    label = { Text(gw.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accentPurple,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val targetAccount = when (selectedGateway) {
                    PaymentGateway.ESEWA -> "eSewa ID: ${config.esewaId} (${config.esewaMerchantName})"
                    PaymentGateway.KHALTI -> "Khalti ID: ${config.khaltiPublicId} (${config.khaltiMerchantName})"
                    PaymentGateway.MANUAL -> "Bank / Fonepay QR: Mention sender name & receipt number"
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = palette.accentGold)
                    Text(targetAccount, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                OutlinedTextField(
                    value = txRef,
                    onValueChange = { txRef = it },
                    label = { Text("Transaction Reference / Wallet ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = proofNote,
                    onValueChange = { proofNote = it },
                    label = { Text("Optional Payment Note / Sender Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        onSubmitPayment(selectedPlan, selectedGateway, txRef, proofNote)
                        txRef = ""
                        proofNote = ""
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                ) {
                    Text("Submit for Admin Verification", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }

        if (uiState.paymentRequests.isNotEmpty()) {
            Text("Recent Payment Submissions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            uiState.paymentRequests.forEach { req ->
                val statusColor = when (req.status) {
                    PaymentStatus.APPROVED -> palette.accentGreen
                    PaymentStatus.REJECTED -> palette.accentRed
                    PaymentStatus.PENDING -> palette.accentGold
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${req.plan.label} • Rs. ${req.amountNpr}", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("${req.gateway.displayName} • Ref: ${req.transactionRef}", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                            if (req.rejectionReason.isNotBlank()) {
                                Text("Note: ${req.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = palette.accentRed)
                            }
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.16f)) {
                            Text(
                                text = req.status.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPlenumPalette.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) palette.surfaceElevated else palette.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.accentGold else palette.border)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                }
            }
            Text(price, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = palette.accentGold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
        }
    }
}

@Composable
fun ProfileSettingsScreen(
    uiState: PlenumUserUiState,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPremium: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSetQuality: (String) -> Unit,
    onToggleAutoplay: () -> Unit,
    onUpdateRtdbUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val palette = LocalPlenumPalette.current
    var showQualityDialog by remember { mutableStateOf(false) }
    var showBackendDialog by remember { mutableStateOf(false) }
    val user = uiState.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Profile & Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(palette.accentPurple, palette.accentRed))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(user?.displayName ?: "Guest Viewer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text(user?.email ?: "Not signed in", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (user?.isPremium == true) "VIP Membership (${user.premiumPlan.label})" else "Free Membership",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (user?.isPremium == true) palette.accentGold else palette.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Library & Account Shortcuts
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column {
                SettingsNavItem(Icons.Rounded.Favorite, "Favorites & Watchlist", "${uiState.favoriteIds.size} favs • ${uiState.watchlistIds.size} saved", palette.accentRed, onOpenFavorites)
                SettingsNavItem(Icons.Rounded.History, "Watch History", "${uiState.watchHistory.size} watched titles", palette.accentBlue, onOpenHistory)
                SettingsNavItem(Icons.Rounded.Notifications, "Notifications", "${uiState.unreadNotificationCount} unread alerts", palette.accentPurple, onOpenNotifications)
                SettingsNavItem(Icons.Rounded.WorkspacePremium, "Premium Membership", "Monthly Rs. ${uiState.platformConfig.monthlyPriceNpr} / Yearly Rs. ${uiState.platformConfig.yearlyPriceNpr}", palette.accentGold, onOpenPremium)
            }
        }

        // Preferences
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Preferences & Playback", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(if (uiState.preferences.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, contentDescription = null, tint = palette.accentPurple)
                        Column {
                            Text("Dark Streaming Theme", color = palette.textPrimary, fontWeight = FontWeight.Medium)
                            Text(if (uiState.preferences.darkMode) "Midnight Dark active" else "Warm Light active", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        }
                    }
                    Switch(checked = uiState.preferences.darkMode, onCheckedChange = { onToggleDarkMode() })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.accentGreen)
                        Text("Autoplay Next Episode / Track", color = palette.textPrimary, fontWeight = FontWeight.Medium)
                    }
                    Switch(checked = uiState.preferences.autoplayNext, onCheckedChange = { onToggleAutoplay() })
                }

                SettingsNavItem(
                    icon = Icons.Rounded.HighQuality,
                    title = "Streaming Quality",
                    subtitle = uiState.preferences.videoQuality,
                    accent = palette.accentBlue,
                    onClick = { showQualityDialog = true }
                )

                SettingsNavItem(
                    icon = Icons.Rounded.CloudDone,
                    title = "Firebase Backend Sync",
                    subtitle = "${BuildConfig.FIREBASE_PROJECT_ID} • ${uiState.syncStatusMessage}",
                    accent = palette.accentGreen,
                    onClick = { showBackendDialog = true }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onSyncNow,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sync Now")
            }
            Button(
                onClick = onSignOut,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showQualityDialog) {
        val qualities = listOf("Auto", "4K Ultra HD", "1080p HD", "720p HD", "480p Data Saver")
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Preferred Video Quality") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    qualities.forEach { q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSetQuality(q)
                                    showQualityDialog = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(q)
                            if (uiState.preferences.videoQuality == q) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.accentPurple)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQualityDialog = false }) { Text("Close") } }
        )
    }

    if (showBackendDialog) {
        var urlText by remember { mutableStateOf(uiState.preferences.customRtdbUrl.ifBlank { BuildConfig.FIREBASE_RTDB_URL }) }
        AlertDialog(
            onDismissRequest = { showBackendDialog = false },
            title = { Text("Firebase Sync Configuration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Connected Project ID: ${BuildConfig.FIREBASE_PROJECT_ID}", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = urlText,
                        onValueChange = { urlText = it },
                        label = { Text("Firebase RTDB URL") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateRtdbUrl(urlText)
                    showBackendDialog = false
                }) { Text("Save & Sync") }
            },
            dismissButton = { TextButton(onClick = { showBackendDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsNavItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    val palette = LocalPlenumPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textMuted)
    }
}
