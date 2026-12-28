package com.plenumnation.wala.admin.data

import android.content.Context
import android.content.SharedPreferences
import com.plenumnation.wala.admin.model.AdminSession
import com.plenumnation.wala.admin.model.AppNotification
import com.plenumnation.wala.admin.model.MediaItem
import com.plenumnation.wala.admin.model.PaymentRequest
import com.plenumnation.wala.admin.model.PlatformConfig
import com.plenumnation.wala.admin.model.UserAccount
import org.json.JSONArray
import org.json.JSONObject

class PlenumAdminRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSession(): AdminSession? {
        val raw = prefs.getString(KEY_ADMIN_SESSION, null) ?: return null
        return try {
            AdminSession.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            null
        }
    }

    fun saveSession(session: AdminSession?) {
        if (session == null) {
            prefs.edit().remove(KEY_ADMIN_SESSION).apply()
        } else {
            prefs.edit().putString(KEY_ADMIN_SESSION, session.toJson().toString()).apply()
        }
    }

    fun loadMedia(): List<MediaItem> {
        val raw = prefs.getString(KEY_ADMIN_MEDIA, null)
        if (raw.isNullOrBlank()) {
            saveMedia(AdminSeedData.seedMedia)
            return AdminSeedData.seedMedia
        }
        return parseArray(raw) { MediaItem.fromJson(it) }.ifEmpty { AdminSeedData.seedMedia }
    }

    fun saveMedia(items: List<MediaItem>) {
        val arr = JSONArray().apply { items.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_ADMIN_MEDIA, arr.toString()).apply()
    }

    fun loadUsers(): List<UserAccount> {
        val raw = prefs.getString(KEY_ADMIN_USERS, null)
        if (raw.isNullOrBlank()) {
            saveUsers(AdminSeedData.seedUsers)
            return AdminSeedData.seedUsers
        }
        return parseArray(raw) { UserAccount.fromJson(it) }.ifEmpty { AdminSeedData.seedUsers }
    }

    fun saveUsers(users: List<UserAccount>) {
        val arr = JSONArray().apply { users.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_ADMIN_USERS, arr.toString()).apply()
    }

    fun loadPaymentRequests(): List<PaymentRequest> {
        val raw = prefs.getString(KEY_ADMIN_PAYMENTS, null)
        if (raw.isNullOrBlank()) {
            savePaymentRequests(AdminSeedData.seedPaymentRequests)
            return AdminSeedData.seedPaymentRequests
        }
        return parseArray(raw) { PaymentRequest.fromJson(it) }
            .sortedByDescending { it.createdAt }
    }

    fun savePaymentRequests(requests: List<PaymentRequest>) {
        val arr = JSONArray().apply { requests.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_ADMIN_PAYMENTS, arr.toString()).apply()
    }

    fun loadNotifications(): List<AppNotification> {
        val raw = prefs.getString(KEY_ADMIN_NOTIFS, null)
        if (raw.isNullOrBlank()) {
            saveNotifications(AdminSeedData.seedNotifications)
            return AdminSeedData.seedNotifications
        }
        return parseArray(raw) { AppNotification.fromJson(it) }
            .sortedByDescending { it.createdAt }
    }

    fun saveNotifications(notifications: List<AppNotification>) {
        val arr = JSONArray().apply { notifications.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_ADMIN_NOTIFS, arr.toString()).apply()
    }

    fun loadPlatformConfig(): PlatformConfig {
        val raw = prefs.getString(KEY_ADMIN_CONFIG, null) ?: return PlatformConfig()
        return try {
            PlatformConfig.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            PlatformConfig()
        }
    }

    fun savePlatformConfig(config: PlatformConfig) {
        prefs.edit().putString(KEY_ADMIN_CONFIG, config.toJson().toString()).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, true)

    fun setDarkMode(dark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }

    fun getCustomRtdbUrl(): String = prefs.getString(KEY_RTDB_URL, "") ?: ""

    fun setCustomRtdbUrl(url: String) {
        prefs.edit().putString(KEY_RTDB_URL, url.trim()).apply()
    }

    private fun <T> parseArray(raw: String, mapper: (JSONObject) -> T): List<T> {
        val list = mutableListOf<T>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list += mapper(obj)
            }
        } catch (_: Exception) {
        }
        return list
    }

    companion object {
        private const val PREFS_NAME = "plenum_admin_store"
        private const val KEY_ADMIN_SESSION = "key_admin_session"
        private const val KEY_ADMIN_MEDIA = "key_admin_media"
        private const val KEY_ADMIN_USERS = "key_admin_users"
        private const val KEY_ADMIN_PAYMENTS = "key_admin_payments"
        private const val KEY_ADMIN_NOTIFS = "key_admin_notifs"
        private const val KEY_ADMIN_CONFIG = "key_admin_config"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_RTDB_URL = "key_rtdb_url"
    }
}
