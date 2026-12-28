package com.plenumnation.wala.admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.plenumnation.wala.admin.BuildConfig
import com.plenumnation.wala.admin.model.NotificationTarget
import com.plenumnation.wala.admin.model.PaymentGateway
import com.plenumnation.wala.admin.model.PaymentRequest
import com.plenumnation.wala.admin.model.PaymentStatus
import com.plenumnation.wala.admin.model.PlatformConfig
import com.plenumnation.wala.admin.model.SubscriptionPlan
import com.plenumnation.wala.admin.model.UserAccount
import com.plenumnation.wala.admin.ui.components.AdminBackTopBar
import com.plenumnation.wala.admin.ui.theme.LocalAdminPalette
import com.plenumnation.wala.admin.viewmodel.PlenumAdminUiState

@Composable
fun AdminUsersScreen(
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onToggleBlocked: (UserAccount, String) -> Unit,
    onSetPlan: (UserAccount, SubscriptionPlan) -> Unit
) {
    val palette = LocalAdminPalette.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var blockTarget by remember { mutableStateOf<UserAccount?>(null) }
    var blockReason by remember { mutableStateOf("") }
    var planTarget by remember { mutableStateOf<UserAccount?>(null) }

    val filtered = uiState.users.filter { u ->
        val matchQ = query.isBlank() ||
            u.displayName.contains(query, ignoreCase = true) ||
            u.email.contains(query, ignoreCase = true)
        val matchF = when (filter) {
            "Active" -> !u.isBlocked
            "Blocked" -> u.isBlocked
            "Premium" -> u.isPremium
            else -> true
        }
        matchQ && matchF
    }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(
                title = "User Management",
                subtitle = "${uiState.totalUsers} users • ${uiState.blockedUsersCount} blocked",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search user name or email...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Active", "Blocked", "Premium"), key = { "uf_$it" }) { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { "usr_${it.uid}" }) { user ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, if (user.isBlocked) palette.accentRed.copy(alpha = 0.55f) else palette.border)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (user.isBlocked) palette.accentRed.copy(alpha = 0.2f) else palette.accentBlue.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = if (user.isBlocked) palette.accentRed else palette.accentBlue)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.displayName, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = (if (user.isPremium) palette.accentGold else palette.surfaceElevated).copy(alpha = if (user.isPremium) 0.18f else 1f)
                                ) {
                                    Text(
                                        text = if (user.isPremium) user.premiumPlan.label else "Free",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (user.isPremium) palette.accentGold else palette.textMuted,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (user.isBlocked && user.blockReason.isNotBlank()) {
                                Text("Block Reason: ${user.blockReason}", style = MaterialTheme.typography.bodySmall, color = palette.accentRed)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { planTarget = user },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Plan", color = palette.textPrimary)
                                }
                                Button(
                                    onClick = {
                                        if (user.isBlocked) {
                                            onToggleBlocked(user, "")
                                        } else {
                                            blockReason = ""
                                            blockTarget = user
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (user.isBlocked) palette.accentGreen else palette.accentRed
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (user.isBlocked) Icons.Rounded.LockOpen else Icons.Rounded.Block,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (user.isBlocked) "Unblock" else "Block", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val targetToBlock = blockTarget
    if (targetToBlock != null) {
        AlertDialog(
            onDismissRequest = { blockTarget = null },
            title = { Text("Block ${targetToBlock.displayName}?") },
            text = {
                OutlinedTextField(
                    value = blockReason,
                    onValueChange = { blockReason = it },
                    label = { Text("Reason shown to user") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleBlocked(targetToBlock, blockReason)
                        blockTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
                ) { Text("Confirm Block", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { blockTarget = null }) { Text("Cancel") } }
        )
    }

    val targetForPlan = planTarget
    if (targetForPlan != null) {
        AlertDialog(
            onDismissRequest = { planTarget = null },
            title = { Text("Subscription for ${targetForPlan.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubscriptionPlan.entries.forEach { plan ->
                        OutlinedButton(
                            onClick = {
                                onSetPlan(targetForPlan, plan)
                                planTarget = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${plan.label} (Rs. ${plan.defaultPriceNpr})")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { planTarget = null }) { Text("Close") } }
        )
    }
}

@Composable
fun AdminPaymentsScreen(
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onApprove: (PaymentRequest) -> Unit,
    onReject: (PaymentRequest, String) -> Unit,
    onSaveConfig: (PlatformConfig) -> Unit
) {
    val palette = LocalAdminPalette.current
    var statusFilter by remember { mutableStateOf("Pending") }
    var rejectTarget by remember { mutableStateOf<PaymentRequest?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    var monthlyPrice by remember(uiState.config) { mutableStateOf(uiState.config.monthlyPriceNpr.toString()) }
    var yearlyPrice by remember(uiState.config) { mutableStateOf(uiState.config.yearlyPriceNpr.toString()) }
    var esewaId by remember(uiState.config) { mutableStateOf(uiState.config.esewaId) }
    var khaltiId by remember(uiState.config) { mutableStateOf(uiState.config.khaltiPublicId) }

    val filtered = uiState.paymentRequests.filter { req ->
        when (statusFilter) {
            "Pending" -> req.status == PaymentStatus.PENDING
            "Approved" -> req.status == PaymentStatus.APPROVED
            "Rejected" -> req.status == PaymentStatus.REJECTED
            else -> true
        }
    }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(
                title = "Premium & Payments",
                subtitle = "eSewa • Khalti • Manual Verification",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "pricing_gateways") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Subscription Pricing & Gateways", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = monthlyPrice,
                                onValueChange = { monthlyPrice = it },
                                label = { Text("Monthly (NPR)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = yearlyPrice,
                                onValueChange = { yearlyPrice = it },
                                label = { Text("Yearly (NPR)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = esewaId, onValueChange = { esewaId = it }, label = { Text("eSewa ID") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = khaltiId, onValueChange = { khaltiId = it }, label = { Text("Khalti ID") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Button(
                            onClick = {
                                onSaveConfig(
                                    uiState.config.copy(
                                        monthlyPriceNpr = monthlyPrice.toIntOrNull() ?: 99,
                                        yearlyPriceNpr = yearlyPrice.toIntOrNull() ?: 999,
                                        esewaId = esewaId.trim(),
                                        khaltiPublicId = khaltiId.trim()
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                        ) {
                            Text("Save Pricing & Merchant IDs", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item(key = "pay_filter") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Pending", "Approved", "Rejected", "All"), key = { "pf_$it" }) { f ->
                        FilterChip(selected = statusFilter == f, onClick = { statusFilter = f }, label = { Text(f) })
                    }
                }
            }

            items(filtered, key = { "pr_${it.id}" }) { req ->
                val statusColor = when (req.status) {
                    PaymentStatus.APPROVED -> palette.accentGreen
                    PaymentStatus.REJECTED -> palette.accentRed
                    PaymentStatus.PENDING -> palette.accentGold
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${req.userName} • ${req.plan.label}", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(req.userEmail, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.16f)) {
                                Text(req.status.displayName, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text("${req.gateway.displayName} • Rs. ${req.amountNpr} • Ref: ${req.transactionRef}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        if (req.proofNote.isNotBlank()) {
                            Text(req.proofNote, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        }
                        if (req.status == PaymentStatus.PENDING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onApprove(req) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGreen)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve VIP", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        rejectReason = ""
                                        rejectTarget = req
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.accentRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reject", color = palette.accentRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val rTarget = rejectTarget
    if (rTarget != null) {
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text("Reject Payment ${rTarget.transactionRef}") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Rejection reason") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReject(rTarget, rejectReason)
                        rejectTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
                ) { Text("Confirm Reject", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminAdMobScreen(
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onSaveConfig: (PlatformConfig) -> Unit
) {
    val palette = LocalAdminPalette.current
    var adsEnabled by remember(uiState.config) { mutableStateOf(uiState.config.adsEnabled) }
    var testMode by remember(uiState.config) { mutableStateOf(uiState.config.admobTestMode) }
    var appId by remember(uiState.config) { mutableStateOf(uiState.config.admobAppId) }
    var bannerId by remember(uiState.config) { mutableStateOf(uiState.config.bannerUnitId) }
    var interstitialId by remember(uiState.config) { mutableStateOf(uiState.config.interstitialUnitId) }
    var rewardedId by remember(uiState.config) { mutableStateOf(uiState.config.rewardedUnitId) }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(title = "Ads & AdMob Settings", subtitle = "Monetization & Google Test Ads", onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable AdMob Ads (Free Users Only)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("VIP members remain 100% ad-free", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        }
                        Switch(checked = adsEnabled, onCheckedChange = { adsEnabled = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Test Ads Mode", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("Recommended during development & QA", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        }
                        Switch(checked = testMode, onCheckedChange = { testMode = it })
                    }

                    OutlinedButton(
                        onClick = {
                            testMode = true
                            appId = "ca-app-pub-3940256099942544~3347511713"
                            bannerId = "ca-app-pub-3940256099942544/6300978111"
                            interstitialId = "ca-app-pub-3940256099942544/1033173712"
                            rewardedId = "ca-app-pub-3940256099942544/5224354917"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = palette.accentGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Load Official Google Test Ad Units", color = palette.textPrimary)
                    }

                    OutlinedTextField(value = appId, onValueChange = { appId = it }, label = { Text("AdMob App ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bannerId, onValueChange = { bannerId = it }, label = { Text("Banner Ad Unit ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = interstitialId, onValueChange = { interstitialId = it }, label = { Text("Interstitial Ad Unit ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = rewardedId, onValueChange = { rewardedId = it }, label = { Text("Rewarded Ad Unit ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            onSaveConfig(
                                uiState.config.copy(
                                    adsEnabled = adsEnabled,
                                    admobTestMode = testMode,
                                    admobAppId = appId.trim(),
                                    bannerUnitId = bannerId.trim(),
                                    interstitialUnitId = interstitialId.trim(),
                                    rewardedUnitId = rewardedId.trim()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentGreen)
                    ) {
                        Text("Save AdMob Settings", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNotificationsScreen(
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onSendNotification: (String, String, NotificationTarget, String) -> Unit,
    onDeleteNotification: (String) -> Unit
) {
    val palette = LocalAdminPalette.current
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var target by remember { mutableStateOf(NotificationTarget.ALL) }
    var linkedMediaId by remember { mutableStateOf("") }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(title = "Push Notifications", subtitle = "Broadcast updates to User App", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "notif_composer") {
                Surface(shape = RoundedCornerShape(16.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Compose Push Notification", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notification Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message Body") }, modifier = Modifier.fillMaxWidth())

                        Text("Audience", style = MaterialTheme.typography.labelMedium, color = palette.textMuted)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NotificationTarget.entries, key = { "ntg_${it.name}" }) { t ->
                                FilterChip(selected = target == t, onClick = { target = t }, label = { Text(t.label) })
                            }
                        }

                        OutlinedTextField(
                            value = linkedMediaId,
                            onValueChange = { linkedMediaId = it },
                            label = { Text("Optional Media ID (e.g. mov_pathaan)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                onSendNotification(title, message, target, linkedMediaId)
                                title = ""
                                message = ""
                                linkedMediaId = ""
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send Notification", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items(uiState.notifications, key = { "admn_${it.id}" }) { n ->
                Surface(shape = RoundedCornerShape(14.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = palette.accentGold)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.title, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(n.message, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                            Text("Target: ${n.target.label}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        IconButton(onClick = { onDeleteNotification(n.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = palette.accentRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAnalyticsSettingsScreen(
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onSaveConfig: (PlatformConfig) -> Unit,
    onToggleTheme: () -> Unit,
    onUpdateRtdbUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val palette = LocalAdminPalette.current
    var maintenance by remember(uiState.config) { mutableStateOf(uiState.config.maintenanceMode) }
    var allowReg by remember(uiState.config) { mutableStateOf(uiState.config.allowRegistrations) }
    var ytEnabled by remember(uiState.config) { mutableStateOf(uiState.config.youtubeEnabled) }
    var rtdbUrl by remember(uiState.customRtdbUrl) { mutableStateOf(uiState.customRtdbUrl.ifBlank { BuildConfig.FIREBASE_RTDB_URL }) }

    val approvedPayments = uiState.paymentRequests.filter { it.status == PaymentStatus.APPROVED }
    val totalRev = approvedPayments.sumOf { it.amountNpr }.coerceAtLeast(1)
    val esewaRev = approvedPayments.filter { it.gateway == PaymentGateway.ESEWA }.sumOf { it.amountNpr }
    val khaltiRev = approvedPayments.filter { it.gateway == PaymentGateway.KHALTI }.sumOf { it.amountNpr }
    val manualRev = approvedPayments.filter { it.gateway == PaymentGateway.MANUAL }.sumOf { it.amountNpr }
    val topMedia = uiState.media.sortedByDescending { it.viewCount }.take(5)

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(title = "Analytics & App Settings", subtitle = "Earnings, Platform Rules & Firebase", onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Earnings breakdown
            Surface(shape = RoundedCornerShape(16.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = palette.accentGold)
                        Text("Earnings & Revenue Analytics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    Text("Total Approved Revenue: Rs. ${uiState.totalRevenueNpr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = palette.accentGreen)
                    GatewayProgressRow("eSewa", esewaRev, totalRev, palette.accentGreen)
                    GatewayProgressRow("Khalti", khaltiRev, totalRev, palette.accentPurple)
                    GatewayProgressRow("Manual QR / Bank", manualRev, totalRev, palette.accentBlue)
                }
            }

            // Top watched content
            Surface(shape = RoundedCornerShape(16.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top Performing Content", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    topMedia.forEach { m ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.title, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text("${m.viewCount} views", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }
                }
            }

            // Platform controls
            Surface(shape = RoundedCornerShape(16.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Platform & Appearance Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(if (uiState.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, contentDescription = null, tint = palette.accentPurple)
                            Text("Midnight Dark Admin Theme", color = palette.textPrimary)
                        }
                        Switch(checked = uiState.darkMode, onCheckedChange = { onToggleTheme() })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Allow New User Registrations", color = palette.textPrimary)
                        Switch(checked = allowReg, onCheckedChange = { allowReg = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Official YouTube Integration", color = palette.textPrimary)
                        Switch(checked = ytEnabled, onCheckedChange = { ytEnabled = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Maintenance Mode", color = palette.accentRed)
                        Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                    }
                    Button(
                        onClick = {
                            onSaveConfig(
                                uiState.config.copy(
                                    maintenanceMode = maintenance,
                                    allowRegistrations = allowReg,
                                    youtubeEnabled = ytEnabled
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple)
                    ) { Text("Apply Platform Rules", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }

            // Firebase config
            Surface(shape = RoundedCornerShape(16.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = palette.accentGreen)
                        Text("Firebase Sync (${BuildConfig.FIREBASE_PROJECT_ID})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    OutlinedTextField(value = rtdbUrl, onValueChange = { rtdbUrl = it }, label = { Text("Realtime Database URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onSyncNow, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync")
                        }
                        Button(onClick = { onUpdateRtdbUrl(rtdbUrl) }, modifier = Modifier.weight(1f)) {
                            Text("Save URL")
                        }
                    }
                }
            }

            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out of Admin App", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GatewayProgressRow(name: String, amount: Int, total: Int, color: Color) {
    val palette = LocalAdminPalette.current
    val frac = (amount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
            Text("Rs. $amount", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = color,
            trackColor = palette.border
        )
    }
}
