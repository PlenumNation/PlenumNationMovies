package com.plenumnation.wala.data

import android.content.Context
import android.content.SharedPreferences
import com.plenumnation.wala.model.AppNotification
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.MediaStatus
import com.plenumnation.wala.model.PaymentRequest
import com.plenumnation.wala.model.PlatformConfig
import com.plenumnation.wala.model.SubscriptionPlan
import com.plenumnation.wala.model.UserAccount
import com.plenumnation.wala.model.UserPreferences
import com.plenumnation.wala.model.WatchHistoryEntry
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

class PlenumUserRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadCatalog(): List<MediaItem> {
        val raw = prefs.getString(KEY_MEDIA_CATALOG, null)
        if (raw.isNullOrBlank()) {
            val seed = PlenumSeedCatalog.initialMedia
            saveCatalog(seed)
            return seed
        }
        return parseJsonArray(raw) { MediaItem.fromJson(it) }
            .ifEmpty { PlenumSeedCatalog.initialMedia }
            .filter { it.status == MediaStatus.PUBLISHED }
    }

    fun saveCatalog(items: List<MediaItem>) {
        val arr = JSONArray().apply { items.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_MEDIA_CATALOG, arr.toString()).apply()
    }

    fun mergeRemoteCatalog(remoteItems: List<MediaItem>): List<MediaItem> {
        val publishedRemote = remoteItems.filter { it.status == MediaStatus.PUBLISHED }
        saveCatalog(publishedRemote)
        return publishedRemote
    }

    fun loadPreferences(): UserPreferences {
        val raw = prefs.getString(KEY_PREFERENCES, null) ?: return UserPreferences()
        return try {
            UserPreferences.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            UserPreferences()
        }
    }

    fun savePreferences(preferences: UserPreferences) {
        prefs.edit().putString(KEY_PREFERENCES, preferences.toJson().toString()).apply()
    }

    fun loadPlatformConfig(): PlatformConfig {
        val raw = prefs.getString(KEY_PLATFORM_CONFIG, null) ?: return PlatformConfig()
        return try {
            PlatformConfig.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            PlatformConfig()
        }
    }

    fun savePlatformConfig(config: PlatformConfig) {
        prefs.edit().putString(KEY_PLATFORM_CONFIG, config.toJson().toString()).apply()
    }

    fun loadCurrentUser(): UserAccount? {
        val raw = prefs.getString(KEY_CURRENT_USER, null) ?: return null
        return try {
            UserAccount.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            null
        }
    }

    fun saveCurrentUser(account: UserAccount?) {
        if (account == null) {
            prefs.edit().remove(KEY_CURRENT_USER).apply()
        } else {
            prefs.edit().putString(KEY_CURRENT_USER, account.toJson().toString()).apply()
            upsertLocalUserRecord(account)
        }
    }

    fun authenticateLocal(email: String, password: String): Result<UserAccount> {
        val cleanEmail = email.trim().lowercase()
        val accountsObj = readLocalCredentialsMap()
        val entry = accountsObj.optJSONObject(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail. Create one in Register."))

        val storedHash = entry.optString("passwordHash", "")
        val inputHash = sha256("$cleanEmail::$password")
        if (storedHash != inputHash) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }

        val account = UserAccount.fromJson(entry.optJSONObject("user") ?: JSONObject(), entry.optString("uid", ""))
        if (account.isBlocked) {
            val reason = account.blockReason.ifBlank { "Suspended by Plenum Nation Administrator." }
            return Result.failure(SecurityException("Account blocked: $reason"))
        }
        saveCurrentUser(account)
        return Result.success(account)
    }

    fun registerLocal(name: String, email: String, password: String, uidOverride: String? = null): Result<UserAccount> {
        val cleanEmail = email.trim().lowercase()
        val accountsObj = readLocalCredentialsMap()
        if (accountsObj.has(cleanEmail)) {
            return Result.failure(IllegalStateException("An account already exists with $cleanEmail"))
        }
        val now = System.currentTimeMillis()
        val uid = uidOverride ?: "usr_${now}_${cleanEmail.hashCode().toUInt()}"
        val account = UserAccount(
            uid = uid,
            displayName = name.trim(),
            email = cleanEmail,
            isBlocked = false,
            isPremium = false,
            premiumPlan = SubscriptionPlan.FREE,
            role = "user",
            createdAt = now,
            updatedAt = now
        )
        val record = JSONObject().apply {
            put("uid", uid)
            put("passwordHash", sha256("$cleanEmail::$password"))
            put("user", account.toJson())
        }
        accountsObj.put(cleanEmail, record)
        prefs.edit().putString(KEY_LOCAL_ACCOUNTS, accountsObj.toString()).apply()
        saveCurrentUser(account)
        return Result.success(account)
    }

    fun updateLocalPassword(email: String, newPassword: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val accountsObj = readLocalCredentialsMap()
        val entry = accountsObj.optJSONObject(cleanEmail) ?: return false
        entry.put("passwordHash", sha256("$cleanEmail::$newPassword"))
        accountsObj.put(cleanEmail, entry)
        prefs.edit().putString(KEY_LOCAL_ACCOUNTS, accountsObj.toString()).apply()
        return true
    }

    private fun upsertLocalUserRecord(account: UserAccount) {
        val cleanEmail = account.email.trim().lowercase()
        if (cleanEmail.isBlank()) return
        val accountsObj = readLocalCredentialsMap()
        val entry = accountsObj.optJSONObject(cleanEmail) ?: JSONObject().apply {
            put("uid", account.uid)
            put("passwordHash", "")
        }
        entry.put("user", account.toJson())
        accountsObj.put(cleanEmail, entry)
        prefs.edit().putString(KEY_LOCAL_ACCOUNTS, accountsObj.toString()).apply()
    }

    private fun readLocalCredentialsMap(): JSONObject {
        val raw = prefs.getString(KEY_LOCAL_ACCOUNTS, null) ?: return JSONObject()
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    fun loadFavoriteIds(): Set<String> = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun saveFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    fun loadWatchlistIds(): Set<String> = prefs.getStringSet(KEY_WATCHLIST, emptySet())?.toSet() ?: emptySet()

    fun saveWatchlistIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_WATCHLIST, ids).apply()
    }

    fun loadWatchHistory(): List<WatchHistoryEntry> {
        val raw = prefs.getString(KEY_WATCH_HISTORY, null)
        if (raw.isNullOrBlank()) {
            val seed = PlenumSeedCatalog.initialHistory
            saveWatchHistory(seed)
            return seed
        }
        return parseJsonArray(raw) { WatchHistoryEntry.fromJson(it) }
            .sortedByDescending { it.watchedAt }
    }

    fun saveWatchHistory(entries: List<WatchHistoryEntry>) {
        val arr = JSONArray().apply { entries.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_WATCH_HISTORY, arr.toString()).apply()
    }

    fun loadSearchHistory(): List<String> {
        val raw = prefs.getString(KEY_SEARCH_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it, "").takeIf { s -> s.isNotBlank() } }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSearchHistory(queries: List<String>) {
        val arr = JSONArray().apply { queries.take(12).forEach { put(it) } }
        prefs.edit().putString(KEY_SEARCH_HISTORY, arr.toString()).apply()
    }

    fun loadNotifications(): List<AppNotification> {
        val raw = prefs.getString(KEY_NOTIFICATIONS, null)
        val readIds = prefs.getStringSet(KEY_READ_NOTIFS, emptySet()) ?: emptySet()
        val list = if (raw.isNullOrBlank()) {
            val seed = PlenumSeedCatalog.initialNotifications
            saveNotifications(seed)
            seed
        } else {
            parseJsonArray(raw) { AppNotification.fromJson(it) }
        }
        return list.map { n ->
            if (readIds.contains(n.id)) n.copy(isRead = true) else n
        }.sortedByDescending { it.createdAt }
    }

    fun saveNotifications(notifications: List<AppNotification>) {
        val arr = JSONArray().apply { notifications.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_NOTIFICATIONS, arr.toString()).apply()
    }

    fun markNotificationsRead(ids: Set<String>) {
        val current = (prefs.getStringSet(KEY_READ_NOTIFS, emptySet()) ?: emptySet()).toMutableSet()
        current.addAll(ids)
        prefs.edit().putStringSet(KEY_READ_NOTIFS, current).apply()
    }

    fun loadPaymentRequests(): List<PaymentRequest> {
        val raw = prefs.getString(KEY_PAYMENT_REQUESTS, null) ?: return emptyList()
        return parseJsonArray(raw) { PaymentRequest.fromJson(it) }
            .sortedByDescending { it.createdAt }
    }

    fun savePaymentRequests(requests: List<PaymentRequest>) {
        val arr = JSONArray().apply { requests.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_PAYMENT_REQUESTS, arr.toString()).apply()
    }

    private fun <T> parseJsonArray(raw: String, mapper: (JSONObject) -> T): List<T> {
        val result = mutableListOf<T>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                result += mapper(obj)
            }
        } catch (_: Exception) {
        }
        return result
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val PREFS_NAME = "plenum_user_store"
        private const val KEY_MEDIA_CATALOG = "key_media_catalog"
        private const val KEY_PREFERENCES = "key_preferences"
        private const val KEY_PLATFORM_CONFIG = "key_platform_config"
        private const val KEY_CURRENT_USER = "key_current_user"
        private const val KEY_LOCAL_ACCOUNTS = "key_local_accounts"
        private const val KEY_FAVORITES = "key_favorites"
        private const val KEY_WATCHLIST = "key_watchlist"
        private const val KEY_WATCH_HISTORY = "key_watch_history"
        private const val KEY_SEARCH_HISTORY = "key_search_history"
        private const val KEY_NOTIFICATIONS = "key_notifications"
        private const val KEY_READ_NOTIFS = "key_read_notifs"
        private const val KEY_PAYMENT_REQUESTS = "key_payment_requests"
    }
}
