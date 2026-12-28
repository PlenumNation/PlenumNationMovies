package com.ivor.ivormusic.ui.plenum

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.messaging.FirebaseMessaging
import com.ivor.ivormusic.data.Song
import com.ivor.ivormusic.data.SongSource
import com.ivor.ivormusic.ui.player.PlayerViewModel
import java.util.Locale

private enum class PlenumTab(val label: String) {
    MUSIC("Music"), VIDEO("Videos"), YOUTUBE("YouTube"), NOTICES("Notices")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlenumCatalogScreen(
    onBack: () -> Unit,
    playerViewModel: PlayerViewModel,
    onPlaySong: (Song) -> Unit
) {
    val context = LocalContext.current
    var media by remember { mutableStateOf<List<DocumentSnapshot>>(emptyList()) }
    var notices by remember { mutableStateOf<List<DocumentSnapshot>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var userId by remember { mutableStateOf<String?>(null) }
    var isBlocked by remember { mutableStateOf(false) }
    var isPremium by remember { mutableStateOf(false) }
    var paymentRequests by remember { mutableStateOf<List<DocumentSnapshot>>(emptyList()) }
    var selectedPlan by remember { mutableStateOf("MONTHLY") }
    var selectedGateway by remember { mutableStateOf("ESEWA") }
    var transactionRef by remember { mutableStateOf("") }
    var proofNote by remember { mutableStateOf("") }
    var paymentMessage by remember { mutableStateOf<String?>(null) }
    var paymentSubmitting by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(PlenumTab.MUSIC) }
    var search by remember { mutableStateOf("") }
    var selectedVideo by remember { mutableStateOf<Pair<String, String>?>(null) }

    DisposableEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        var mediaListener: ListenerRegistration? = null
        var noticesListener: ListenerRegistration? = null
        var notificationsListener: ListenerRegistration? = null
        var paymentsListener: ListenerRegistration? = null
        var userListener: ListenerRegistration? = null
        var disposed = false

        mediaListener = db.collection("media")
            .whereEqualTo("status", "published")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    error = exception.localizedMessage ?: "Could not load Plenum catalogue."
                    loading = false
                } else if (snapshot != null) {
                    media = snapshot.documents.sortedByDescending { it.getLong("createdAt") ?: 0L }
                    loading = false
                }
            }

        noticesListener = db.collection("announcements")
            .whereEqualTo("active", true)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) notices = snapshot.documents.sortedByDescending { it.getLong("createdAt") ?: 0L }
            }

        fun attachUser(uid: String) {
            if (disposed) return
            userId = uid
            val userRef = db.collection("users").document(uid)
            userRef.get().addOnSuccessListener { document ->
                if (!document.exists() && !disposed) {
                    userRef.set(
                        mapOf(
                            "uid" to uid,
                            "displayName" to "Koda Listener",
                            "email" to "",
                            "isBlocked" to false,
                            "isPremium" to false,
                            "premiumPlan" to "FREE",
                            "premiumExpiryMs" to 0L,
                            "updatedAt" to System.currentTimeMillis()
                        )
                    )
                }
            }
            userListener?.remove()
            userListener = userRef.addSnapshotListener { document, exception ->
                if (exception != null || document == null || !document.exists()) return@addSnapshotListener
                isBlocked = document.getBoolean("isBlocked") == true
                val expiry = document.getLong("premiumExpiryMs") ?: 0L
                isPremium = document.getBoolean("isPremium") == true && (expiry == 0L || expiry > System.currentTimeMillis())
                try {
                    val messaging = FirebaseMessaging.getInstance()
                    messaging.subscribeToTopic("plenum_all")
                    if (isPremium) {
                        messaging.subscribeToTopic("plenum_premium")
                        messaging.unsubscribeFromTopic("plenum_free")
                    } else {
                        messaging.subscribeToTopic("plenum_free")
                        messaging.unsubscribeFromTopic("plenum_premium")
                    }
                } catch (_: Exception) { }
            }
            notificationsListener?.remove()
            notificationsListener = db.collection("notifications")
                .addSnapshotListener { _, _ -> /* push messages are delivered by FCM */ }
            paymentsListener?.remove()
            paymentsListener = db.collection("paymentRequests")
                .whereEqualTo("uid", uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) paymentRequests = snapshot.documents.sortedByDescending { it.getLong("createdAt") ?: 0L }
                }
        }

        val current = auth.currentUser
        if (current != null) {
            attachUser(current.uid)
        } else {
            auth.signInAnonymously()
                .addOnSuccessListener { result -> result.user?.uid?.let(::attachUser) }
                .addOnFailureListener { exception ->
                    if (!disposed) error = exception.localizedMessage ?: "Anonymous Firebase sign-in failed."
                }
        }

        onDispose {
            disposed = true
            mediaListener?.remove()
            noticesListener?.remove()
            notificationsListener?.remove()
            paymentsListener?.remove()
            userListener?.remove()
        }
    }

    LaunchedEffect(isBlocked) {
        if (isBlocked) {
            playerViewModel.pause()
            selectedVideo = null
        }
    }

    val visibleMedia = remember(media, selectedTab, search, isPremium) {
        media.filter { doc ->
            val type = doc.getString("type").orEmpty().uppercase(Locale.ROOT)
            val tabMatch = when (selectedTab) {
                PlenumTab.MUSIC -> type == "SONG" || type == "MUSIC"
                PlenumTab.VIDEO -> type == "VIDEO" || type == "MOVIE"
                PlenumTab.YOUTUBE -> type == "YOUTUBE"
                PlenumTab.PREMIUM, PlenumTab.NOTICES -> false
            }
            val text = listOf(
                doc.getString("title").orEmpty(),
                doc.getString("subtitle").orEmpty(),
                doc.getString("artistOrDirector").orEmpty(),
                doc.getString("category").orEmpty()
            ).joinToString(" ").lowercase(Locale.ROOT)
            tabMatch && text.contains(search.trim().lowercase(Locale.ROOT))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plenum Nation") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Text(if (isPremium) "PREMIUM" else "FREE", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 16.dp))
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isBlocked) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(
                        "This account is restricted by Plenum Nation Admin. Playback is disabled.",
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlenumTab.entries.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label) }
                    )
                }
            }
            if (selectedTab != PlenumTab.NOTICES && selectedTab != PlenumTab.PREMIUM) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search Plenum catalogue") }
                )
            }
            when {
                loading && media.isEmpty() && selectedTab != PlenumTab.NOTICES -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                selectedTab == PlenumTab.NOTICES -> {
                    if (notices.isEmpty()) Text("No announcements yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(notices, key = { it.id }) { doc ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(doc.getString("title") ?: "Plenum Nation", fontWeight = FontWeight.Bold)
                                    Text(doc.getString("body") ?: doc.getString("message") ?: "")
                                }
                            }
                        }
                    }
                }
                selectedTab == PlenumTab.PREMIUM -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(if (isPremium) "Premium is active" else "Plenum Premium", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("Monthly: रु. ९९  •  Yearly: रु. ९९९")
                                    Text("Choose a plan and submit your transaction reference. Admin will verify the payment manually.")
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(selected = selectedPlan == "MONTHLY", onClick = { selectedPlan = "MONTHLY" }, label = { Text("Monthly रु. 99") })
                                        FilterChip(selected = selectedPlan == "YEARLY", onClick = { selectedPlan = "YEARLY" }, label = { Text("Yearly रु. 999") })
                                    }
                                    Text("Payment method", fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(selected = selectedGateway == "ESEWA", onClick = { selectedGateway = "ESEWA" }, label = { Text("eSewa") })
                                        FilterChip(selected = selectedGateway == "KHALTI", onClick = { selectedGateway = "KHALTI" }, label = { Text("Khalti") })
                                        FilterChip(selected = selectedGateway == "MANUAL", onClick = { selectedGateway = "MANUAL" }, label = { Text("Manual") })
                                    }
                                    OutlinedTextField(
                                        value = transactionRef,
                                        onValueChange = { transactionRef = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Transaction ID / reference") },
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = proofNote,
                                        onValueChange = { proofNote = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Payment proof note (optional)") },
                                        minLines = 2
                                    )
                                    Button(
                                        enabled = !isBlocked && !paymentSubmitting && userId != null && transactionRef.isNotBlank(),
                                        onClick = {
                                            val uid = userId ?: return@Button
                                            paymentSubmitting = true
                                            paymentMessage = null
                                            val now = System.currentTimeMillis()
                                            val amount = if (selectedPlan == "YEARLY") 999L else 99L
                                            val requestId = java.util.UUID.randomUUID().toString()
                                            FirebaseFirestore.getInstance().collection("paymentRequests").document(requestId)
                                                .set(
                                                    mapOf(
                                                        "id" to requestId,
                                                        "uid" to uid,
                                                        "userName" to "Koda Listener",
                                                        "userEmail" to (FirebaseAuth.getInstance().currentUser?.email ?: ""),
                                                        "plan" to selectedPlan,
                                                        "amountNpr" to amount,
                                                        "gateway" to selectedGateway,
                                                        "transactionRef" to transactionRef.trim(),
                                                        "proofNote" to proofNote.trim(),
                                                        "status" to "pending",
                                                        "createdAt" to now,
                                                        "updatedAt" to now
                                                    )
                                                )
                                                .addOnSuccessListener {
                                                    paymentSubmitting = false
                                                    paymentMessage = "Payment request submitted. Waiting for Admin review."
                                                    transactionRef = ""
                                                    proofNote = ""
                                                }
                                                .addOnFailureListener {
                                                    paymentSubmitting = false
                                                    paymentMessage = it.localizedMessage ?: "Could not submit payment request."
                                                }
                                        }
                                    ) { Text(if (paymentSubmitting) "Submitting…" else "Submit payment request") }
                                    if (paymentMessage != null) Text(paymentMessage!!, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        item { Text("Your payment requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                        if (paymentRequests.isEmpty()) {
                            item { Text("No payment requests yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        } else {
                            items(paymentRequests, key = { it.id }) { request ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("रु. ${request.getLong("amountNpr") ?: 0L} • ${request.getString("plan") ?: "MONTHLY"}", fontWeight = FontWeight.SemiBold)
                                        Text("Method: ${request.getString("gateway") ?: "—"}", style = MaterialTheme.typography.bodySmall)
                                        Text("Status: ${request.getString("status") ?: "pending"}", color = MaterialTheme.colorScheme.primary)
                                        request.getString("rejectionReason")?.takeIf { it.isNotBlank() }?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                    }
                                }
                            }
                        }
                    }
                }
                visibleMedia.isEmpty() -> Text(error ?: "No published items in this section yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(visibleMedia, key = { it.id }) { doc ->
                        val title = doc.getString("title") ?: "Untitled"
                        val subtitle = doc.getString("artistOrDirector") ?: doc.getString("subtitle") ?: "Plenum Nation"
                        val poster = doc.getString("posterUrl").orEmpty()
                        val streamUrl = doc.getString("streamUrl") ?: doc.getString("url").orEmpty()
                        val type = doc.getString("type").orEmpty().uppercase(Locale.ROOT)
                        val premiumOnly = doc.getBoolean("isPremiumOnly") == true
                        val locked = premiumOnly && !isPremium
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (poster.isNotBlank()) {
                                    AsyncImage(
                                        model = poster,
                                        contentDescription = title,
                                        modifier = Modifier.size(92.dp, 112.dp),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Box(Modifier.size(92.dp, 112.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(title, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    Text(doc.getString("description").orEmpty(), style = MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(
                                        enabled = !isBlocked && !locked && streamUrl.isNotBlank(),
                                        onClick = {
                                            when (type) {
                                                "SONG", "MUSIC" -> {
                                                    val posterUri = poster.takeIf { it.isNotBlank() }?.let(Uri::parse)
                                                    val song = Song(
                                                        id = doc.id,
                                                        title = title,
                                                        artist = subtitle,
                                                        album = doc.getString("category") ?: "Plenum Nation",
                                                        duration = (doc.getLong("durationSeconds") ?: 0L) * 1000L,
                                                        uri = Uri.parse(streamUrl),
                                                        albumArtUri = posterUri,
                                                        thumbnailUrl = poster.ifBlank { null },
                                                        source = SongSource.LOCAL,
                                                        genre = doc.getString("genre"),
                                                        releaseYear = doc.getLong("releaseYear")?.toInt()
                                                    )
                                                    onPlaySong(song)
                                                }
                                                "YOUTUBE" -> {
                                                    val youtubeId = doc.getString("youtubeId").orEmpty()
                                                    val officialUrl = if (youtubeId.isNotBlank()) "https://www.youtube.com/watch?v=$youtubeId" else streamUrl
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(officialUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                                }
                                                else -> selectedVideo = title to streamUrl
                                            }
                                        }
                                    ) {
                                        Icon(if (locked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(if (locked) "Premium" else if (type == "YOUTUBE") "Open YouTube" else "Play")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedVideo?.let { (title, url) ->
        DirectVideoDialog(title = title, url = url, onDismiss = { selectedVideo = null })
    }
}

@Composable
private fun DirectVideoDialog(title: String, url: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(ExoMediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold)
            AndroidView(
                factory = { viewContext -> PlayerView(viewContext).apply { this.player = player } },
                modifier = Modifier.fillMaxWidth().height(230.dp)
            )
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Close player") }
        }
    }
}
