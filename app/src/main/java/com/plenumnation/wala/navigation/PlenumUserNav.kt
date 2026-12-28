package com.plenumnation.wala.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.plenumnation.wala.model.MediaType
import com.plenumnation.wala.player.YoutubeUrlHelper
import com.plenumnation.wala.ui.components.BlockedUserGateScreen
import com.plenumnation.wala.ui.components.PersistentMiniMusicBar
import com.plenumnation.wala.ui.components.PlenumWordmark
import com.plenumnation.wala.ui.screens.AuthScreen
import com.plenumnation.wala.ui.screens.FavoritesWatchlistScreen
import com.plenumnation.wala.ui.screens.HomeScreen
import com.plenumnation.wala.ui.screens.MediaDetailsScreen
import com.plenumnation.wala.ui.screens.MoviesCatalogScreen
import com.plenumnation.wala.ui.screens.MusicCatalogScreen
import com.plenumnation.wala.ui.screens.MusicPlayerScreen
import com.plenumnation.wala.ui.screens.NotificationsScreen
import com.plenumnation.wala.ui.screens.OnboardingScreen
import com.plenumnation.wala.ui.screens.PremiumMembershipScreen
import com.plenumnation.wala.ui.screens.ProfileSettingsScreen
import com.plenumnation.wala.ui.screens.SearchScreen
import com.plenumnation.wala.ui.screens.SplashScreen
import com.plenumnation.wala.ui.screens.VideoPlayerScreen
import com.plenumnation.wala.ui.screens.WatchHistoryScreen
import com.plenumnation.wala.ui.theme.LocalPlenumPalette
import com.plenumnation.wala.ui.theme.PlenumNationTheme
import com.plenumnation.wala.viewmodel.PlenumUserViewModel
import kotlinx.coroutines.launch

object UserRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
    const val HOME = "home"
    const val MOVIES = "movies"
    const val MUSIC = "music"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val DETAILS = "details/{mediaId}"
    const val VIDEO_PLAYER = "video_player/{mediaId}"
    const val MUSIC_PLAYER = "music_player"
    const val FAVORITES = "favorites"
    const val HISTORY = "history"
    const val PREMIUM = "premium"
    const val NOTIFICATIONS = "notifications"

    fun details(id: String) = "details/$id"
    fun videoPlayer(id: String) = "video_player/$id"
}

@Composable
fun PlenumUserApp(viewModel: PlenumUserViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    PlenumNationTheme(darkTheme = uiState.preferences.darkMode) {
        val palette = LocalPlenumPalette.current
        val navController = rememberNavController()
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(uiState.snackbarMessage) {
            val msg = uiState.snackbarMessage
            if (!msg.isNullOrBlank()) {
                snackbarHostState.showSnackbar(msg)
                viewModel.dismissSnackbar()
            }
        }

        if (uiState.blockedNotice != null && uiState.currentUser?.isBlocked == true) {
            BlockedUserGateScreen(
                reason = uiState.blockedNotice ?: "Your account is currently suspended.",
                onRetrySync = { viewModel.syncWithBackend(silent = false) },
                onSignOut = {
                    viewModel.signOut()
                    navController.navigate(UserRoutes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
            return@PlenumNationTheme
        }

        val navBackStack by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStack?.destination?.route
        val showBottomChrome = currentRoute in setOf(
            UserRoutes.HOME,
            UserRoutes.MOVIES,
            UserRoutes.MUSIC,
            UserRoutes.PROFILE
        )

        val openMediaPlayback: (com.plenumnation.wala.model.MediaItem) -> Unit = { media ->
            if (media.type == MediaType.SONG) {
                viewModel.playSong(media)
                navController.navigate(UserRoutes.MUSIC_PLAYER)
            } else {
                navController.navigate(UserRoutes.videoPlayer(media.id))
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = showBottomChrome,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = palette.surface,
                    drawerContentColor = palette.textPrimary
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PlenumWordmark(badgeSize = 34.dp, fontSizeSp = 19)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.currentUser?.email ?: "Plenum Nation Platform",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    HorizontalDivider(color = palette.border)
                    Spacer(modifier = Modifier.height(8.dp))

                    val navigateDrawer: (String) -> Unit = { route ->
                        scope.launch { drawerState.close() }
                        navController.navigate(route) { launchSingleTop = true }
                    }

                    NavigationDrawerItem(
                        label = { Text("Home") },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        selected = currentRoute == UserRoutes.HOME,
                        onClick = { navigateDrawer(UserRoutes.HOME) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Movies & Videos") },
                        icon = { Icon(Icons.Rounded.Movie, contentDescription = null) },
                        selected = currentRoute == UserRoutes.MOVIES,
                        onClick = {
                            viewModel.selectMediaFilter("All")
                            navigateDrawer(UserRoutes.MOVIES)
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("Music & Songs") },
                        icon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
                        selected = currentRoute == UserRoutes.MUSIC,
                        onClick = { navigateDrawer(UserRoutes.MUSIC) }
                    )
                    NavigationDrawerItem(
                        label = { Text("YouTube Integration") },
                        icon = { Icon(Icons.Rounded.OndemandVideo, contentDescription = null) },
                        selected = false,
                        onClick = {
                            viewModel.selectMediaFilter("YouTube")
                            navigateDrawer(UserRoutes.MOVIES)
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("Search & Categories") },
                        icon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        selected = currentRoute == UserRoutes.SEARCH,
                        onClick = { navigateDrawer(UserRoutes.SEARCH) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Favorites & Watchlist") },
                        icon = { Icon(Icons.Rounded.Favorite, contentDescription = null) },
                        selected = currentRoute == UserRoutes.FAVORITES,
                        onClick = { navigateDrawer(UserRoutes.FAVORITES) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Watch History") },
                        icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                        selected = currentRoute == UserRoutes.HISTORY,
                        onClick = { navigateDrawer(UserRoutes.HISTORY) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Premium Membership") },
                        icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = palette.accentGold) },
                        selected = currentRoute == UserRoutes.PREMIUM,
                        onClick = { navigateDrawer(UserRoutes.PREMIUM) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Notifications") },
                        icon = { Icon(Icons.Rounded.Notifications, contentDescription = null) },
                        selected = currentRoute == UserRoutes.NOTIFICATIONS,
                        onClick = { navigateDrawer(UserRoutes.NOTIFICATIONS) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Settings") },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        selected = currentRoute == UserRoutes.PROFILE,
                        onClick = { navigateDrawer(UserRoutes.PROFILE) }
                    )
                }
            }
        ) {
            Scaffold(
                containerColor = palette.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomChrome) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.background)
                                .navigationBarsPadding()
                        ) {
                            val activeSong = uiState.musicState.currentSong
                            if (activeSong != null) {
                                PersistentMiniMusicBar(
                                    song = activeSong,
                                    isPlaying = uiState.musicState.isPlaying,
                                    positionMs = uiState.musicState.positionMs,
                                    durationMs = uiState.musicState.durationMs,
                                    onTogglePlay = { viewModel.toggleMusicPlayPause() },
                                    onPrevious = { viewModel.previousSong() },
                                    onNext = { viewModel.nextSong() },
                                    onOpenPlayer = { navController.navigate(UserRoutes.MUSIC_PLAYER) }
                                )
                            }
                            NavigationBar(
                                containerColor = palette.surface,
                                contentColor = palette.textPrimary
                            ) {
                                val navItems = listOf(
                                    Triple(UserRoutes.HOME, "Home", Icons.Rounded.Home),
                                    Triple(UserRoutes.MOVIES, "Movies", Icons.Rounded.Movie),
                                    Triple(UserRoutes.MUSIC, "Music", Icons.Rounded.MusicNote),
                                    Triple(UserRoutes.PROFILE, "Profile", Icons.Rounded.Person)
                                )
                                navItems.forEach { (route, label, icon) ->
                                    val selected = currentRoute == route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(route) {
                                                popUpTo(UserRoutes.HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = {
                                            Text(
                                                text = label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = palette.accentPurple,
                                            selectedTextColor = palette.accentPurple,
                                            unselectedIconColor = palette.textMuted,
                                            unselectedTextColor = palette.textMuted,
                                            indicatorColor = palette.accentPurple.copy(alpha = 0.16f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.background)
                        .statusBarsPadding()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = UserRoutes.SPLASH
                    ) {
                        composable(UserRoutes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    val dest = when {
                                        !uiState.preferences.onboardingDone -> UserRoutes.ONBOARDING
                                        uiState.currentUser == null -> UserRoutes.AUTH
                                        else -> UserRoutes.HOME
                                    }
                                    navController.navigate(dest) {
                                        popUpTo(UserRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(UserRoutes.ONBOARDING) {
                            OnboardingScreen(
                                onFinish = {
                                    viewModel.completeOnboarding()
                                    val next = if (uiState.currentUser == null) UserRoutes.AUTH else UserRoutes.HOME
                                    navController.navigate(next) {
                                        popUpTo(UserRoutes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(UserRoutes.AUTH) {
                            AuthScreen(
                                savedEmail = uiState.preferences.savedEmail,
                                initialRememberMe = uiState.preferences.rememberMe,
                                isLoading = uiState.isLoading,
                                authError = uiState.authError,
                                onSignIn = { email, pass, rem ->
                                    viewModel.signIn(email, pass, rem) {
                                        navController.navigate(UserRoutes.HOME) {
                                            popUpTo(UserRoutes.AUTH) { inclusive = true }
                                        }
                                    }
                                },
                                onRegister = { name, email, pass, confirm ->
                                    viewModel.register(name, email, pass, confirm) {
                                        navController.navigate(UserRoutes.HOME) {
                                            popUpTo(UserRoutes.AUTH) { inclusive = true }
                                        }
                                    }
                                },
                                onDemoContinue = {
                                    viewModel.continueAsDemoUser {
                                        navController.navigate(UserRoutes.HOME) {
                                            popUpTo(UserRoutes.AUTH) { inclusive = true }
                                        }
                                    }
                                },
                                onResetPassword = { email, newPass ->
                                    viewModel.resetPassword(email, newPass)
                                },
                                onClearError = { viewModel.clearAuthError() }
                            )
                        }

                        composable(UserRoutes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenSearch = { navController.navigate(UserRoutes.SEARCH) },
                                onOpenNotifications = { navController.navigate(UserRoutes.NOTIFICATIONS) },
                                onOpenMediaDetails = { item ->
                                    if (item.type == MediaType.SONG) {
                                        viewModel.playSong(item)
                                        navController.navigate(UserRoutes.MUSIC_PLAYER)
                                    } else {
                                        navController.navigate(UserRoutes.details(item.id))
                                    }
                                },
                                onWatchNow = openMediaPlayback,
                                onSeeAllMovies = { target ->
                                    when (target) {
                                        "History" -> navController.navigate(UserRoutes.HISTORY)
                                        "Trending", "Popular", "YouTube", "All" -> {
                                            viewModel.selectMediaFilter(target)
                                            viewModel.selectCategory("All")
                                            navController.navigate(UserRoutes.MOVIES) { launchSingleTop = true }
                                        }
                                        else -> {
                                            viewModel.selectMediaFilter("All")
                                            viewModel.selectCategory(target)
                                            navController.navigate(UserRoutes.MOVIES) { launchSingleTop = true }
                                        }
                                    }
                                },
                                onOpenMusicTab = {
                                    navController.navigate(UserRoutes.MUSIC) { launchSingleTop = true }
                                },
                                onPlaySong = { song ->
                                    viewModel.playSong(song)
                                    navController.navigate(UserRoutes.MUSIC_PLAYER)
                                },
                                onOpenPremium = { navController.navigate(UserRoutes.PREMIUM) },
                                onSync = { viewModel.syncWithBackend(silent = false) }
                            )
                        }

                        composable(UserRoutes.MOVIES) {
                            MoviesCatalogScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectFilter = viewModel::selectMediaFilter,
                                onOpenDetails = { navController.navigate(UserRoutes.details(it.id)) }
                            )
                        }

                        composable(UserRoutes.MUSIC) {
                            MusicCatalogScreen(
                                uiState = uiState,
                                onPlaySong = { song, q -> viewModel.playSong(song, q) },
                                onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenFullPlayer = { navController.navigate(UserRoutes.MUSIC_PLAYER) }
                            )
                        }

                        composable(UserRoutes.PROFILE) {
                            ProfileSettingsScreen(
                                uiState = uiState,
                                onOpenFavorites = { navController.navigate(UserRoutes.FAVORITES) },
                                onOpenHistory = { navController.navigate(UserRoutes.HISTORY) },
                                onOpenNotifications = { navController.navigate(UserRoutes.NOTIFICATIONS) },
                                onOpenPremium = { navController.navigate(UserRoutes.PREMIUM) },
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onSetQuality = viewModel::setVideoQuality,
                                onToggleAutoplay = viewModel::toggleAutoplay,
                                onUpdateRtdbUrl = viewModel::updateCustomRtdbUrl,
                                onSyncNow = { viewModel.syncWithBackend(silent = false) },
                                onSignOut = {
                                    viewModel.signOut()
                                    navController.navigate(UserRoutes.AUTH) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(UserRoutes.SEARCH) {
                            SearchScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onCommitQuery = viewModel::commitSearchQuery,
                                onClearHistory = viewModel::clearSearchHistory,
                                onBack = { navController.popBackStack() },
                                onOpenDetails = { navController.navigate(UserRoutes.details(it.id)) },
                                onPlaySong = { song ->
                                    viewModel.playSong(song)
                                    navController.navigate(UserRoutes.MUSIC_PLAYER)
                                }
                            )
                        }

                        composable(
                            route = UserRoutes.DETAILS,
                            arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("mediaId").orEmpty()
                            val media = viewModel.findMedia(id)
                            if (media != null) {
                                val related = uiState.catalog.filter {
                                    it.id != media.id && it.type != MediaType.SONG &&
                                        (it.category == media.category || it.type == media.type)
                                }.take(8)
                                MediaDetailsScreen(
                                    media = media,
                                    relatedItems = related,
                                    isFavorite = uiState.favoriteIds.contains(media.id),
                                    isWatchlisted = uiState.watchlistIds.contains(media.id),
                                    userIsPremium = uiState.currentUser?.isPremium == true,
                                    onBack = { navController.popBackStack() },
                                    onWatchNow = openMediaPlayback,
                                    onWatchYoutubeExternal = { ytId ->
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(YoutubeUrlHelper.watchUrl(ytId))))
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(media.id) },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(media.id) },
                                    onUpgradePremium = { navController.navigate(UserRoutes.PREMIUM) },
                                    onOpenRelated = { rel ->
                                        navController.navigate(UserRoutes.details(rel.id))
                                    }
                                )
                            }
                        }

                        composable(
                            route = UserRoutes.VIDEO_PLAYER,
                            arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("mediaId").orEmpty()
                            val media = viewModel.findMedia(id)
                            if (media != null) {
                                val resumePos = uiState.watchHistory.firstOrNull { it.mediaId == id }?.positionMs ?: 0L
                                VideoPlayerScreen(
                                    media = media,
                                    initialPositionMs = resumePos,
                                    preferredQuality = uiState.preferences.videoQuality,
                                    onSaveProgress = { pos, dur -> viewModel.updateWatchProgress(media.id, pos, dur) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(UserRoutes.MUSIC_PLAYER) {
                            MusicPlayerScreen(
                                musicState = uiState.musicState,
                                favoriteIds = uiState.favoriteIds,
                                onBack = { navController.popBackStack() },
                                onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                onSeek = viewModel::seekMusic,
                                onNext = viewModel::nextSong,
                                onPrevious = viewModel::previousSong,
                                onToggleShuffle = viewModel::toggleShuffle,
                                onCycleRepeat = viewModel::cycleRepeat,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onPlayQueueItem = { item -> viewModel.playSong(item, uiState.musicState.queue) }
                            )
                        }

                        composable(UserRoutes.FAVORITES) {
                            FavoritesWatchlistScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenMedia = { item ->
                                    if (item.type == MediaType.SONG) {
                                        viewModel.playSong(item)
                                        navController.navigate(UserRoutes.MUSIC_PLAYER)
                                    } else {
                                        navController.navigate(UserRoutes.details(item.id))
                                    }
                                },
                                onRemoveFavorite = viewModel::toggleFavorite,
                                onRemoveWatchlist = viewModel::toggleWatchlist
                            )
                        }

                        composable(UserRoutes.HISTORY) {
                            WatchHistoryScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenMedia = openMediaPlayback,
                                onRemoveItem = viewModel::removeHistoryItem,
                                onClearAll = viewModel::clearWatchHistory
                            )
                        }

                        composable(UserRoutes.PREMIUM) {
                            PremiumMembershipScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSubmitPayment = viewModel::submitPaymentRequest
                            )
                        }

                        composable(UserRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onMarkRead = viewModel::markNotificationRead,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onOpenLinkedMedia = { item ->
                                    if (item.type == MediaType.SONG) {
                                        viewModel.playSong(item)
                                        navController.navigate(UserRoutes.MUSIC_PLAYER)
                                    } else {
                                        navController.navigate(UserRoutes.details(item.id))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
