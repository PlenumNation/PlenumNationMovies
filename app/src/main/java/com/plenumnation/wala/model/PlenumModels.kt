package com.plenumnation.wala.model

import org.json.JSONObject

enum class MediaType {
    MOVIE,
    VIDEO,
    SONG,
    YOUTUBE;

    companion object {
        fun fromString(value: String): MediaType =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: VIDEO
    }
}

enum class MediaStatus {
    PUBLISHED,
    DRAFT;

    companion object {
        fun fromString(value: String): MediaStatus =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: PUBLISHED
    }
}

enum class SubscriptionPlan(val label: String, val defaultPriceNpr: Int) {
    FREE("Free Tier", 0),
    MONTHLY("Monthly Premium", 99),
    YEARLY("Yearly Premium", 999);

    companion object {
        fun fromString(value: String): SubscriptionPlan =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: FREE
    }
}

enum class PaymentGateway(val displayName: String) {
    ESEWA("eSewa"),
    KHALTI("Khalti"),
    MANUAL("Manual Bank / QR");

    companion object {
        fun fromString(value: String): PaymentGateway =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: MANUAL
    }
}

enum class PaymentStatus(val displayName: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromString(value: String): PaymentStatus =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: PENDING
    }
}

enum class NotificationTarget(val label: String) {
    ALL("All Users"),
    FREE("Free Users"),
    PREMIUM("Premium Members");

    companion object {
        fun fromString(value: String): NotificationTarget =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: ALL
    }
}

enum class RepeatModeState {
    OFF,
    ALL,
    ONE
}

data class MediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val artistOrDirector: String,
    val category: String,
    val genre: String,
    val type: MediaType,
    val releaseYear: Int,
    val durationSeconds: Int,
    val posterUrl: String,
    val streamUrl: String,
    val youtubeId: String,
    val description: String,
    val rating: Double,
    val isTrending: Boolean = false,
    val isPopular: Boolean = false,
    val isFeatured: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val isPremiumOnly: Boolean = false,
    val status: MediaStatus = MediaStatus.PUBLISHED,
    val viewCount: Long = 0L,
    val paletteStartHex: Long = 0xFF5B21B6L,
    val paletteEndHex: Long = 0xFFEF4444L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    val formattedDuration: String
        get() {
            if (durationSeconds <= 0) return "Live"
            val hours = durationSeconds / 3600
            val mins = (durationSeconds % 3600) / 60
            val secs = durationSeconds % 60
            return when {
                hours > 0 -> "${hours}h ${mins}m"
                type == MediaType.SONG -> String.format("%d:%02d", mins, secs)
                else -> "${mins}m"
            }
        }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("subtitle", subtitle)
        put("artistOrDirector", artistOrDirector)
        put("category", category)
        put("genre", genre)
        put("type", type.name)
        put("releaseYear", releaseYear)
        put("durationSeconds", durationSeconds)
        put("posterUrl", posterUrl)
        put("streamUrl", streamUrl)
        put("youtubeId", youtubeId)
        put("description", description)
        put("rating", rating)
        put("isTrending", isTrending)
        put("isPopular", isPopular)
        put("isFeatured", isFeatured)
        put("isRecentlyAdded", isRecentlyAdded)
        put("isPremiumOnly", isPremiumOnly)
        put("status", status.name.lowercase())
        put("viewCount", viewCount)
        put("paletteStartHex", paletteStartHex)
        put("paletteEndHex", paletteEndHex)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(json: JSONObject, fallbackId: String = ""): MediaItem {
            val idVal = json.optString("id", "").ifBlank { fallbackId }
            val ytId = json.optString("youtubeId", "")
            val rawType = json.optString("type", "")
            val inferredType = if (rawType.isBlank() && ytId.isNotBlank()) MediaType.YOUTUBE else MediaType.fromString(rawType)
            return MediaItem(
                id = idVal,
                title = json.optString("title", "Untitled"),
                subtitle = json.optString("subtitle", ""),
                artistOrDirector = json.optString("artistOrDirector", "Plenum Studio"),
                category = json.optString("category", "Entertainment"),
                genre = json.optString("genre", "Drama"),
                type = inferredType,
                releaseYear = json.optInt("releaseYear", 2024),
                durationSeconds = json.optInt("durationSeconds", 0),
                posterUrl = json.optString("posterUrl", ""),
                streamUrl = json.optString("streamUrl", ""),
                youtubeId = ytId,
                description = json.optString("description", ""),
                rating = json.optDouble("rating", 4.5),
                isTrending = json.optBoolean("isTrending", false),
                isPopular = json.optBoolean("isPopular", false),
                isFeatured = json.optBoolean("isFeatured", false),
                isRecentlyAdded = json.optBoolean("isRecentlyAdded", false),
                isPremiumOnly = json.optBoolean("isPremiumOnly", false),
                status = MediaStatus.fromString(json.optString("status", "published")),
                viewCount = json.optLong("viewCount", 0L),
                paletteStartHex = json.optLong("paletteStartHex", 0xFF5B21B6L),
                paletteEndHex = json.optLong("paletteEndHex", 0xFFEF4444L),
                createdAt = json.optLong("createdAt", 0L),
                updatedAt = json.optLong("updatedAt", 0L)
            )
        }
    }
}

data class UserAccount(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String = "",
    val isBlocked: Boolean = false,
    val blockReason: String = "",
    val isPremium: Boolean = false,
    val premiumPlan: SubscriptionPlan = SubscriptionPlan.FREE,
    val premiumExpiryMs: Long = 0L,
    val role: String = "user",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("uid", uid)
        put("displayName", displayName)
        put("email", email)
        put("photoUrl", photoUrl)
        put("isBlocked", isBlocked)
        put("blockReason", blockReason)
        put("isPremium", isPremium)
        put("premiumPlan", premiumPlan.name)
        put("premiumExpiryMs", premiumExpiryMs)
        put("role", role)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(json: JSONObject, fallbackUid: String = ""): UserAccount {
            val uidVal = json.optString("uid", "").ifBlank { fallbackUid }
            return UserAccount(
                uid = uidVal,
                displayName = json.optString("displayName", "Plenum Member"),
                email = json.optString("email", ""),
                photoUrl = json.optString("photoUrl", ""),
                isBlocked = json.optBoolean("isBlocked", false),
                blockReason = json.optString("blockReason", ""),
                isPremium = json.optBoolean("isPremium", false),
                premiumPlan = SubscriptionPlan.fromString(json.optString("premiumPlan", "FREE")),
                premiumExpiryMs = json.optLong("premiumExpiryMs", 0L),
                role = json.optString("role", "user"),
                createdAt = json.optLong("createdAt", 0L),
                updatedAt = json.optLong("updatedAt", 0L)
            )
        }
    }
}

data class PaymentRequest(
    val id: String,
    val uid: String,
    val userEmail: String,
    val userName: String,
    val plan: SubscriptionPlan,
    val amountNpr: Int,
    val gateway: PaymentGateway,
    val transactionRef: String,
    val proofNote: String,
    val status: PaymentStatus = PaymentStatus.PENDING,
    val rejectionReason: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("uid", uid)
        put("userEmail", userEmail)
        put("userName", userName)
        put("plan", plan.name)
        put("amountNpr", amountNpr)
        put("gateway", gateway.name)
        put("transactionRef", transactionRef)
        put("proofNote", proofNote)
        put("status", status.name.lowercase())
        put("rejectionReason", rejectionReason)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(json: JSONObject, fallbackId: String = ""): PaymentRequest {
            return PaymentRequest(
                id = json.optString("id", "").ifBlank { fallbackId },
                uid = json.optString("uid", ""),
                userEmail = json.optString("userEmail", ""),
                userName = json.optString("userName", "User"),
                plan = SubscriptionPlan.fromString(json.optString("plan", "MONTHLY")),
                amountNpr = json.optInt("amountNpr", 99),
                gateway = PaymentGateway.fromString(json.optString("gateway", "ESEWA")),
                transactionRef = json.optString("transactionRef", ""),
                proofNote = json.optString("proofNote", ""),
                status = PaymentStatus.fromString(json.optString("status", "pending")),
                rejectionReason = json.optString("rejectionReason", ""),
                createdAt = json.optLong("createdAt", 0L),
                updatedAt = json.optLong("updatedAt", 0L)
            )
        }
    }
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val target: NotificationTarget = NotificationTarget.ALL,
    val mediaId: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = 0L
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("message", message)
        put("target", target.name)
        put("mediaId", mediaId)
        put("isRead", isRead)
        put("createdAt", createdAt)
    }

    companion object {
        fun fromJson(json: JSONObject, fallbackId: String = ""): AppNotification {
            return AppNotification(
                id = json.optString("id", "").ifBlank { fallbackId },
                title = json.optString("title", "Plenum Nation"),
                message = json.optString("message", ""),
                target = NotificationTarget.fromString(json.optString("target", "ALL")),
                mediaId = json.optString("mediaId", ""),
                isRead = json.optBoolean("isRead", false),
                createdAt = json.optLong("createdAt", 0L)
            )
        }
    }
}

data class WatchHistoryEntry(
    val mediaId: String,
    val positionMs: Long,
    val durationMs: Long,
    val watchedAt: Long
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    fun toJson(): JSONObject = JSONObject().apply {
        put("mediaId", mediaId)
        put("positionMs", positionMs)
        put("durationMs", durationMs)
        put("watchedAt", watchedAt)
    }

    companion object {
        fun fromJson(json: JSONObject): WatchHistoryEntry = WatchHistoryEntry(
            mediaId = json.optString("mediaId", ""),
            positionMs = json.optLong("positionMs", 0L),
            durationMs = json.optLong("durationMs", 0L),
            watchedAt = json.optLong("watchedAt", 0L)
        )
    }
}

data class PlatformConfig(
    val monthlyPriceNpr: Int = 99,
    val yearlyPriceNpr: Int = 999,
    val esewaMerchantName: String = "Plenum Nation Pvt. Ltd.",
    val esewaId: String = "9800000000",
    val khaltiMerchantName: String = "Plenum Nation Digital",
    val khaltiPublicId: String = "plenumnation-khalti",
    val adsEnabled: Boolean = true,
    val admobTestMode: Boolean = true,
    val admobAppId: String = "ca-app-pub-3940256099942544~3347511713",
    val bannerUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    val interstitialUnitId: String = "ca-app-pub-3940256099942544/1033173712",
    val rewardedUnitId: String = "ca-app-pub-3940256099942544/5224354917",
    val maintenanceMode: Boolean = false,
    val allowRegistrations: Boolean = true,
    val youtubeEnabled: Boolean = true,
    val updatedAt: Long = 0L
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("monthlyPriceNpr", monthlyPriceNpr)
        put("yearlyPriceNpr", yearlyPriceNpr)
        put("esewaMerchantName", esewaMerchantName)
        put("esewaId", esewaId)
        put("khaltiMerchantName", khaltiMerchantName)
        put("khaltiPublicId", khaltiPublicId)
        put("adsEnabled", adsEnabled)
        put("admobTestMode", admobTestMode)
        put("admobAppId", admobAppId)
        put("bannerUnitId", bannerUnitId)
        put("interstitialUnitId", interstitialUnitId)
        put("rewardedUnitId", rewardedUnitId)
        put("maintenanceMode", maintenanceMode)
        put("allowRegistrations", allowRegistrations)
        put("youtubeEnabled", youtubeEnabled)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(json: JSONObject): PlatformConfig = PlatformConfig(
            monthlyPriceNpr = json.optInt("monthlyPriceNpr", 99),
            yearlyPriceNpr = json.optInt("yearlyPriceNpr", 999),
            esewaMerchantName = json.optString("esewaMerchantName", "Plenum Nation Pvt. Ltd."),
            esewaId = json.optString("esewaId", "9800000000"),
            khaltiMerchantName = json.optString("khaltiMerchantName", "Plenum Nation Digital"),
            khaltiPublicId = json.optString("khaltiPublicId", "plenumnation-khalti"),
            adsEnabled = json.optBoolean("adsEnabled", true),
            admobTestMode = json.optBoolean("admobTestMode", true),
            admobAppId = json.optString("admobAppId", "ca-app-pub-3940256099942544~3347511713"),
            bannerUnitId = json.optString("bannerUnitId", "ca-app-pub-3940256099942544/6300978111"),
            interstitialUnitId = json.optString("interstitialUnitId", "ca-app-pub-3940256099942544/1033173712"),
            rewardedUnitId = json.optString("rewardedUnitId", "ca-app-pub-3940256099942544/5224354917"),
            maintenanceMode = json.optBoolean("maintenanceMode", false),
            allowRegistrations = json.optBoolean("allowRegistrations", true),
            youtubeEnabled = json.optBoolean("youtubeEnabled", true),
            updatedAt = json.optLong("updatedAt", 0L)
        )
    }
}

data class UserPreferences(
    val darkMode: Boolean = true,
    val onboardingDone: Boolean = false,
    val rememberMe: Boolean = true,
    val savedEmail: String = "",
    val videoQuality: String = "1080p HD",
    val autoplayNext: Boolean = true,
    val customRtdbUrl: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("darkMode", darkMode)
        put("onboardingDone", onboardingDone)
        put("rememberMe", rememberMe)
        put("savedEmail", savedEmail)
        put("videoQuality", videoQuality)
        put("autoplayNext", autoplayNext)
        put("customRtdbUrl", customRtdbUrl)
    }

    companion object {
        fun fromJson(json: JSONObject): UserPreferences = UserPreferences(
            darkMode = json.optBoolean("darkMode", true),
            onboardingDone = json.optBoolean("onboardingDone", false),
            rememberMe = json.optBoolean("rememberMe", true),
            savedEmail = json.optString("savedEmail", ""),
            videoQuality = json.optString("videoQuality", "1080p HD"),
            autoplayNext = json.optBoolean("autoplayNext", true),
            customRtdbUrl = json.optString("customRtdbUrl", "")
        )
    }
}
