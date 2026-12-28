package com.plenumnation.wala.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.plenumnation.wala.BuildConfig
import com.plenumnation.wala.model.AppNotification
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.PaymentRequest
import com.plenumnation.wala.model.PlatformConfig
import com.plenumnation.wala.model.UserAccount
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

data class BackendSyncResult(
    val media: List<MediaItem>?,
    val notifications: List<AppNotification>?,
    val platformConfig: PlatformConfig?,
    val userRecord: UserAccount?,
    val paymentRequests: List<PaymentRequest>?,
    val usedLiveBackend: Boolean,
    val statusNote: String
)

object FirebaseBridge {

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

    suspend fun signInFirebaseIfAvailable(
        context: Context,
        email: String,
        password: String
    ): Result<UserAccount>? {
        if (!isFirebaseSdkReady(context)) return null
        return suspendCancellableCoroutine { cont ->
            try {
                val auth = FirebaseAuth.getInstance()
                auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener { res ->
                        val user = res.user
                        if (user != null) {
                            cont.resume(
                                Result.success(
                                    UserAccount(
                                        uid = user.uid,
                                        displayName = user.displayName ?: email.substringBefore('@'),
                                        email = user.email ?: email,
                                        createdAt = System.currentTimeMillis(),
                                        updatedAt = System.currentTimeMillis()
                                    )
                                )
                            )
                        } else {
                            cont.resume(Result.failure(IllegalStateException("Empty Firebase user")))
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

    suspend fun registerFirebaseIfAvailable(
        context: Context,
        name: String,
        email: String,
        password: String
    ): Result<UserAccount>? {
        if (!isFirebaseSdkReady(context)) return null
        return suspendCancellableCoroutine { cont ->
            try {
                val auth = FirebaseAuth.getInstance()
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener { res ->
                        val fbUser = res.user
                        if (fbUser != null) {
                            val now = System.currentTimeMillis()
                            val account = UserAccount(
                                uid = fbUser.uid,
                                displayName = name,
                                email = fbUser.email ?: email,
                                role = "user",
                                createdAt = now,
                                updatedAt = now
                            )
                            try {
                                FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(fbUser.uid)
                                    .set(
                                        mapOf(
                                            "uid" to fbUser.uid,
                                            "displayName" to name,
                                            "email" to email,
                                            "isBlocked" to false,
                                            "isPremium" to false,
                                            "premiumPlan" to "FREE",
                                            "role" to "user",
                                            "createdAt" to now,
                                            "updatedAt" to now
                                        )
                                    )
                            } catch (_: Exception) {
                            }
                            cont.resume(Result.success(account))
                        } else {
                            cont.resume(Result.failure(IllegalStateException("Registration failed")))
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

    suspend fun syncAllFromBackend(
        context: Context,
        uid: String?,
        customRtdbUrl: String
    ): BackendSyncResult = withContext(Dispatchers.IO) {
        val rtdbBase = resolveRtdbUrl(customRtdbUrl)
        var anySuccess = false
        val notes = mutableListOf<String>()

        var mediaList: List<MediaItem>? = null
        var notifList: List<AppNotification>? = null
        var configObj: PlatformConfig? = null
        var userObj: UserAccount? = null
        var paymentList: List<PaymentRequest>? = null

        if (isFirebaseSdkReady(context)) {
            val firestoreMedia = fetchFirestoreMedia(context)
            if (firestoreMedia != null) {
                mediaList = firestoreMedia
                anySuccess = true
                notes += "Firestore media synced (${firestoreMedia.size})"
            }
            if (!uid.isNullOrBlank()) {
                val fsUser = fetchFirestoreUser(uid)
                if (fsUser != null) {
                    userObj = fsUser
                    anySuccess = true
                }
            }
        }

        if (mediaList == null) {
            val rtdbMediaRaw = httpGet("$rtdbBase/media.json")
            if (rtdbMediaRaw != null && rtdbMediaRaw != "null") {
                val parsed = parseMediaMapOrArray(rtdbMediaRaw)
                if (parsed.isNotEmpty()) {
                    mediaList = parsed
                    anySuccess = true
                    notes += "RTDB media synced (${parsed.size})"
                }
            }
        }

        val rtdbNotifRaw = httpGet("$rtdbBase/notifications.json")
        if (rtdbNotifRaw != null && rtdbNotifRaw != "null") {
            notifList = parseNotificationMapOrArray(rtdbNotifRaw)
            anySuccess = true
        }
        if (isFirebaseSdkReady(context)) {
            val announcements = fetchFirestoreAnnouncements()
            val adminNotifications = fetchFirestoreNotifications()
            if (announcements != null || adminNotifications != null) {
                notifList = (notifList.orEmpty() + announcements.orEmpty() + adminNotifications.orEmpty())
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt }
                anySuccess = true
                notes += "Firestore notifications synced (${announcements.orEmpty().size + adminNotifications.orEmpty().size})"
            }
        }

        val rtdbConfigRaw = httpGet("$rtdbBase/appConfig/main.json")
        if (rtdbConfigRaw != null && rtdbConfigRaw != "null") {
            try {
                configObj = PlatformConfig.fromJson(JSONObject(rtdbConfigRaw))
                anySuccess = true
            } catch (_: Exception) {
            }
        }

        if (!uid.isNullOrBlank()) {
            if (userObj == null) {
                val rtdbUserRaw = httpGet("$rtdbBase/users/$uid.json")
                if (rtdbUserRaw != null && rtdbUserRaw != "null") {
                    try {
                        userObj = UserAccount.fromJson(JSONObject(rtdbUserRaw), uid)
                        anySuccess = true
                    } catch (_: Exception) {
                    }
                }
            }
            paymentList = fetchFirestorePayments(uid)
            if (paymentList != null) anySuccess = true
            val rtdbPayRaw = httpGet("$rtdbBase/paymentRequests.json")
            if (rtdbPayRaw != null && rtdbPayRaw != "null") {
                val rtdbPayments = parsePaymentRequests(rtdbPayRaw).filter { it.uid == uid }
                paymentList = (paymentList.orEmpty() + rtdbPayments).distinctBy { it.id }
                anySuccess = true
            }
        }

        BackendSyncResult(
            media = mediaList,
            notifications = notifList,
            platformConfig = configObj,
            userRecord = userObj,
            paymentRequests = paymentList,
            usedLiveBackend = anySuccess,
            statusNote = if (notes.isNotEmpty()) notes.joinToString(" • ") else "Offline catalog active"
        )
    }

    suspend fun pushPaymentRequest(
        context: Context,
        request: PaymentRequest,
        customRtdbUrl: String
    ): Boolean = withContext(Dispatchers.IO) {
        var pushed = false
        if (isFirebaseSdkReady(context)) {
            try {
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser != null) {
                    FirebaseFirestore.getInstance()
                        .collection("paymentRequests")
                        .document(request.id)
                        .set(
                            mapOf(
                                "id" to request.id,
                                "uid" to request.uid,
                                "userEmail" to request.userEmail,
                                "userName" to request.userName,
                                "plan" to request.plan.name,
                                "amountNpr" to request.amountNpr,
                                "gateway" to request.gateway.name,
                                "transactionRef" to request.transactionRef,
                                "proofNote" to request.proofNote,
                                "status" to "pending",
                                "createdAt" to request.createdAt,
                                "updatedAt" to request.updatedAt
                            )
                        )
                    pushed = true
                }
            } catch (_: Exception) {
            }
        }
        val rtdbBase = resolveRtdbUrl(customRtdbUrl)
        val rtdbOk = httpPut("$rtdbBase/paymentRequests/${request.id}.json", request.toJson().toString())
        pushed || rtdbOk
    }

    suspend fun pushUserProfile(
        context: Context,
        account: UserAccount,
        customRtdbUrl: String
    ): Boolean = withContext(Dispatchers.IO) {
        var ok = false
        if (isFirebaseSdkReady(context)) {
            try {
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser != null) {
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(account.uid)
                        .set(
                            mapOf(
                                "displayName" to account.displayName,
                                "photoUrl" to account.photoUrl,
                                "updatedAt" to account.updatedAt
                            ),
                            com.google.firebase.firestore.SetOptions.merge()
                        )
                    ok = true
                }
            } catch (_: Exception) {
            }
        }
        val rtdbBase = resolveRtdbUrl(customRtdbUrl)
        val rtdbOk = httpPut("$rtdbBase/users/${account.uid}.json", account.toJson().toString())
        ok || rtdbOk
    }

    fun subscribeFcmIfReady(context: Context, user: UserAccount? = null) {
        if (!isFirebaseSdkReady(context)) return
        try {
            val messaging = FirebaseMessaging.getInstance()
            messaging.subscribeToTopic("plenum_all")
            if (user?.isPremium == true) {
                messaging.subscribeToTopic("plenum_premium")
                messaging.unsubscribeFromTopic("plenum_free")
            } else if (user != null) {
                messaging.subscribeToTopic("plenum_free")
                messaging.unsubscribeFromTopic("plenum_premium")
            }
        } catch (_: Exception) {
        }
    }

    fun signOutFirebaseIfReady(context: Context) {
        if (!isFirebaseSdkReady(context)) return
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic("plenum_premium")
            FirebaseMessaging.getInstance().unsubscribeFromTopic("plenum_free")
            FirebaseAuth.getInstance().signOut()
        } catch (_: Exception) {
        }
    }

    private suspend fun fetchFirestoreMedia(context: Context): List<MediaItem>? {
        if (!isFirebaseSdkReady(context)) return null
        return suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance()
                    .collection("media")
                    .whereEqualTo("status", "published")
                    .get()
                    .addOnSuccessListener { snap ->
                        val items = snap.documents.map { doc ->
                            val json = JSONObject(doc.data ?: emptyMap<String, Any>())
                            MediaItem.fromJson(json, doc.id)
                        }
                        cont.resume(items)
                    }
                    .addOnFailureListener {
                        cont.resume(null)
                    }
            } catch (_: Exception) {
                cont.resume(null)
            }
        }
    }

    private suspend fun fetchFirestoreAnnouncements(): List<AppNotification>? {
        return suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance()
                    .collection("announcements")
                    .whereEqualTo("active", true)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        val items = snapshot.documents.map { doc ->
                            AppNotification(
                                id = doc.id,
                                title = doc.getString("title") ?: "Plenum Nation",
                                message = doc.getString("body") ?: doc.getString("message") ?: "",
                                createdAt = doc.getLong("createdAt") ?: 0L
                            )
                        }.filter { it.message.isNotBlank() }
                        cont.resume(items)
                    }
                    .addOnFailureListener { cont.resume(null) }
            } catch (_: Exception) {
                cont.resume(null)
            }
        }
    }

    private suspend fun fetchFirestorePayments(uid: String): List<PaymentRequest>? {
        return suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance()
                    .collection("paymentRequests")
                    .whereEqualTo("uid", uid)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        val items = snapshot.documents.map { doc ->
                            PaymentRequest.fromJson(
                                JSONObject(doc.data ?: emptyMap<String, Any>()),
                                doc.id
                            )
                        }
                        cont.resume(items)
                    }
                    .addOnFailureListener { cont.resume(null) }
            } catch (_: Exception) {
                cont.resume(null)
            }
        }
    }

    private suspend fun fetchFirestoreNotifications(): List<AppNotification>? {
        return suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance()
                    .collection("notifications")
                    .get()
                    .addOnSuccessListener { snapshot ->
                        val items = snapshot.documents.map { doc ->
                            AppNotification.fromJson(
                                JSONObject(doc.data ?: emptyMap<String, Any>()),
                                doc.id
                            )
                        }
                        cont.resume(items)
                    }
                    .addOnFailureListener { cont.resume(null) }
            } catch (_: Exception) {
                cont.resume(null)
            }
        }
    }

    private suspend fun fetchFirestoreUser(uid: String): UserAccount? {
        return suspendCancellableCoroutine { cont ->
            try {
                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists() && doc.data != null) {
                            cont.resume(UserAccount.fromJson(JSONObject(doc.data!!), doc.id))
                        } else {
                            cont.resume(null)
                        }
                    }
                    .addOnFailureListener {
                        cont.resume(null)
                    }
            } catch (_: Exception) {
                cont.resume(null)
            }
        }
    }

    private fun parseMediaMapOrArray(raw: String): List<MediaItem> {
        val list = mutableListOf<MediaItem>()
        try {
            val trimmed = raw.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    list += MediaItem.fromJson(obj, "item_$i")
                }
            } else if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    list += MediaItem.fromJson(obj, key)
                }
            }
        } catch (_: Exception) {
        }
        return list
    }

    private fun parseNotificationMapOrArray(raw: String): List<AppNotification> {
        val list = mutableListOf<AppNotification>()
        try {
            val trimmed = raw.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    list += AppNotification.fromJson(obj, "notif_$i")
                }
            } else if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    list += AppNotification.fromJson(obj, key)
                }
            }
        } catch (_: Exception) {
        }
        return list.sortedByDescending { it.createdAt }
    }

    private fun parsePaymentRequests(raw: String): List<PaymentRequest> {
        val list = mutableListOf<PaymentRequest>()
        try {
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    list += PaymentRequest.fromJson(obj, key)
                }
            }
        } catch (_: Exception) {
        }
        return list.sortedByDescending { it.createdAt }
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
}
