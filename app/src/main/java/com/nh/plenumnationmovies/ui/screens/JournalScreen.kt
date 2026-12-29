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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.ui.components.EmptyState
import com.nh.plenumnationmovies.ui.components.MovieWideCard
import com.nh.plenumnationmovies.ui.components.RatingBar
import com.nh.plenumnationmovies.ui.components.ReviewDialog
import com.nh.plenumnationmovies.ui.components.StatCard
import com.nh.plenumnationmovies.viewmodel.AppState
import com.nh.plenumnationmovies.viewmodel.MovieViewModel
import com.nh.plenumnationmovies.viewmodel.computeStats
import com.nh.plenumnationmovies.viewmodel.formatTotalRuntime
import com.nh.plenumnationmovies.viewmodel.journalMovies
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
    state: AppState,
    vm: MovieViewModel,
    onOpenMovie: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val movies = journalMovies(state)
    val stats = computeStats(state)
    var reviewMovie by remember { mutableStateOf<Movie?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 18.dp, top = 16.dp, end = 18.dp)) {
            Text(
                text = "Journal",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Your watched films, ratings, and notes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "Films watched",
                    value = stats.watched.toString(),
                    icon = Icons.Rounded.Visibility,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Reviews",
                    value = stats.reviews.toString(),
                    icon = Icons.Rounded.RateReview,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "Time in cinema",
                    value = formatTotalRuntime(stats.totalMinutes),
                    icon = Icons.Rounded.CalendarToday,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Average rating",
                    value = if (stats.avgPersonalRating == 0.0) "—"
                    else String.format(Locale.US, "%.1f", stats.avgPersonalRating),
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All watched", "With reviews", "4★ and up").forEachIndexed { index, label ->
                    FilterChip(
                        selected = state.journalFilter == index,
                        onClick = { vm.setJournalFilter(index) },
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
                icon = Icons.Rounded.RateReview,
                title = if (state.entries.values.none { it.watched }) "No watch history yet" else "No entries in this view",
                description = if (state.entries.values.none { it.watched })
                    "Mark a film as watched to start logging ratings and reviews in your personal cinema journal."
                else "Try a different filter to see more of your watched films.",
                actionLabel = if (state.entries.values.none { it.watched }) "Load sample collection" else "Show all watched",
                onAction = if (state.entries.values.none { it.watched }) {
                    { vm.seedDemoData() }
                } else {
                    { vm.setJournalFilter(0) }
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(movies, key = { it.id }) { movie ->
                    val entry = state.entries[movie.id]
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
                                        contentDescription = "Edit review",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        )
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RatingBar(rating = entry?.personalRating ?: 0)
                                val dateText = entry?.watchedDate?.takeIf { it > 0L }?.let {
                                    try {
                                        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(it))
                                    } catch (_: Exception) {
                                        ""
                                    }
                                } ?: ""
                                if (dateText.isNotBlank()) {
                                    Text(
                                        text = dateText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (entry?.review?.isNotBlank() == true) {
                                Text(
                                    text = entry.review,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            } else {
                                TextButton(onClick = { reviewMovie = movie }) {
                                    Text("Write a review")
                                }
                            }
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
