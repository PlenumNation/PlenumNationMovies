package com.nh.plenumnationmovies.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nh.plenumnationmovies.navigation.Routes
import com.nh.plenumnationmovies.ui.components.AddMovieDialog
import com.nh.plenumnationmovies.ui.components.MovieGridCard
import com.nh.plenumnationmovies.ui.components.MovieWideCard
import com.nh.plenumnationmovies.ui.components.PosterArt
import com.nh.plenumnationmovies.ui.components.SectionHeader
import com.nh.plenumnationmovies.ui.components.StatCard
import com.nh.plenumnationmovies.viewmodel.AppState
import com.nh.plenumnationmovies.viewmodel.MovieViewModel
import com.nh.plenumnationmovies.viewmodel.computeStats
import com.nh.plenumnationmovies.viewmodel.formatTotalRuntime
import java.util.Locale

@Composable
fun HomeScreen(
    state: AppState,
    vm: MovieViewModel,
    onOpenMovie: (Long) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val stats = computeStats(state)
    val spotlight = state.movies.filter { it.featured }.maxByOrNull { it.rating }
        ?: state.movies.maxByOrNull { it.rating }
    val picks = state.movies
        .filter { state.entries[it.id]?.watched != true }
        .sortedByDescending { it.rating }
        .take(8)
    val recentReviews = state.movies
        .filter { state.entries[it.id]?.review?.isNotBlank() == true }
        .sortedByDescending { state.entries[it.id]?.watchedDate ?: 0L }
        .take(3)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PLENUM NATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Movies",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your curated cinema companion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = { onNavigate(Routes.DISCOVER) }) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search catalog",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onNavigate(Routes.SETTINGS) }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (spotlight != null) {
            item {
                val accent = Color(spotlight.accentArgb)
                Card(
                    onClick = { onOpenMovie(spotlight.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accent.copy(alpha = 0.34f),
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PosterArt(
                                movie = spotlight,
                                modifier = Modifier.width(104.dp),
                                showRating = false,
                                compact = true
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SPOTLIGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = spotlight.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = spotlight.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f", spotlight.rating),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                    Text(
                                        text = "  ·  ${spotlight.year}  ·  ${spotlight.genres.firstOrNull() ?: "Film"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onOpenMovie(spotlight.id) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("Explore film", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "Watched",
                    value = stats.watched.toString(),
                    icon = Icons.Rounded.Visibility,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Watchlist",
                    value = stats.watchlist.toString(),
                    icon = Icons.Rounded.Bookmark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "Hours watched",
                    value = formatTotalRuntime(stats.totalMinutes),
                    icon = Icons.Rounded.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Your avg rating",
                    value = if (stats.avgPersonalRating == 0.0) "—" else String.format(Locale.US, "%.1f", stats.avgPersonalRating),
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (stats.watched == 0 && stats.watchlist == 0) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Make this cinema yours",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Load a sample watch history and watchlist to explore ratings, reviews, and statistics — or start from a blank slate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.seedDemoData() }) {
                                Text("Load sample collection")
                            }
                            OutlinedButton(onClick = { onNavigate(Routes.DISCOVER) }) {
                                Text("Browse")
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Tonight's picks",
                subtitle = "Highly rated films you haven't watched yet",
                actionLabel = "See all",
                onAction = { onNavigate(Routes.DISCOVER) }
            )
        }
        item {
            if (picks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "You've watched every film in the catalog. Add a custom title to keep going.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(picks, key = { it.id }) { movie ->
                        MovieGridCard(
                            movie = movie,
                            entry = state.entries[movie.id],
                            showRating = state.prefs.showRatings,
                            onClick = { onOpenMovie(movie.id) },
                            onWatchlistClick = { vm.toggleWatchlist(movie.id) },
                            modifier = Modifier.width(158.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Quick actions",
                subtitle = "Everything one tap away"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(
                    label = "Add movie",
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.weight(1f),
                    onClick = { showAddDialog = true }
                )
                QuickAction(
                    label = "Surprise me",
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val candidates = picks.ifEmpty { state.movies }
                        candidates.randomOrNull()?.let { onOpenMovie(it.id) }
                    }
                )
                QuickAction(
                    label = "Watchlist",
                    icon = Icons.Rounded.Movie,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Routes.WATCHLIST) }
                )
            }
        }

        if (recentReviews.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "From your journal",
                    subtitle = "Your latest reviews",
                    actionLabel = "Open journal",
                    onAction = { onNavigate(Routes.JOURNAL) }
                )
            }
            items(recentReviews, key = { it.id }) { movie ->
                val entry = state.entries[movie.id]
                MovieWideCard(
                    movie = movie,
                    entry = entry,
                    showRating = state.prefs.showRatings,
                    onClick = { onOpenMovie(movie.id) }
                )
                if (entry != null && entry.review.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RateReview,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "  \"${entry.review}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMovieDialog(
            onDismiss = { showAddDialog = false },
            onSubmit = { title, year, runtime, director, genre, tagline, synopsis ->
                val error = vm.addCustomMovie(title, year, runtime, director, genre, tagline, synopsis)
                if (error == null) showAddDialog = false
                error
            }
        )
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
