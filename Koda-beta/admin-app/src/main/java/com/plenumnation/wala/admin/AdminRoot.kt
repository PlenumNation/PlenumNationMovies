package com.plenumnation.wala.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

private val AdminBackground = Color(0xFF0A0B1E)
private val AdminSurface = Color(0xFF14162C)
private val AdminSurfaceElevated = Color(0xFF1B1E3B)
private val AdminAccentPurple = Color(0xFF8B5CF6)
private val AdminAccentRed = Color(0xFFEF4444)
private val AdminTextPrimary = Color(0xFFF8FAFC)
private val AdminTextSecondary = Color(0xFFA5B4FC)
private val AdminTextMuted = Color(0xFF94A3B8)

private val auth by lazy { FirebaseAuth.getInstance() }
private val db by lazy { FirebaseFirestore.getInstance() }
private val storage by lazy { FirebaseStorage.getInstance() }

private enum class AdminTab(val label: String) {
    OVERVIEW("Overview"), MUSIC("Music"), VIDEOS("Videos"), YOUTUBE("YouTube"),
    USERS("Users"), PAYMENTS("Payments"), NOTICES("Notices"), SETTINGS("Settings")
}

@Composable
fun AdminRoot() {
    var signedIn by remember { mutableStateOf(auth.currentUser != null) }
    var verified by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(signedIn) {
        if (signedIn) {
            busy = true
            auth.currentUser?.getIdToken(true)
                ?.addOnSuccessListener { result ->
                    verified = result.claims["admin"] == true
                    if (!verified) error = "यो खातामा Firebase admin=true अधिकार छैन। Firebase Admin SDK बाट अधिकार दिनुपर्छ।"
                    busy = false
                }?.addOnFailureListener {
                    verified = false
                    error = it.localizedMessage ?: "Admin अधिकार जाँच हुन सकेन।"
                    busy = false
                } ?: run { signedIn = false; busy = false }
        } else verified = false
    }

    if (verified) {
        AdminWorkspace(onSignOut = {
            auth.signOut()
            signedIn = false
            verified = false
            error = null
        })
    } else {
        AdminLogin(
            email = email, onEmail = { email = it },
            password = password, onPassword = { password = it },
            busy = busy, error = error,
            onLogin = {
                if (email.isBlank() || password.isBlank()) {
                    error = "Email र password दुवै लेख्नुहोस्।"
                } else {
                    busy = true
                    error = null
                    auth.signInWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { signedIn = true }
                        .addOnFailureListener {
                            busy = false
                            error = it.localizedMessage ?: "Login असफल भयो।"
                        }
                }
            }
        )
    }
}

@Composable
private fun AdminLogin(
    email: String, onEmail: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    busy: Boolean, error: String?, onLogin: () -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = AdminBackground) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp).wrapContentHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("PLENUM NATION", color = AdminAccentPurple, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
            Text("Admin Control Center", color = AdminTextPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("सुरक्षित Admin खाताबाट मात्र प्रवेश गर्न सकिन्छ।", color = AdminTextMuted)
            OutlinedTextField(email, onEmail, Modifier.fillMaxWidth(), label = { Text("Admin email") }, singleLine = true)
            OutlinedTextField(password, onPassword, Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true)
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            Button(onClick = onLogin, Modifier.fillMaxWidth(), enabled = !busy) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Secure Sign In")
            }
            Text("Admin अधिकार app भित्रबाट आफैँ सिर्जना हुँदैन। Firebase custom claim आवश्यक छ।", color = AdminTextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AdminWorkspace(onSignOut: () -> Unit) {
    var tab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var media by remember { mutableStateOf(listOf<DocumentSnapshot>()) }
    var users by remember { mutableStateOf(listOf<DocumentSnapshot>()) }
    var payments by remember { mutableStateOf(listOf<DocumentSnapshot>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val approvedRevenue = remember(payments) {
        payments.filter { it.getString("status") == "approved" }.sumOf {
            it.getLong("amountNpr") ?: it.getLong("amount") ?: 0L
        }
    }

    DisposableEffect(refresh) {
        val regs = mutableListOf<ListenerRegistration>()
        regs += db.collection("media").addSnapshotListener { s, e ->
            if (e != null) error = e.localizedMessage else media = s?.documents ?: emptyList()
        }
        regs += db.collection("users").addSnapshotListener { s, e ->
            if (e != null) error = e.localizedMessage else users = s?.documents ?: emptyList()
        }
        regs += db.collection("paymentRequests").addSnapshotListener { s, e ->
            if (e != null) error = e.localizedMessage else payments = s?.documents ?: emptyList()
        }
        onDispose { regs.forEach { it.remove() } }
    }

    Scaffold(
        containerColor = AdminBackground,
        topBar = {
            TopAppBar(
                title = { Text("Plenum Nation Admin", color = AdminTextPrimary, fontWeight = FontWeight.Bold) },
                actions = { TextButton(onClick = onSignOut) { Text("Sign out") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AdminBackground)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AdminSurface) {
                listOf(AdminTab.OVERVIEW, AdminTab.MUSIC, AdminTab.VIDEOS, AdminTab.YOUTUBE, AdminTab.USERS, AdminTab.PAYMENTS, AdminTab.NOTICES, AdminTab.SETTINGS).forEach { item ->
                    NavigationBarItem(
                        selected = tab == item, onClick = { tab = item },
                        icon = { Text(item.label.take(1)) }, label = { Text(item.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            if (error != null) item { Text(error!!, color = MaterialTheme.colorScheme.error) }
            when (tab) {
                AdminTab.OVERVIEW -> {
                    item { Text("Live overview", color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                    item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminMetric("Users", users.size.toString(), Modifier.weight(1f))
                        AdminMetric("Media", media.size.toString(), Modifier.weight(1f))
                        AdminMetric("Pending", payments.count { it.getString("status") == "pending" }.toString(), Modifier.weight(1f))
                    } }
                    item { AdminMetric("Approved revenue", "रु. $approvedRevenue", Modifier.fillMaxWidth()) }
                    item { Text("Recent media", color = AdminTextPrimary, style = MaterialTheme.typography.titleMedium) }
                    items(media.take(8), key = { it.id }) { doc -> MediaRow(doc, onDelete = { deleteMediaDocument(doc) }) }
                }
                AdminTab.MUSIC -> item { MediaManager("music", media.filter { it.getString("type")?.equals("SONG", true) == true || it.getString("type")?.equals("music", true) == true }) }
                AdminTab.VIDEOS -> item { MediaManager("video", media.filter { it.getString("type")?.uppercase() in setOf("VIDEO", "MOVIE") }) }
                AdminTab.YOUTUBE -> item { MediaManager("youtube", media.filter { it.getString("type")?.equals("YOUTUBE", true) == true }) }
                AdminTab.USERS -> {
                    item { Text("User management", color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall) }
                    items(users, key = { it.id }) { user ->
                        val blocked = user.getBoolean("isBlocked") == true || user.getBoolean("blocked") == true
                        Card(colors = CardDefaults.cardColors(containerColor = AdminSurface)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(user.getString("displayName") ?: user.getString("email") ?: user.id, color = AdminTextPrimary)
                                    Text(user.id, color = AdminTextMuted, style = MaterialTheme.typography.labelSmall)
                                    Text(if (blocked) "Blocked" else "Active", color = if (blocked) AdminAccentRed else Color(0xFF22C55E))
                                }
                                TextButton(onClick = {
                                    user.reference.update(
                                        "isBlocked", !blocked,
                                        "blockReason", if (!blocked) "Suspended by Plenum Nation Administrator." else "",
                                        "updatedAt", System.currentTimeMillis()
                                    ).addOnFailureListener { error = it.localizedMessage }
                                }) { Text(if (blocked) "Unblock" else "Block") }
                            }
                        }
                    }
                }
                AdminTab.PAYMENTS -> {
                    item { Text("Payment approvals", color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall) }
                    items(payments, key = { it.id }) { p ->
                        Card(colors = CardDefaults.cardColors(containerColor = AdminSurface)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val amountNpr = p.getLong("amountNpr") ?: p.getLong("amount") ?: p.getDouble("amountNpr")?.toLong() ?: 0L
                                Text("Rs. $amountNpr • ${p.getString("gateway") ?: p.getString("provider") ?: "Manual"}", color = AdminTextPrimary, fontWeight = FontWeight.Bold)
                                Text("Plan: ${p.getString("plan") ?: "—"} • Ref: ${p.getString("transactionRef") ?: "—"}", color = AdminTextSecondary)
                                Text("UID: ${p.getString("uid") ?: "—"}", color = AdminTextMuted)
                                p.getString("proofNote")?.takeIf { it.isNotBlank() }?.let {
                                    Text("Proof: $it", color = AdminTextMuted, maxLines = 3)
                                }
                                Text("Status: ${p.getString("status") ?: "unknown"}", color = AdminTextSecondary)
                                if (p.getString("status") == "pending") Row {
                                    TextButton(onClick = {
                                        if (p.getString("uid").isNullOrBlank()) {
                                            error = "Payment request is missing the user UID."
                                        } else {
                                            approvePayment(p) { error = it }
                                        }
                                    }) { Text("Approve") }
                                    TextButton(onClick = {
                                        p.reference.update(
                                            mapOf("status" to "rejected", "rejectionReason" to "Rejected by administrator",
                                                "reviewedAt" to System.currentTimeMillis(),
                                                "reviewedBy" to (auth.currentUser?.uid ?: "admin"))
                                        ).addOnFailureListener { error = it.localizedMessage }
                                    }) { Text("Reject") }
                                }
                            }
                        }
                    }
                }
                AdminTab.NOTICES -> item { NoticeComposer() }
                AdminTab.SETTINGS -> {
                    item { Text("App settings", color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall) }
                    item { Text("Premium plans: रु. ९९ / महिना • रु. ९९९ / वर्ष", color = AdminTextPrimary) }
                    item { Text("AdMob test/live IDs र payment merchant credentials server-side configuration बाट मात्र राख्नुहोस्।", color = AdminTextMuted) }
                    item { OutlinedButton(onClick = { refresh++ }) { Text("Refresh live data") } }
                }
            }
        }
    }
}

@Composable
private fun AdminMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = AdminSurfaceElevated)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = AdminTextMuted)
            Text(value, color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MediaManager(type: String, items: List<DocumentSnapshot>) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var posterUrl by remember { mutableStateOf("") }
    var premiumOnly by remember { mutableStateOf(false) }
    var featured by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var editingId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selectedUri = it }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(when(type) { "music" -> "Music & Songs"; "video" -> "Video library"; else -> "YouTube catalogue" }, color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Title") }, singleLine = true)
        OutlinedTextField(subtitle, { subtitle = it }, Modifier.fillMaxWidth(), label = { Text("Artist / category") }, singleLine = true)
        if (type == "youtube") {
            OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), label = { Text("YouTube video URL") })
        } else {
            OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), label = { Text("Media URL (optional if uploading)") })
            OutlinedButton(onClick = { picker.launch(if (type == "music") "audio/*" else "video/*") }) { Text(if (selectedUri == null) "Choose file" else "File selected") }
        }
        OutlinedTextField(posterUrl, { posterUrl = it }, Modifier.fillMaxWidth(), label = { Text("Poster / artwork URL (optional)") }, singleLine = true)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Switch(checked = featured, onCheckedChange = { featured = it })
                Text("Featured")
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Switch(checked = premiumOnly, onCheckedChange = { premiumOnly = it })
                Text("Premium only")
            }
        }
        OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("Description") }, minLines = 2)
        Button(
            enabled = !busy && title.isNotBlank() && (url.isNotBlank() || selectedUri != null),
            onClick = {
                busy = true
                message = null
                var uploadedPath: String? = null
                val save: (String) -> Unit = { finalUrl ->
                    val now = System.currentTimeMillis()
                    val mediaType = when (type) { "music" -> "SONG"; "video" -> "VIDEO"; else -> "YOUTUBE" }
                    val doc = hashMapOf<String, Any>(
                        "title" to title.trim(),
                        "subtitle" to subtitle.trim(),
                        "artistOrDirector" to subtitle.trim(),
                        "category" to subtitle.trim().ifBlank { "Entertainment" },
                        "genre" to "Entertainment",
                        "description" to description.trim(),
                        "streamUrl" to finalUrl,
                        "posterUrl" to posterUrl.trim(),
                        "youtubeId" to if (type == "youtube") extractYouTubeId(finalUrl) else "",
                        "type" to mediaType,
                        "releaseYear" to java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                        "durationSeconds" to 0,
                        "rating" to 4.5,
                        "isTrending" to false,
                        "isPopular" to false,
                        "isFeatured" to featured,
                        "isRecentlyAdded" to true,
                        "isPremiumOnly" to premiumOnly,
                        "status" to "published",
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                    uploadedPath?.let { doc["storagePath"] = it }
                    val currentId = editingId
                    if (currentId != null) {
                        val oldPath = items.firstOrNull { it.id == currentId }?.getString("storagePath")
                        db.collection("media").document(currentId).update(doc)
                            .addOnSuccessListener {
                                if (!uploadedPath.isNullOrBlank() && !oldPath.isNullOrBlank() && oldPath != uploadedPath) {
                                    storage.reference.child(oldPath).delete()
                                }
                                busy = false
                                title = ""; subtitle = ""; url = ""; description = ""; posterUrl = ""
                                premiumOnly = false; featured = false
                                selectedUri = null; editingId = null
                                message = "Media updated."
                            }
                            .addOnFailureListener { busy = false; message = it.localizedMessage }
                    } else {
                        db.collection("media").add(doc)
                            .addOnSuccessListener {
                                busy = false; title = ""; subtitle = ""; url = ""; description = ""; posterUrl = ""
                                premiumOnly = false; featured = false
                                selectedUri = null; message = "Saved to live catalogue."
                            }
                            .addOnFailureListener { busy = false; message = it.localizedMessage }
                    }
                }
                val uri = selectedUri
                if (uri != null) {
                    val path = "media/${type}/${UUID.randomUUID()}"
                    uploadedPath = path
                    storage.reference.child(path).putFile(uri)
                        .continueWithTask { task ->
                            if (!task.isSuccessful) throw (task.exception ?: Exception("Upload failed"))
                            storage.reference.child(path).downloadUrl
                        }.addOnSuccessListener { save(it.toString()) }
                        .addOnFailureListener { busy = false; message = it.localizedMessage }
                } else save(url.trim())
            }
        ) { Text(if (busy) "Saving…" else if (editingId != null) "Update media" else "Publish") }
        if (editingId != null) {
            TextButton(onClick = {
                editingId = null; title = ""; subtitle = ""; url = ""; description = ""; posterUrl = ""
                premiumOnly = false; featured = false; selectedUri = null
            }) { Text("Cancel edit") }
        }
        if (message != null) Text(message!!, color = AdminTextSecondary)
        Text("Catalogue", color = AdminTextPrimary, style = MaterialTheme.typography.titleMedium)
        items.forEach { doc ->
            MediaRow(
                doc,
                onDelete = { deleteMediaDocument(doc) },
                onEdit = {
                    editingId = doc.id
                    title = doc.getString("title") ?: ""
                    subtitle = doc.getString("subtitle") ?: ""
                    url = doc.getString("streamUrl") ?: doc.getString("url") ?: ""
                    description = doc.getString("description") ?: ""
                    posterUrl = doc.getString("posterUrl") ?: ""
                    premiumOnly = doc.getBoolean("isPremiumOnly") == true
                    featured = doc.getBoolean("isFeatured") == true
                    selectedUri = null
                    message = "Editing selected item."
                }
            )
        }
    }
}

private fun extractYouTubeId(value: String): String {
    return try {
        val uri = Uri.parse(value.trim())
        val host = uri.host.orEmpty().lowercase()
        when {
            host == "youtu.be" -> uri.pathSegments.firstOrNull().orEmpty()
            else -> uri.getQueryParameter("v")
                ?: uri.pathSegments.takeIf { it.firstOrNull() in setOf("shorts", "embed", "live") }
                    ?.getOrNull(1).orEmpty()
        }
    } catch (_: Exception) {
        ""
    }
}

private fun approvePayment(request: DocumentSnapshot, onFailure: (String) -> Unit) {
    val uid = request.getString("uid") ?: return onFailure("Payment request is missing the user UID.")
    val amount = request.getLong("amountNpr")
        ?: request.getLong("amount")
        ?: request.getDouble("amountNpr")?.toLong()
        ?: request.getDouble("amount")?.toLong()
        ?: 0L
    if (amount <= 0L) return onFailure("Payment amount must be greater than zero.")
    val plan = (request.getString("plan") ?: if (amount >= 999L) "YEARLY" else "MONTHLY").uppercase()
    if (plan != "MONTHLY" && plan != "YEARLY") return onFailure("Unsupported subscription plan: $plan")
    val durationDays = if (plan == "YEARLY") 365L else 30L
    val now = System.currentTimeMillis()
    val expiresAt = now + durationDays * 24L * 60L * 60L * 1000L
    val subscription = mapOf(
        "uid" to uid,
        "plan" to plan,
        "status" to "active",
        "amountNpr" to amount,
        "gateway" to (request.getString("gateway") ?: request.getString("provider") ?: "MANUAL"),
        "paymentRequestId" to request.id,
        "startedAt" to now,
        "expiresAt" to expiresAt,
        "updatedAt" to now
    )
    db.runBatch { batch ->
        batch.update(
            request.reference,
            mapOf("status" to "approved", "reviewedAt" to now,
                "reviewedBy" to (auth.currentUser?.uid ?: "admin"))
        )
        batch.set(
            db.collection("subscriptions").document(uid),
            subscription
        )
        batch.set(
            db.collection("users").document(uid),
            mapOf(
                "uid" to uid,
                "isPremium" to true,
                "premiumPlan" to plan,
                "premiumExpiryMs" to expiresAt,
                "updatedAt" to now
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
    }.addOnFailureListener { onFailure(it.localizedMessage ?: "Could not approve payment.") }
}

private fun deleteMediaDocument(doc: DocumentSnapshot) {
    val storagePath = doc.getString("storagePath")
    val deleteDocument = { doc.reference.delete() }
    if (storagePath.isNullOrBlank()) {
        deleteDocument()
    } else {
        storage.reference.child(storagePath).delete()
            .addOnSuccessListener { deleteDocument() }
            .addOnFailureListener { error ->
                // Keep the catalogue entry if its uploaded file could not be removed.
                android.util.Log.e("PlenumAdmin", "Media file deletion failed", error)
            }
    }
}

@Composable
private fun MediaRow(doc: DocumentSnapshot, onDelete: () -> Unit, onEdit: () -> Unit = {}) {
    Card(colors = CardDefaults.cardColors(containerColor = AdminSurface)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(doc.getString("title") ?: "(untitled)", color = AdminTextPrimary, fontWeight = FontWeight.SemiBold)
                Text(doc.getString("type") ?: "", color = AdminTextMuted, style = MaterialTheme.typography.labelSmall)
            }
            TextButton(onClick = onEdit) { Text("Edit") }
            TextButton(onClick = onDelete) { Text("Delete", color = AdminAccentRed) }
        }
    }
}

@Composable
private fun NoticeComposer() {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Publish announcement", color = AdminTextPrimary, style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Notice title") })
        OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), label = { Text("Message") }, minLines = 3)
        Button(enabled = title.isNotBlank() && body.isNotBlank(), onClick = {
            db.collection("announcements").add(mapOf("title" to title.trim(), "body" to body.trim(), "active" to true, "createdAt" to System.currentTimeMillis()))
                .addOnSuccessListener { title = ""; body = ""; message = "Announcement published." }
                .addOnFailureListener { message = it.localizedMessage }
        }) { Text("Publish notice") }
        if (message != null) Text(message!!, color = AdminTextSecondary)
        Text("Push notification पठाउन trusted Cloud Function आवश्यक हुन्छ; client बाट FCM server key राखिएको छैन।", color = AdminTextMuted, style = MaterialTheme.typography.bodySmall)
    }
}
