package com.nh.plenumnationmovies.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Note
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nh.plenumnationmovies.ui.components.EmptyState
import com.nh.plenumnationmovies.ui.components.GenreChip
import com.nh.plenumnationmovies.ui.components.MovieGridCard
import com.nh.plenumnationmovies.ui.components.NoteDialog
import com.nh.plenumnationmovies.ui.components.PosterArt
import com.nh.plenumnationmovies.ui.components.RatingBar
import com.nh.plenumnationmovies.ui.components.ReviewDialog
import com.nh.plenumnationmovies.ui.components.SectionHeader
import com.nh.plenumnationmovies.viewmodel.AppState
import com.nh.plenumnationmovies.viewmodel.MovieViewModel
import com.nh.plenumnationmovies.viewmodel.formatRuntime
import java.util.Locale

@Composable
fun MovieDetailScreen(
    movieId: Long,
    state: AppState,
    vm: MovieViewModel,
    onBack: () -> Unit,
    onOpenMovie: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val movie = vm.getMovie(movieId)
    val context = LocalContext.current
    var showReviewDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }

    if (movie == null) {
        EmptyState(
            icon = Icons.Rounded.ArrowBack,
            title = "Film not found",
            description = "This title is no longer in your catalog.",
            actionLabel = "Go back",
            onAction = onBack,
            modifier = modifier
        )
        return
    }

    val entry = state.entries[movie.id]
    val saved = entry?.watchlist == true && entry.watched != true
    val watched = entry?.watched == true
    val accent = Color(movie.accentArgb)
    val similar = state.movies
        .filter { it.id != movie.id && it.genres.any { g -> movie.genres.contains(g) } }
        .sortedByDescending { it.rating }
        .take(10)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accent.copy(alpha = 0.42f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 22.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                val summary = "${movie.title} (${movie.year}) — ${movie.director}\n" +
                                    "Rating: ${String.format(Locale.US, "%.1f", movie.rating)}/10 · ${formatRuntime(movie.runtime)}\n" +
                                    movie.synopsis
                                val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clip?.primaryClip = ClipData.newPlainText("Plenum Nation Movies", summary)
                                vm.notify("Film details copied to clipboard")
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Copy film details",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { vm.toggleWatchlist(movie.id) }) {
                                Icon(
                                    imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (saved) "Remove from watchlist" else "Add to watchlist",
                                    tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PosterArt(
                            movie = movie,
                            modifier = Modifier.width(132.dp),
                            showRating = false,
                            compact = true
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = movie.tagline,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = movie.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (movie.rating > 0.0) String.format(Locale.US, "%.1f", movie.rating) else "Unrated",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                                Text(
                                    text = "   ${movie.year}  ·  ${formatRuntime(movie.runtime)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                movie.genres.forEach { genre ->
                                    GenreChip(label = genre, selected = false, onClick = {})
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { vm.toggleWatched(movie.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (watched) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (watched) "  Watched" else "  Mark watched",
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = { showReviewDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (entry?.review?.isNotBlank() == true) "  Edit review" else "  Review",
                            maxLines = 1
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { vm.toggleWatchlist(movie.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(text = if (saved) "  In watchlist" else "  Save", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showNoteDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Note, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(text = "  Note", maxLines = 1)
                    }
                }
            }
        }

        item {
            SectionHeader(title = "The story", modifier = Modifier.padding(horizontal = 18.dp))
        }
        item {
            Text(
                text = movie.synopsis,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailRow(Icons.Rounded.Person, "Director", movie.director)
                    DetailRow(Icons.Rounded.Timer, "Runtime", formatRuntime(movie.runtime))
                    DetailRow(Icons.Rounded.Language, "Origin", "${movie.country} · ${movie.language}")
                    if (movie.cast.isNotEmpty()) {
                        DetailRow(Icons.Rounded.Star, "Cast", movie.cast.joinToString(", "))
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Your library",
                subtitle = "Personal rating, review, and notes",
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RatingBar(rating = entry?.personalRating ?: 0)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if ((entry?.personalRating ?: 0) == 0) "Not rated yet" else "${entry?.personalRating}/5 stars",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (entry?.review?.isNotBlank() == true) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = entry.review,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "No review yet. Tap Review to record your thoughts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (entry?.note?.isNotBlank() == true) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Note,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "  ${entry.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { showReviewDialog = true }) {
                            Text(if (entry?.review?.isNotBlank() == true) "Edit review" else "Write review")
                        }
                        if (entry != null) {
                            TextButton(onClick = { vm.removeEntry(movie.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("  Clear entry")
                            }
                        }
                    }
                }
            }
        }

        if (similar.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "More like this",
                    subtitle = "Shared genres and high ratings",
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp)
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, vertical = 4.dp)
                ) {
                    items(similar, key = { it.id }) { item ->
                        MovieGridCard(
                            movie = item,
                            entry = state.entries[item.id],
                            showRating = state.prefs.showRatings,
                            onClick = { onOpenMovie(item.id) },
                            onWatchlistClick = { vm.toggleWatchlist(item.id) },
                            modifier = Modifier.width(152.dp)
                        )
                    }
                }
            }
        }
    }

    if (showReviewDialog) {
        ReviewDialog(
            movie = movie,
            entry = entry,
            onDismiss = { showReviewDialog = false },
            onSave = { rating, review ->
                vm.saveReview(movie.id, rating, review)
                showReviewDialog = false
            }
        )
    }
    if (showNoteDialog) {
        NoteDialog(
            movieTitle = movie.title,
            currentNote = entry?.note ?: "",
            onDismiss = { showNoteDialog = false },
            onSave = { note ->
                vm.saveNote(movie.id, note)
                showNoteDialog = false
            }
        )
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
