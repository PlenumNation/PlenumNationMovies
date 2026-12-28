package com.plenumnation.wala.admin.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.gms.tasks.Task
import com.plenumnation.wala.admin.BuildConfig
import com.plenumnation.wala.admin.model.AdminSession
import com.plenumnation.wala.admin.model.AppNotification
import com.plenumnation.wala.admin.model.MediaItem
import com.plenumnation.wala.admin.model.PaymentRequest
import com.plenumnation.wala.admin.model.PlatformConfig
import com.plenumnation.wala.admin.model.UserAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class AdminBackendSnapshot(
    val media: List<MediaItem>?,
    val users: List<UserAccount>?,
    val paymentRequests: List<PaymentRequest>?,
    val notifications: List<AppNotification>?,
    val config: PlatformConfig?,
    val connected: Boolean,
    val note: String
)

object AdminFirebaseBridge {

    fun isFirebaseSdkReady(context: Context): Boolean {
        return try {
            FirebaseApp.getApps(context).isNotEmpty() || run {
                val resId = context.resources.getIdentifier("google_app_id", "string", context.packageName)
                if (resId != 0 && context.getString(resId).isNotBlank()) {
                    FirebaseApp.initializeApp(context) != null
                } else {
                    false
                }
            }
        } catch (_: Exception) {
            false
        }
    }

    fun resolveRtdbUrl(customUrl: String): String {
        val trimmed = customUrl.trim().trimEnd('/')
        return if (trimmed.startsWith("https://")) trimmed else BuildConfig.FIREBASE_RTDB_URL.trimEnd('/')
    }

    suspend fun signInAdminFirebase(
        context: Context,
        email: String,
        password: String
    ): Result<AdminSession>? {
        if (!isFirebaseSdkReady(context)) return null
        return suspendCancellableCoroutine { cont ->
            try {
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener { res ->
                        val fbUser = res.user
                        if (fbUser == null) {
                            cont.resume(Result.failure(IllegalStateException("Authentication returned empty user.")))
                            return@addOnSuccessListener
                        }
                        fbUser.getIdToken(true)
                            .addOnSuccessListener { tokenRes ->
                                val isAdminClaim = tokenRes.claims["admin"] == true
                                if (!isAdminClaim) {
                                    FirebaseAuth.getInstance().signOut()
                                    cont.resume(
                                        Result.failure(
                                            SecurityException("Access denied: Account lacks Firebase custom claim admin=true.")
                                        )
                                    )
                                } else {
                                    cont.resume(
                                        Result.success(
                                            AdminSession(
                                                uid = fbUser.uid,
                                                email = fbUser.email ?: email,
                                                displayName = fbUser.displayName ?: "Plenum Admin",
                                                firebaseClaimVerified = true
                                            )
                                        )
                                    )
                                }
                            }
                            .addOnFailureListener { err ->
                                cont.resume(Result.failure(err))
                            }
                    }
                    .addOnFailureListener { err ->
                        cont.resume(Result.failure(err))
                    }
            } catch (e: Exception) {
                cont.resume(Result.failure(e))
            }
        }
    }

    suspend fun syncSnapshot(context: Context, customRtdbUrl: String): AdminBackendSnapshot =
        withContext(Dispatchers.IO) {
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                val mediaDocs = fetchCollection("media")
                val userDocs = fetchCollection("users")
                val paymentDocs = fetchCollection("paymentRequests")
                val notificationDocs = fetchCollection("notifications")
                val configDoc = fetchDocument("appConfig", "main")

                val media = mediaDocs?.map { doc ->
                    MediaItem.fromJson(JSONObject(doc.data ?: emptyMap<String, Any>()), doc.id)
                }
                val users = userDocs?.map { doc ->
                    UserAccount.fromJson(JSONObject(doc.data ?: emptyMap<String, Any>()), doc.id)
                }
                val payments = paymentDocs?.map { doc ->
                    PaymentRequest.fromJson(JSONObject(doc.data ?: emptyMap<String, Any>()), doc.id)
                }
                val notifications = notificationDocs?.map { doc ->
                    AppNotification.fromJson(JSONObject(doc.data ?: emptyMap<String, Any>()), doc.id)
                }
                val config = configDoc?.takeIf { it.exists() }?.data?.let {
                    try { PlatformConfig.fromJson(JSONObject(it)) } catch (_: Exception) { null }
                }
                val connected = mediaDocs != null || userDocs != null || paymentDocs != null ||
                    notificationDocs != null || configDoc != null
                return@withContext AdminBackendSnapshot(
                    media = media,
                    users = users,
                    paymentRequests = payments,
                    notifications = notifications,
                    config = config,
                    connected = connected,
                    note = if (connected) "Synced with Firebase (${BuildConfig.FIREBASE_PROJECT_ID})"
                        else "Firebase is connected but data could not be read."
                )
            }

            val rtdb = resolveRtdbUrl(customRtdbUrl)
            var connected = false
            val mediaRaw = httpGet("$rtdb/media.json")
            val media = if (mediaRaw != null && mediaRaw != "null") {
                connected = true
                parseObjectMap(mediaRaw) { json, key -> MediaItem.fromJson(json, key) }
            } else null
            val usersRaw = httpGet("$rtdb/users.json")
            val users = if (usersRaw != null && usersRaw != "null") {
                connected = true
                parseObjectMap(usersRaw) { json, key -> UserAccount.fromJson(json, key) }
            } else null
            val payRaw = httpGet("$rtdb/paymentRequests.json")
            val payments = if (payRaw != null && payRaw != "null") {
                connected = true
                parseObjectMap(payRaw) { json, key -> PaymentRequest.fromJson(json, key) }
            } else null
            val notifRaw = httpGet("$rtdb/notifications.json")
            val notifs = if (notifRaw != null && notifRaw != "null") {
                connected = true
                parseObjectMap(notifRaw) { json, key -> AppNotification.fromJson(json, key) }
            } else null
            val cfgRaw = httpGet("$rtdb/appConfig/main.json")
            val cfg = if (cfgRaw != null && cfgRaw != "null") {
                connected = true
                try { PlatformConfig.fromJson(JSONObject(cfgRaw)) } catch (_: Exception) { null }
            } else null
            AdminBackendSnapshot(
                media = media, users = users, paymentRequests = payments,
                notifications = notifs, config = cfg, connected = connected,
                note = if (connected) "Synced with Firebase RTDB" else "Offline admin workspace active"
            )
        }

    private suspend fun fetchCollection(name: String): List<DocumentSnapshot>? =
        suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance().collection(name).get()
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it.documents) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }

    private suspend fun fetchDocument(collection: String, id: String): DocumentSnapshot? =
        suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance().collection(collection).document(id).get()
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }

    suspend fun upsertMedia(context: Context, item: MediaItem, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    FirebaseFirestore.getInstance().collection("media")
                        .document(item.id).set(jsonToMap(item.toJson())).awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            firestoreOk || httpPut("$rtdb/media/${item.id}.json", item.toJson().toString())
        }

    suspend fun deleteMedia(context: Context, mediaId: String, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    FirebaseFirestore.getInstance().collection("media").document(mediaId).delete().awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            firestoreOk || httpDelete("$rtdb/media/$mediaId.json")
        }

    suspend fun upsertUser(context: Context, user: UserAccount, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("users").document(user.uid).set(jsonToMap(user.toJson())).awaitResult()
                    db.collection("subscriptions").document(user.uid).set(
                        mapOf(
                            "uid" to user.uid,
                            "plan" to user.premiumPlan.name,
                            "status" to if (user.isPremium) "active" else "inactive",
                            "expiresAt" to user.premiumExpiryMs,
                            "updatedAt" to System.currentTimeMillis()
                        )
                    ).awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            val userOk = httpPut("$rtdb/users/${user.uid}.json", user.toJson().toString())
            val subPayload = JSONObject().apply {
                put("uid", user.uid)
                put("plan", user.premiumPlan.name)
                put("status", if (user.isPremium) "active" else "inactive")
                put("expiresAt", user.premiumExpiryMs)
                put("updatedAt", System.currentTimeMillis())
            }
            val subscriptionOk = httpPut("$rtdb/subscriptions/${user.uid}.json", subPayload.toString())
            firestoreOk || (userOk && subscriptionOk)
        }

    suspend fun upsertPaymentRequest(context: Context, request: PaymentRequest, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    FirebaseFirestore.getInstance().collection("paymentRequests")
                        .document(request.id).set(jsonToMap(request.toJson())).awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            firestoreOk || httpPut("$rtdb/paymentRequests/${request.id}.json", request.toJson().toString())
        }

    suspend fun pushNotification(context: Context, notification: AppNotification, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    FirebaseFirestore.getInstance().collection("notifications")
                        .document(notification.id).set(jsonToMap(notification.toJson())).awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            firestoreOk || httpPut("$rtdb/notifications/${notification.id}.json", notification.toJson().toString())
        }

    suspend fun deleteNotification(context: Context, id: String, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    FirebaseFirestore.getInstance().collection("notifications").document(id).delete().awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            firestoreOk || httpDelete("$rtdb/notifications/$id.json")
        }

    suspend fun savePlatformConfig(context: Context, config: PlatformConfig, customRtdbUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            var firestoreOk = false
            if (isFirebaseSdkReady(context) && FirebaseAuth.getInstance().currentUser != null) {
                try {
                    FirebaseFirestore.getInstance().collection("appConfig")
                        .document("main").set(jsonToMap(config.toJson())).awaitResult()
                    firestoreOk = true
                } catch (_: Exception) { }
            }
            val rtdb = resolveRtdbUrl(customRtdbUrl)
            firestoreOk || httpPut("$rtdb/appConfig/main.json", config.toJson().toString())
        }

    fun signOutFirebaseIfReady(context: Context) {
        if (!isFirebaseSdkReady(context)) return
        try {
            FirebaseAuth.getInstance().signOut()
        } catch (_: Exception) {
        }
    }

    private suspend fun <T> Task<T>.awaitResult(): T =
        suspendCancellableCoroutine { cont ->
            addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }
            addOnFailureListener { error ->
                if (cont.isActive) cont.resumeWithException(error)
            }
            addOnCanceledListener {
                if (cont.isActive) cont.cancel()
            }
        }

    private fun jsonToMap(json: JSONObject): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = json.opt(k)
            if (v != null && v != JSONObject.NULL) {
                map[k] = v
            }
        }
        return map
    }

    private fun <T> parseObjectMap(raw: String, mapper: (JSONObject, String) -> T): List<T> {
        val result = mutableListOf<T>()
        try {
            val trimmed = raw.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    result += mapper(obj, "item_$i")
                }
            } else if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val obj = root.optJSONObject(k) ?: continue
                    result += mapper(obj, k)
                }
            }
        } catch (_: Exception) {
        }
        return result
    }

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun httpPut(urlStr: String, body: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                doOutput = true
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Content-Type", "application/json")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun httpDelete(urlStr: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                connectTimeout = 5000
                readTimeout = 5000
            }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }
}
