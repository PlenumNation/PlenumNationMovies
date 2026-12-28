package com.plenumnation.wala.admin.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.plenumnation.wala.admin.ui.screens.AdminAdMobScreen
import com.plenumnation.wala.admin.ui.screens.AdminAnalyticsSettingsScreen
import com.plenumnation.wala.admin.ui.screens.AdminDashboardScreen
import com.plenumnation.wala.admin.ui.screens.AdminLoginScreen
import com.plenumnation.wala.admin.ui.screens.AdminMediaManagementScreen
import com.plenumnation.wala.admin.ui.screens.AdminNotificationsScreen
import com.plenumnation.wala.admin.ui.screens.AdminPaymentsScreen
import com.plenumnation.wala.admin.ui.screens.AdminSplashScreen
import com.plenumnation.wala.admin.ui.screens.AdminUsersScreen
import com.plenumnation.wala.admin.ui.screens.AdminYoutubeManagementScreen
import com.plenumnation.wala.admin.ui.theme.LocalAdminPalette
import com.plenumnation.wala.admin.ui.theme.PlenumAdminTheme
import com.plenumnation.wala.admin.viewmodel.PlenumAdminViewModel

object AdminRoutes {
    const val SPLASH = "admin_splash"
    const val LOGIN = "admin_login"
    const val DASHBOARD = "admin_dashboard"
    const val SONGS = "admin_songs"
    const val VIDEOS = "admin_videos"
    const val YOUTUBE = "admin_youtube"
    const val USERS = "admin_users"
    const val PAYMENTS = "admin_payments"
    const val ADMOB = "admin_admob"
    const val NOTIFICATIONS = "admin_notifications"
    const val ANALYTICS_SETTINGS = "admin_analytics_settings"
}

@Composable
fun PlenumAdminApp(viewModel: PlenumAdminViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    PlenumAdminTheme(darkTheme = uiState.darkMode) {
        val palette = LocalAdminPalette.current
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(uiState.snackbarMessage) {
            val msg = uiState.snackbarMessage
            if (!msg.isNullOrBlank()) {
                snackbarHostState.showSnackbar(msg)
                viewModel.dismissSnackbar()
            }
        }

        Scaffold(
            containerColor = palette.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AdminRoutes.SPLASH
                ) {
                    composable(AdminRoutes.SPLASH) {
                        AdminSplashScreen(
                            onFinished = {
                                val next = if (uiState.session != null) AdminRoutes.DASHBOARD else AdminRoutes.LOGIN
                                navController.navigate(next) {
                                    popUpTo(AdminRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(AdminRoutes.LOGIN) {
                        AdminLoginScreen(
                            isLoading = uiState.isLoading,
                            authError = uiState.authError,
                            onSignIn = { email, pass ->
                                viewModel.signIn(email, pass) {
                                    navController.navigate(AdminRoutes.DASHBOARD) {
                                        popUpTo(AdminRoutes.LOGIN) { inclusive = true }
                                    }
                                }
                            },
                            onClearError = viewModel::clearAuthError
                        )
                    }

                    composable(AdminRoutes.DASHBOARD) {
                        AdminDashboardScreen(
                            uiState = uiState,
                            onSelectHeroRange = viewModel::setHeroRange,
                            onSelectChartRange = viewModel::setChartRange,
                            onSync = { viewModel.syncWithBackend(silent = false) },
                            onOpenSongs = { navController.navigate(AdminRoutes.SONGS) },
                            onOpenVideos = { navController.navigate(AdminRoutes.VIDEOS) },
                            onOpenYoutube = { navController.navigate(AdminRoutes.YOUTUBE) },
                            onOpenUsers = { navController.navigate(AdminRoutes.USERS) },
                            onOpenPayments = { navController.navigate(AdminRoutes.PAYMENTS) },
                            onOpenAdMob = { navController.navigate(AdminRoutes.ADMOB) },
                            onOpenNotifications = { navController.navigate(AdminRoutes.NOTIFICATIONS) },
                            onOpenAnalyticsSettings = { navController.navigate(AdminRoutes.ANALYTICS_SETTINGS) },
                            onSignOut = {
                                viewModel.signOut()
                                navController.navigate(AdminRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(AdminRoutes.SONGS) {
                        AdminMediaManagementScreen(
                            songsOnly = true,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveMedia = viewModel::saveMediaItem,
                            onDeleteMedia = viewModel::deleteMediaItem,
                            onTogglePublished = viewModel::toggleMediaPublished
                        )
                    }

                    composable(AdminRoutes.VIDEOS) {
                        AdminMediaManagementScreen(
                            songsOnly = false,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveMedia = viewModel::saveMediaItem,
                            onDeleteMedia = viewModel::deleteMediaItem,
                            onTogglePublished = viewModel::toggleMediaPublished
                        )
                    }

                    composable(AdminRoutes.YOUTUBE) {
                        AdminYoutubeManagementScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onAddOrUpdateYoutube = viewModel::addYoutubeEntry,
                            onDeleteMedia = viewModel::deleteMediaItem
                        )
                    }

                    composable(AdminRoutes.USERS) {
                        AdminUsersScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onToggleBlocked = viewModel::toggleUserBlocked,
                            onSetPlan = viewModel::setUserPremiumPlan
                        )
                    }

                    composable(AdminRoutes.PAYMENTS) {
                        AdminPaymentsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onApprove = viewModel::approvePaymentRequest,
                            onReject = viewModel::rejectPaymentRequest,
                            onSaveConfig = viewModel::savePlatformConfig
                        )
                    }

                    composable(AdminRoutes.ADMOB) {
                        AdminAdMobScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveConfig = viewModel::savePlatformConfig
                        )
                    }

                    composable(AdminRoutes.NOTIFICATIONS) {
                        AdminNotificationsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSendNotification = viewModel::sendNotification,
                            onDeleteNotification = viewModel::deleteNotification
                        )
                    }

                    composable(AdminRoutes.ANALYTICS_SETTINGS) {
                        AdminAnalyticsSettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveConfig = viewModel::savePlatformConfig,
                            onToggleTheme = viewModel::toggleDarkMode,
                            onUpdateRtdbUrl = viewModel::updateCustomRtdbUrl,
                            onSyncNow = { viewModel.syncWithBackend(silent = false) },
                            onSignOut = {
                                viewModel.signOut()
                                navController.navigate(AdminRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
