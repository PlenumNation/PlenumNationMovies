package com.plenumnation.wala.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.plenumnation.wala.data.FirebaseBridge
import com.plenumnation.wala.data.PlenumUserRepository
import com.plenumnation.wala.model.AppNotification
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.MediaType
import com.plenumnation.wala.model.PaymentGateway
import com.plenumnation.wala.model.PaymentRequest
import com.plenumnation.wala.model.PaymentStatus
import com.plenumnation.wala.model.PlatformConfig
import com.plenumnation.wala.model.SubscriptionPlan
import com.plenumnation.wala.model.UserAccount
import com.plenumnation.wala.model.UserPreferences
import com.plenumnation.wala.model.WatchHistoryEntry
import com.plenumnation.wala.player.MusicPlaybackState
import com.plenumnation.wala.player.PlenumMusicController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlenumUserUiState(
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val catalog: List<MediaItem> = emptyList(),
    val currentUser: UserAccount? = null,
    val preferences: UserPreferences = UserPreferences(),
    val platformConfig: PlatformConfig = PlatformConfig(),
    val favoriteIds: Set<String> = emptySet(),
    val watchlistIds: Set<String> = emptySet(),
    val watchHistory: List<WatchHistoryEntry> = emptyList(),
    val searchQuery: String = "",
    val searchHistory: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val selectedMediaFilter: String = "All",
    val notifications: List<AppNotification> = emptyList(),
    val paymentRequests: List<PaymentRequest> = emptyList(),
    val musicState: MusicPlaybackState = MusicPlaybackState(),
    val syncStatusMessage: String = "Local catalog ready",
    val authError: String? = null,
    val blockedNotice: String? = null,
    val snackbarMessage: String? = null
) {
    val featuredItems: List<MediaItem>
        get() = catalog.filter { it.isFeatured && it.type != MediaType.SONG }.ifEmpty {
            catalog.filter { it.type != MediaType.SONG }.take(5)
        }

    val trendingVideos: List<MediaItem>
        get() = catalog.filter { it.isTrending && it.type != MediaType.SONG }

    val popularMovies: List<MediaItem>
        get() = catalog.filter { it.isPopular && it.type != MediaType.SONG }

    val recentlyAdded: List<MediaItem>
        get() = catalog.filter { it.isRecentlyAdded }.sortedByDescending { it.updatedAt }

    val songs: List<MediaItem>
        get() = catalog.filter { it.type == MediaType.SONG }

    val youtubeVideos: List<MediaItem>
        get() = catalog.filter { it.type == MediaType.YOUTUBE || it.youtubeId.isNotBlank() }

    val videoAndMovieCatalog: List<MediaItem>
        get() = catalog.filter { it.type != MediaType.SONG }

    val categories: List<String>
        get() = listOf("All") + catalog.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()

    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val continueWatchingItems: List<Pair<MediaItem, WatchHistoryEntry>>
        get() = watchHistory.mapNotNull { entry ->
            val media = catalog.firstOrNull { it.id == entry.mediaId }
            if (media != null) media to entry else null
        }
}

class PlenumUserViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PlenumUserRepository(application)
    private val musicController = PlenumMusicController(application, viewModelScope)

    private val _uiState = MutableStateFlow(PlenumUserUiState())
    val uiState: StateFlow<PlenumUserUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
        viewModelScope.launch {
            musicController.state.collect { mState ->
                _uiState.value = _uiState.value.copy(musicState = mState)
            }
        }
    }

    private fun loadInitialData() {
        val catalog = repo.loadCatalog()
        val prefs = repo.loadPreferences()
        val user = repo.loadCurrentUser()
        val favs = repo.loadFavoriteIds()
        val watch = repo.loadWatchlistIds()
        val history = repo.loadWatchHistory()
        val searches = repo.loadSearchHistory()
        val notifs = repo.loadNotifications()
        val payments = repo.loadPaymentRequests()
        val config = repo.loadPlatformConfig()

        val blockedMsg = if (user?.isBlocked == true) {
            user.blockReason.ifBlank { "Your account has been restricted by an administrator." }
        } else {
            null
        }

        _uiState.value = _uiState.value.copy(
            catalog = catalog,
            preferences = prefs,
            currentUser = user,
            favoriteIds = favs,
            watchlistIds = watch,
            watchHistory = history,
            searchHistory = searches,
            notifications = notifs,
            paymentRequests = payments,
            platformConfig = config,
            blockedNotice = blockedMsg
        )
        musicController.primeDefaultSong(catalog.filter { it.type == MediaType.SONG })
        FirebaseBridge.subscribeFcmIfReady(getApplication())
        syncWithBackend(silent = true)
    }

    fun completeOnboarding() {
        val updated = _uiState.value.preferences.copy(onboardingDone = true)
        repo.savePreferences(updated)
        _uiState.value = _uiState.value.copy(preferences = updated)
    }

    fun signIn(email: String, password: String, rememberMe: Boolean, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.value = _uiState.value.copy(authError = "Please enter a valid email address.")
            return
        }
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(authError = "Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, authError = null, blockedNotice = null)
            val fbRes = FirebaseBridge.signInFirebaseIfAvailable(getApplication(), cleanEmail, password)
            val result = fbRes ?: repo.authenticateLocal(cleanEmail, password)
            result.fold(
                onSuccess = { account ->
                    val prefs = _uiState.value.preferences.copy(
                        rememberMe = rememberMe,
                        savedEmail = if (rememberMe) cleanEmail else ""
                    )
                    repo.savePreferences(prefs)
                    repo.saveCurrentUser(account)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        currentUser = account,
                        preferences = prefs,
                        authError = null
                    )
                    syncWithBackend(silent = true)
                    onSuccess()
                },
                onFailure = { err ->
                    val isBlocked = err is SecurityException || (err.message?.contains("blocked", ignoreCase = true) == true)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        authError = if (isBlocked) null else (err.message ?: "Sign in failed."),
                        blockedNotice = if (isBlocked) err.message else null
                    )
                }
            )
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String, onSuccess: () -> Unit) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (!_uiState.value.platformConfig.allowRegistrations) {
            _uiState.value = _uiState.value.copy(authError = "Registrations are currently paused by Admin.")
            return
        }
        if (cleanName.length < 2) {
            _uiState.value = _uiState.value.copy(authError = "Please enter your full name.")
            return
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _uiState.value = _uiState.value.copy(authError = "Please enter a valid email address.")
            return
        }
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(authError = "Password must be at least 6 characters.")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(authError = "Passwords do not match.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, authError = null)
            val fbReg = FirebaseBridge.registerFirebaseIfAvailable(getApplication(), cleanName, cleanEmail, password)
            val finalRes = if (fbReg != null) {
                fbReg.mapCatching { fbAccount ->
                    repo.registerLocal(cleanName, cleanEmail, password, fbAccount.uid).getOrElse { fbAccount }
                }
            } else {
                repo.registerLocal(cleanName, cleanEmail, password)
            }
            finalRes.fold(
                onSuccess = { account ->
                    val prefs = _uiState.value.preferences.copy(savedEmail = cleanEmail, rememberMe = true)
                    repo.savePreferences(prefs)
                    FirebaseBridge.pushUserProfile(getApplication(), account, prefs.customRtdbUrl)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        currentUser = account,
                        preferences = prefs,
                        authError = null,
                        snackbarMessage = "Welcome to Plenum Nation, ${account.displayName}!"
                    )
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        authError = err.message ?: "Registration failed."
                    )
                }
            )
        }
    }

    fun continueAsDemoUser(onSuccess: () -> Unit) {
        val now = System.currentTimeMillis()
        val demo = UserAccount(
            uid = "usr_plenum_viewer",
            displayName = "Plenum Viewer",
            email = "viewer@plenumnation.com",
            isBlocked = false,
            isPremium = false,
            premiumPlan = SubscriptionPlan.FREE,
            role = "user",
            createdAt = now,
            updatedAt = now
        )
        repo.saveCurrentUser(demo)
        _uiState.value = _uiState.value.copy(
            currentUser = demo,
            authError = null,
            blockedNotice = null,
            snackbarMessage = "Signed in as Plenum Viewer"
        )
        viewModelScope.launch {
            FirebaseBridge.pushUserProfile(getApplication(), demo, _uiState.value.preferences.customRtdbUrl)
        }
        onSuccess()
    }

    fun resetPassword(email: String, newPassword: String) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || newPassword.length < 6) {
            _uiState.value = _uiState.value.copy(snackbarMessage = "Enter a valid email and 6+ character new password.")
            return
        }
        val updated = repo.updateLocalPassword(cleanEmail, newPassword)
        _uiState.value = _uiState.value.copy(
            snackbarMessage = if (updated) "Password updated for $cleanEmail." else "No local account found for $cleanEmail."
        )
    }

    fun signOut() {
        musicController.pause()
        FirebaseBridge.signOutFirebaseIfReady(getApplication())
        repo.saveCurrentUser(null)
        _uiState.value = _uiState.value.copy(
            currentUser = null,
            blockedNotice = null,
            authError = null
        )
    }

    fun syncWithBackend(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _uiState.value = _uiState.value.copy(isSyncing = true)
            val result = FirebaseBridge.syncAllFromBackend(
                context = getApplication(),
                uid = _uiState.value.currentUser?.uid,
                customRtdbUrl = _uiState.value.preferences.customRtdbUrl
            )
            var currentCatalog = _uiState.value.catalog
            if (result.media != null && result.media.isNotEmpty()) {
                currentCatalog = repo.mergeRemoteCatalog(result.media)
            }
            var currentNotifs = _uiState.value.notifications
            if (result.notifications != null && result.notifications.isNotEmpty()) {
                val readIds = currentNotifs.filter { it.isRead }.map { it.id }.toSet()
                currentNotifs = result.notifications.map { it.copy(isRead = readIds.contains(it.id)) }
                repo.saveNotifications(currentNotifs)
            }
            val updatedConfig = result.platformConfig?.also { repo.savePlatformConfig(it) }
                ?: _uiState.value.platformConfig
            var updatedUser = _uiState.value.currentUser
            var blockedMsg = _uiState.value.blockedNotice
            if (result.userRecord != null && updatedUser != null) {
                updatedUser = result.userRecord
                repo.saveCurrentUser(updatedUser)
                if (updatedUser.isBlocked) {
                    musicController.pause()
                    blockedMsg = updatedUser.blockReason.ifBlank { "Your account has been blocked by Plenum Nation Admin." }
                } else {
                    blockedMsg = null
                }
            }
            val updatedPayments = result.paymentRequests?.also { repo.savePaymentRequests(it) }
                ?: _uiState.value.paymentRequests

            _uiState.value = _uiState.value.copy(
                isSyncing = false,
                catalog = currentCatalog,
                notifications = currentNotifs,
                platformConfig = updatedConfig,
                currentUser = updatedUser,
                paymentRequests = updatedPayments,
                blockedNotice = blockedMsg,
                syncStatusMessage = result.statusNote,
                snackbarMessage = if (!silent) result.statusNote else _uiState.value.snackbarMessage
            )
            updatedUser?.let { FirebaseBridge.subscribeFcmIfReady(getApplication(), it) }
        }
    }

    fun toggleFavorite(mediaId: String) {
        val next = _uiState.value.favoriteIds.toMutableSet()
        val added = if (next.contains(mediaId)) {
            next.remove(mediaId)
            false
        } else {
            next.add(mediaId)
            true
        }
        repo.saveFavoriteIds(next)
        _uiState.value = _uiState.value.copy(
            favoriteIds = next,
            snackbarMessage = if (added) "Added to Favorites" else "Removed from Favorites"
        )
    }

    fun toggleWatchlist(mediaId: String) {
        val next = _uiState.value.watchlistIds.toMutableSet()
        val added = if (next.contains(mediaId)) {
            next.remove(mediaId)
            false
        } else {
            next.add(mediaId)
            true
        }
        repo.saveWatchlistIds(next)
        _uiState.value = _uiState.value.copy(
            watchlistIds = next,
            snackbarMessage = if (added) "Saved to Watchlist" else "Removed from Watchlist"
        )
    }

    fun updateWatchProgress(mediaId: String, positionMs: Long, durationMs: Long) {
        val current = _uiState.value.watchHistory.filterNot { it.mediaId == mediaId }
        val entry = WatchHistoryEntry(
            mediaId = mediaId,
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(1L),
            watchedAt = System.currentTimeMillis()
        )
        val updated = (listOf(entry) + current).take(50)
        repo.saveWatchHistory(updated)
        _uiState.value = _uiState.value.copy(watchHistory = updated)
    }

    fun removeHistoryItem(mediaId: String) {
        val updated = _uiState.value.watchHistory.filterNot { it.mediaId == mediaId }
        repo.saveWatchHistory(updated)
        _uiState.value = _uiState.value.copy(watchHistory = updated)
    }

    fun clearWatchHistory() {
        repo.saveWatchHistory(emptyList())
        _uiState.value = _uiState.value.copy(
            watchHistory = emptyList(),
            snackbarMessage = "Watch history cleared"
        )
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun commitSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val updated = (listOf(trimmed) + _uiState.value.searchHistory.filterNot {
            it.equals(trimmed, ignoreCase = true)
        }).take(10)
        repo.saveSearchHistory(updated)
        _uiState.value = _uiState.value.copy(searchQuery = trimmed, searchHistory = updated)
    }

    fun clearSearchHistory() {
        repo.saveSearchHistory(emptyList())
        _uiState.value = _uiState.value.copy(searchHistory = emptyList())
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun selectMediaFilter(filter: String) {
        _uiState.value = _uiState.value.copy(selectedMediaFilter = filter)
    }

    fun playSong(song: MediaItem, queue: List<MediaItem> = _uiState.value.songs) {
        musicController.playSong(song, queue)
    }

    fun toggleMusicPlayPause() = musicController.togglePlayPause()

    fun seekMusic(positionMs: Long) = musicController.seekTo(positionMs)

    fun nextSong() = musicController.nextTrack()

    fun previousSong() = musicController.previousTrack()

    fun toggleShuffle() = musicController.toggleShuffle()

    fun cycleRepeat() = musicController.cycleRepeatMode()

    fun submitPaymentRequest(
        plan: SubscriptionPlan,
        gateway: PaymentGateway,
        transactionRef: String,
        proofNote: String
    ) {
        val user = _uiState.value.currentUser
        if (user == null) {
            _uiState.value = _uiState.value.copy(snackbarMessage = "Please sign in first.")
            return
        }
        val cleanRef = transactionRef.trim()
        if (cleanRef.length < 4) {
            _uiState.value = _uiState.value.copy(snackbarMessage = "Enter a valid transaction reference ID.")
            return
        }
        val config = _uiState.value.platformConfig
        val amount = when (plan) {
            SubscriptionPlan.MONTHLY -> config.monthlyPriceNpr
            SubscriptionPlan.YEARLY -> config.yearlyPriceNpr
            SubscriptionPlan.FREE -> 0
        }
        val now = System.currentTimeMillis()
        val request = PaymentRequest(
            id = "pay_${now}",
            uid = user.uid,
            userEmail = user.email,
            userName = user.displayName,
            plan = plan,
            amountNpr = amount,
            gateway = gateway,
            transactionRef = cleanRef,
            proofNote = proofNote.trim(),
            status = PaymentStatus.PENDING,
            createdAt = now,
            updatedAt = now
        )
        val updated = listOf(request) + _uiState.value.paymentRequests
        repo.savePaymentRequests(updated)
        _uiState.value = _uiState.value.copy(
            paymentRequests = updated,
            snackbarMessage = "Payment submitted via ${gateway.displayName} for verification."
        )
        viewModelScope.launch {
            FirebaseBridge.pushPaymentRequest(getApplication(), request, _uiState.value.preferences.customRtdbUrl)
        }
    }

    fun markNotificationRead(id: String) {
        repo.markNotificationsRead(setOf(id))
        val updated = _uiState.value.notifications.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
        _uiState.value = _uiState.value.copy(notifications = updated)
    }

    fun markAllNotificationsRead() {
        val allIds = _uiState.value.notifications.map { it.id }.toSet()
        repo.markNotificationsRead(allIds)
        val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
        _uiState.value = _uiState.value.copy(notifications = updated)
    }

    fun toggleDarkMode() {
        val updated = _uiState.value.preferences.copy(darkMode = !_uiState.value.preferences.darkMode)
        repo.savePreferences(updated)
        _uiState.value = _uiState.value.copy(preferences = updated)
    }

    fun setVideoQuality(quality: String) {
        val updated = _uiState.value.preferences.copy(videoQuality = quality)
        repo.savePreferences(updated)
        _uiState.value = _uiState.value.copy(preferences = updated)
    }

    fun toggleAutoplay() {
        val updated = _uiState.value.preferences.copy(autoplayNext = !_uiState.value.preferences.autoplayNext)
        repo.savePreferences(updated)
        _uiState.value = _uiState.value.copy(preferences = updated)
    }

    fun updateCustomRtdbUrl(url: String) {
        val updated = _uiState.value.preferences.copy(customRtdbUrl = url.trim())
        repo.savePreferences(updated)
        _uiState.value = _uiState.value.copy(
            preferences = updated,
            snackbarMessage = "Backend endpoint updated"
        )
        syncWithBackend(silent = false)
    }

    fun dismissSnackbar() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }

    fun clearAuthError() {
        _uiState.value = _uiState.value.copy(authError = null)
    }

    fun findMedia(mediaId: String): MediaItem? = _uiState.value.catalog.firstOrNull { it.id == mediaId }

    override fun onCleared() {
        super.onCleared()
        musicController.release()
    }
}
