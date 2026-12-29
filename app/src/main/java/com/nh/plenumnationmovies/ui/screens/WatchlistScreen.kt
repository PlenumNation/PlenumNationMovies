package com.nh.plenumnationmovies.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.model.WatchEntry
import com.nh.plenumnationmovies.navigation.Routes
import com.nh.plenumnationmovies.ui.components.EmptyState
import com.nh.plenumnationmovies.ui.components.MovieWideCard
import com.nh.plenumnationmovies.ui.components.PriorityBadge
import com.nh.plenumnationmovies.ui.components.ReviewDialog
import com.nh.plenumnationmovies.viewmodel.AppState
import com.nh.plenumnationmovies.viewmodel.MovieViewModel
import com.nh.plenumnationmovies.viewmodel.formatTotalRuntime
import com.nh.plenumnationmovies.viewmodel.watchlistMovies

@Composable
fun WatchlistScreen(
    state: AppState,
    vm: MovieViewModel,
    onOpenMovie: (Long) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val movies = watchlistMovies(state)
    val totalMinutes = movies.sumOf { it.runtime.toLong() }
    var reviewMovie by remember { mutableStateOf<Movie?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 18.dp, top = 16.dp, end = 18.dp)) {
            Text(
                text = "Watchlist",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (movies.isEmpty()) "Your queue for the next movie night"
                else "${movies.size} film${if (movies.size == 1) "" else "s"}  ·  ${formatTotalRuntime(totalMinutes)} of cinema ahead",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All saved", "Must watch", "Up next").forEachIndexed { index, label ->
                    FilterChip(
                        selected = state.watchlistFilter == index,
                        onClick = { vm.setWatchlistFilter(index) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (movies.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Bookmark,
                title = if (state.watchlistFilter == 0) "Your watchlist is empty" else "Nothing in this priority tier",
                description = if (state.watchlistFilter == 0)
                    "Bookmark films from the catalog to build a personal queue, set priorities, and rate them once watched."
                else "Switch back to all saved films or assign a priority to one of your bookmarked titles.",
                actionLabel = if (state.watchlistFilter == 0) "Browse catalog" else "Show all saved",
                onAction = if (state.watchlistFilter == 0) ({ onNavigate(Routes.DISCOVER) }) else ({ vm.setWatchlistFilter(0) }),
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(movies, key = { it.id }) { movie ->
                    val entry = state.entries[movie.id] ?: WatchEntry(movieId = movie.id)
                    Column {
                        MovieWideCard(
                            movie = movie,
                            entry = entry,
                            showRating = state.prefs.showRatings,
                            onClick = { onOpenMovie(movie.id) },
                            trailing = {
                                IconButton(onClick = { reviewMovie = movie }) {
                                    Icon(
                                        imageVector = Icons.Rounded.RateReview,
                                        contentDescription = "Rate and review",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { vm.removeEntry(movie.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove from library",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 4.dp, top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { vm.cyclePriority(movie.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "  ",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                PriorityBadge(priority = entry.priority)
                            }
                            TextButton(onClick = { vm.toggleWatched(movie.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "  Mark watched",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        if (entry.note.isNotBlank()) {
                            Text(
                                text = "Note: ${entry.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                modifier = Modifier.padding(start = 14.dp, bottom = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    reviewMovie?.let { movie ->
        ReviewDialog(
            movie = movie,
            entry = state.entries[movie.id],
            onDismiss = { reviewMovie = null },
            onSave = { rating, review ->
                vm.saveReview(movie.id, rating, review)
                reviewMovie = null
            }
        )
    }
}
