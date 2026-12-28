package com.plenumnation.wala.admin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.plenumnation.wala.admin.data.AdminFirebaseBridge
import com.plenumnation.wala.admin.data.PlenumAdminRepository
import com.plenumnation.wala.admin.model.AdminSession
import com.plenumnation.wala.admin.model.AnalyticsPoint
import com.plenumnation.wala.admin.model.AppNotification
import com.plenumnation.wala.admin.model.MediaItem
import com.plenumnation.wala.admin.model.MediaStatus
import com.plenumnation.wala.admin.model.MediaType
import com.plenumnation.wala.admin.model.NotificationTarget
import com.plenumnation.wala.admin.model.PaymentGateway
import com.plenumnation.wala.admin.model.PaymentRequest
import com.plenumnation.wala.admin.model.PaymentStatus
import com.plenumnation.wala.admin.model.PlatformConfig
import com.plenumnation.wala.admin.model.SubscriptionPlan
import com.plenumnation.wala.admin.model.UserAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlenumAdminUiState(
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val session: AdminSession? = null,
    val media: List<MediaItem> = emptyList(),
    val users: List<UserAccount> = emptyList(),
    val paymentRequests: List<PaymentRequest> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val config: PlatformConfig = PlatformConfig(),
    val darkMode: Boolean = true,
    val customRtdbUrl: String = "",
    val heroRange: String = "Today",
    val chartRange: String = "Last 7 Days",
    val backendConnected: Boolean = false,
    val syncStatusNote: String = "Offline admin workspace active",
    val authError: String? = null,
    val snackbarMessage: String? = null
) {
    val totalUsers: Int get() = users.size
    val totalVideosAndMovies: Int get() = media.count { it.type != MediaType.SONG }
    val totalSongs: Int get() = media.count { it.type == MediaType.SONG }
    val totalYoutube: Int get() = media.count { it.type == MediaType.YOUTUBE || it.youtubeId.isNotBlank() }
    val totalPremiumUsers: Int get() = users.count { it.isPremium }
    val blockedUsersCount: Int get() = users.count { it.isBlocked }
    val pendingPaymentsCount: Int get() = paymentRequests.count { it.status == PaymentStatus.PENDING }
    val totalRevenueNpr: Int
        get() = paymentRequests.filter { it.status == PaymentStatus.APPROVED }.sumOf { it.amountNpr }

    val analyticsSeries: List<AnalyticsPoint>
        get() {
            val baseViews = (media.sumOf { it.viewCount } / 100L).toFloat().coerceAtLeast(1200f)
            return when (chartRange) {
                "Last 30 Days" -> listOf(
                    AnalyticsPoint("W1", baseViews * 0.42f),
                    AnalyticsPoint("W2", baseViews * 0.58f),
                    AnalyticsPoint("W3", baseViews * 0.74f),
                    AnalyticsPoint("W4", baseViews * 0.91f)
                )
                "All Time" -> listOf(
                    AnalyticsPoint("Q1", baseViews * 0.35f),
                    AnalyticsPoint("Q2", baseViews * 0.54f),
                    AnalyticsPoint("Q3", baseViews * 0.79f),
                    AnalyticsPoint("Q4", baseViews * 1.05f)
                )
                else -> listOf(
                    AnalyticsPoint("Mon", baseViews * 0.42f),
                    AnalyticsPoint("Tue", baseViews * 0.49f),
                    AnalyticsPoint("Wed", baseViews * 0.74f),
                    AnalyticsPoint("Thu", baseViews * 0.88f),
                    AnalyticsPoint("Fri", baseViews * 0.64f),
                    AnalyticsPoint("Sat", baseViews * 0.68f),
                    AnalyticsPoint("Sun", baseViews * 0.98f)
                )
            }
        }
}

class PlenumAdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PlenumAdminRepository(application)
    private val _uiState = MutableStateFlow(PlenumAdminUiState())
    val uiState: StateFlow<PlenumAdminUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            session = repo.loadSession(),
            media = repo.loadMedia(),
            users = repo.loadUsers(),
            paymentRequests = repo.loadPaymentRequests(),
            notifications = repo.loadNotifications(),
            config = repo.loadPlatformConfig(),
            darkMode = repo.isDarkMode(),
            customRtdbUrl = repo.getCustomRtdbUrl()
        )
        syncWithBackend(silent = true)
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.value = _uiState.value.copy(authError = "Enter a valid administrator email.")
            return
        }
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(authError = "Password must be at least 6 characters.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, authError = null)
            val fbRes = AdminFirebaseBridge.signInAdminFirebase(getApplication(), cleanEmail, password)
            if (fbRes != null) {
                fbRes.fold(
                    onSuccess = { session ->
                        repo.saveSession(session)
                        _uiState.value = _uiState.value.copy(isLoading = false, session = session)
                        syncWithBackend(silent = true)
                        onSuccess()
                    },
                    onFailure = { err ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            authError = err.message ?: "Admin authentication failed."
                        )
                    }
                )
            } else {
                // Offline / no google-services.json present: authenticate local workspace session
                val session = AdminSession(
                    uid = "admin_local",
                    email = cleanEmail,
                    displayName = cleanEmail.substringBefore('@').replaceFirstChar { it.uppercase() },
                    firebaseClaimVerified = false
                )
                repo.saveSession(session)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    session = session,
                    snackbarMessage = "Signed in (Local Admin Workspace — connect google-services.json for Firebase claim verification)"
                )
                onSuccess()
            }
        }
    }

    fun signOut() {
        AdminFirebaseBridge.signOutFirebaseIfReady(getApplication())
        repo.saveSession(null)
        _uiState.value = _uiState.value.copy(session = null, authError = null)
    }

    fun syncWithBackend(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _uiState.value = _uiState.value.copy(isSyncing = true)
            val snap = AdminFirebaseBridge.syncSnapshot(getApplication(), _uiState.value.customRtdbUrl)
            val mediaList = snap.media?.takeIf { it.isNotEmpty() }?.also { repo.saveMedia(it) }
                ?: _uiState.value.media
            val usersList = snap.users?.takeIf { it.isNotEmpty() }?.also { repo.saveUsers(it) }
                ?: _uiState.value.users
            val payList = snap.paymentRequests?.takeIf { it.isNotEmpty() }?.also { repo.savePaymentRequests(it) }
                ?: _uiState.value.paymentRequests
            val notifList = snap.notifications?.takeIf { it.isNotEmpty() }?.also { repo.saveNotifications(it) }
                ?: _uiState.value.notifications
            val cfg = snap.config?.also { repo.savePlatformConfig(it) } ?: _uiState.value.config

            _uiState.value = _uiState.value.copy(
                isSyncing = false,
                media = mediaList,
                users = usersList,
                paymentRequests = payList,
                notifications = notifList,
                config = cfg,
                backendConnected = snap.connected,
                syncStatusNote = snap.note,
                snackbarMessage = if (!silent) snap.note else _uiState.value.snackbarMessage
            )
        }
    }

    fun setHeroRange(range: String) {
        _uiState.value = _uiState.value.copy(heroRange = range)
    }

    fun setChartRange(range: String) {
        _uiState.value = _uiState.value.copy(chartRange = range)
    }

    fun saveMediaItem(item: MediaItem) {
        val now = System.currentTimeMillis()
        val finalItem = if (item.id.isBlank()) {
            val prefix = when (item.type) {
                MediaType.MOVIE -> "mov"
                MediaType.VIDEO -> "vid"
                MediaType.SONG -> "song"
                MediaType.YOUTUBE -> "yt"
            }
            item.copy(id = "${prefix}_${now}", createdAt = now, updatedAt = now)
        } else {
            item.copy(updatedAt = now, createdAt = if (item.createdAt == 0L) now else item.createdAt)
        }

        val current = _uiState.value.media.filterNot { it.id == finalItem.id }
        val updated = listOf(finalItem) + current
        repo.saveMedia(updated)
        _uiState.value = _uiState.value.copy(
            media = updated,
            snackbarMessage = "Saved '${finalItem.title}'"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.upsertMedia(getApplication(), finalItem, _uiState.value.customRtdbUrl)
        }
    }

    fun deleteMediaItem(mediaId: String) {
        val target = _uiState.value.media.firstOrNull { it.id == mediaId }
        val updated = _uiState.value.media.filterNot { it.id == mediaId }
        repo.saveMedia(updated)
        _uiState.value = _uiState.value.copy(
            media = updated,
            snackbarMessage = "Deleted '${target?.title ?: mediaId}'"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.deleteMedia(getApplication(), mediaId, _uiState.value.customRtdbUrl)
        }
    }

    fun toggleMediaPublished(item: MediaItem) {
        val nextStatus = if (item.status == MediaStatus.PUBLISHED) MediaStatus.DRAFT else MediaStatus.PUBLISHED
        saveMediaItem(item.copy(status = nextStatus))
    }

    fun addYoutubeEntry(
        existingId: String?,
        title: String,
        channelOrAuthor: String,
        youtubeUrlOrId: String,
        category: String,
        description: String,
        isTrending: Boolean,
        isPremiumOnly: Boolean
    ): Boolean {
        val ytId = extractYoutubeId(youtubeUrlOrId)
        if (ytId.isBlank() || title.isBlank()) {
            _uiState.value = _uiState.value.copy(snackbarMessage = "Enter a valid title and YouTube URL or 11-char ID.")
            return false
        }
        val item = MediaItem(
            id = existingId ?: "",
            title = title.trim(),
            subtitle = "OFFICIAL YOUTUBE INTEGRATION",
            artistOrDirector = channelOrAuthor.trim().ifBlank { "YouTube Channel" },
            category = category.trim().ifBlank { "YouTube" },
            genre = category.trim().ifBlank { "Video" },
            type = MediaType.YOUTUBE,
            releaseYear = 2025,
            durationSeconds = 0,
            posterUrl = "https://img.youtube.com/vi/$ytId/hqdefault.jpg",
            streamUrl = "https://www.youtube.com/watch?v=$ytId",
            youtubeId = ytId,
            description = description.trim().ifBlank { "Curated official YouTube video managed via Plenum Nation Admin." },
            rating = 4.8,
            isTrending = isTrending,
            isFeatured = isTrending,
            isRecentlyAdded = true,
            isPremiumOnly = isPremiumOnly,
            status = MediaStatus.PUBLISHED,
            paletteStartHex = 0xFFDC2626L,
            paletteEndHex = 0xFF4338CAL
        )
        saveMediaItem(item)
        return true
    }

    fun toggleUserBlocked(user: UserAccount, reason: String) {
        val now = System.currentTimeMillis()
        val updatedUser = user.copy(
            isBlocked = !user.isBlocked,
            blockReason = if (!user.isBlocked) reason.ifBlank { "Blocked by Plenum Nation Administrator" } else "",
            updatedAt = now
        )
        val updatedList = _uiState.value.users.map { if (it.uid == user.uid) updatedUser else it }
        repo.saveUsers(updatedList)
        _uiState.value = _uiState.value.copy(
            users = updatedList,
            snackbarMessage = if (updatedUser.isBlocked) "Blocked ${user.displayName}" else "Unblocked ${user.displayName}"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.upsertUser(getApplication(), updatedUser, _uiState.value.customRtdbUrl)
        }
    }

    fun setUserPremiumPlan(user: UserAccount, plan: SubscriptionPlan) {
        val now = System.currentTimeMillis()
        val expiry = when (plan) {
            SubscriptionPlan.FREE -> 0L
            SubscriptionPlan.MONTHLY -> now + 30L * 24L * 3600L * 1000L
            SubscriptionPlan.YEARLY -> now + 365L * 24L * 3600L * 1000L
        }
        val updatedUser = user.copy(
            isPremium = plan != SubscriptionPlan.FREE,
            premiumPlan = plan,
            premiumExpiryMs = expiry,
            updatedAt = now
        )
        val updatedList = _uiState.value.users.map { if (it.uid == user.uid) updatedUser else it }
        repo.saveUsers(updatedList)
        _uiState.value = _uiState.value.copy(
            users = updatedList,
            snackbarMessage = "Updated ${user.displayName} to ${plan.label}"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.upsertUser(getApplication(), updatedUser, _uiState.value.customRtdbUrl)
        }
    }

    fun approvePaymentRequest(request: PaymentRequest) {
        val now = System.currentTimeMillis()
        val updatedReq = request.copy(status = PaymentStatus.APPROVED, rejectionReason = "", updatedAt = now)
        val updatedPayments = _uiState.value.paymentRequests.map { if (it.id == request.id) updatedReq else it }
        repo.savePaymentRequests(updatedPayments)

        val targetUser = _uiState.value.users.firstOrNull { it.uid == request.uid }
        val durationMs = if (request.plan == SubscriptionPlan.YEARLY) 365L * 86400_000L else 30L * 86400_000L
        val updatedUser = (targetUser ?: UserAccount(
            uid = request.uid,
            displayName = request.userName,
            email = request.userEmail,
            createdAt = now
        )).copy(
            isPremium = true,
            premiumPlan = request.plan,
            premiumExpiryMs = now + durationMs,
            updatedAt = now
        )
        val updatedUsers = if (targetUser != null) {
            _uiState.value.users.map { if (it.uid == updatedUser.uid) updatedUser else it }
        } else {
            listOf(updatedUser) + _uiState.value.users
        }
        repo.saveUsers(updatedUsers)

        _uiState.value = _uiState.value.copy(
            paymentRequests = updatedPayments,
            users = updatedUsers,
            snackbarMessage = "Approved ${request.gateway.displayName} payment for ${request.userName}"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.upsertPaymentRequest(getApplication(), updatedReq, _uiState.value.customRtdbUrl)
            AdminFirebaseBridge.upsertUser(getApplication(), updatedUser, _uiState.value.customRtdbUrl)
        }
    }

    fun rejectPaymentRequest(request: PaymentRequest, reason: String) {
        val now = System.currentTimeMillis()
        val updatedReq = request.copy(
            status = PaymentStatus.REJECTED,
            rejectionReason = reason.ifBlank { "Transaction reference could not be verified" },
            updatedAt = now
        )
        val updatedPayments = _uiState.value.paymentRequests.map { if (it.id == request.id) updatedReq else it }
        repo.savePaymentRequests(updatedPayments)
        _uiState.value = _uiState.value.copy(
            paymentRequests = updatedPayments,
            snackbarMessage = "Rejected payment ${request.transactionRef}"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.upsertPaymentRequest(getApplication(), updatedReq, _uiState.value.customRtdbUrl)
        }
    }

    fun savePlatformConfig(newConfig: PlatformConfig) {
        val stamped = newConfig.copy(updatedAt = System.currentTimeMillis())
        repo.savePlatformConfig(stamped)
        _uiState.value = _uiState.value.copy(
            config = stamped,
            snackbarMessage = "Platform configuration saved"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.savePlatformConfig(getApplication(), stamped, _uiState.value.customRtdbUrl)
        }
    }

    fun sendNotification(title: String, message: String, target: NotificationTarget, mediaId: String) {
        if (title.isBlank() || message.isBlank()) {
            _uiState.value = _uiState.value.copy(snackbarMessage = "Enter both notification title and message.")
            return
        }
        val now = System.currentTimeMillis()
        val notif = AppNotification(
            id = "notif_$now",
            title = title.trim(),
            message = message.trim(),
            target = target,
            mediaId = mediaId.trim(),
            createdAt = now
        )
        val updated = listOf(notif) + _uiState.value.notifications
        repo.saveNotifications(updated)
        _uiState.value = _uiState.value.copy(
            notifications = updated,
            snackbarMessage = "Notification dispatched to ${target.label}"
        )
        viewModelScope.launch {
            AdminFirebaseBridge.pushNotification(getApplication(), notif, _uiState.value.customRtdbUrl)
        }
    }

    fun deleteNotification(id: String) {
        val updated = _uiState.value.notifications.filterNot { it.id == id }
        repo.saveNotifications(updated)
        _uiState.value = _uiState.value.copy(notifications = updated)
        viewModelScope.launch {
            AdminFirebaseBridge.deleteNotification(getApplication(), id, _uiState.value.customRtdbUrl)
        }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.darkMode
        repo.setDarkMode(next)
        _uiState.value = _uiState.value.copy(darkMode = next)
    }

    fun updateCustomRtdbUrl(url: String) {
        repo.setCustomRtdbUrl(url)
        _uiState.value = _uiState.value.copy(customRtdbUrl = url.trim())
        syncWithBackend(silent = false)
    }

    fun dismissSnackbar() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }

    fun clearAuthError() {
        _uiState.value = _uiState.value.copy(authError = null)
    }

    companion object {
        private val ytPatterns = listOf(
            Regex("(?:v=|/v/|youtu\\.be/|/embed/|/shorts/)([A-Za-z0-9_-]{11})"),
            Regex("^([A-Za-z0-9_-]{11})$")
        )

        fun extractYoutubeId(input: String): String {
            val trimmed = input.trim()
            for (pattern in ytPatterns) {
                val match = pattern.find(trimmed)
                if (match != null) return match.groupValues[1]
            }
            return ""
        }
    }
}
