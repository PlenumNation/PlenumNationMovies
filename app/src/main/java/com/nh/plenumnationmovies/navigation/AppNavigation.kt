package com.nh.plenumnationmovies.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nh.plenumnationmovies.ui.screens.DiscoverScreen
import com.nh.plenumnationmovies.ui.screens.HomeScreen
import com.nh.plenumnationmovies.ui.screens.JournalScreen
import com.nh.plenumnationmovies.ui.screens.MovieDetailScreen
import com.nh.plenumnationmovies.ui.screens.SettingsScreen
import com.nh.plenumnationmovies.ui.screens.WatchlistScreen
import com.nh.plenumnationmovies.viewmodel.AppState
import com.nh.plenumnationmovies.viewmodel.MovieViewModel

private data class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val TOP_DESTINATIONS = listOf(
    TopDestination(Routes.HOME, "Home", Icons.Rounded.Home),
    TopDestination(Routes.DISCOVER, "Discover", Icons.Rounded.Movie),
    TopDestination(Routes.WATCHLIST, "Watchlist", Icons.Rounded.Bookmark),
    TopDestination(Routes.JOURNAL, "Journal", Icons.Rounded.RateReview),
    TopDestination(Routes.SETTINGS, "Settings", Icons.Rounded.Settings)
)

@Composable
fun PlenumApp(
    vm: MovieViewModel,
    state: AppState
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.message.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val currentRoute by navController.currentBackStackEntryAsState()
    val route = currentRoute?.destination?.route
    val showBottomBar = TOP_DESTINATIONS.any { it.route == route }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TOP_DESTINATIONS.forEach { destination ->
                        val selected = route == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(destination.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    state = state,
                    vm = vm,
                    onOpenMovie = { navController.navigate(Routes.detail(it)) },
                    onNavigate = { target -> navController.navigate(target) }
                )
            }
            composable(Routes.DISCOVER) {
                DiscoverScreen(
                    state = state,
                    vm = vm,
                    onOpenMovie = { navController.navigate(Routes.detail(it)) }
                )
            }
            composable(Routes.WATCHLIST) {
                WatchlistScreen(
                    state = state,
                    vm = vm,
                    onOpenMovie = { navController.navigate(Routes.detail(it)) },
                    onNavigate = { target -> navController.navigate(target) }
                )
            }
            composable(Routes.JOURNAL) {
                JournalScreen(
                    state = state,
                    vm = vm,
                    onOpenMovie = { navController.navigate(Routes.detail(it)) }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(state = state, vm = vm)
            }
            composable(
                route = Routes.DETAIL_ROUTE,
                arguments = listOf(
                    navArgument(Routes.ARG_MOVIE_ID) { type = NavType.LongType }
                )
            ) { entry ->
                val movieId = entry.arguments?.getLong(Routes.ARG_MOVIE_ID) ?: 0L
                MovieDetailScreen(
                    movieId = movieId,
                    state = state,
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onOpenMovie = { navController.navigate(Routes.detail(it)) }
                )
            }
        }
    }
}
