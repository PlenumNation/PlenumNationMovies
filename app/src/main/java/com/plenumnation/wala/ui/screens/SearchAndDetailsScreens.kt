package com.plenumnation.wala.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.MediaType
import com.plenumnation.wala.player.YoutubeUrlHelper
import com.plenumnation.wala.ui.components.MediaPosterCard
import com.plenumnation.wala.ui.theme.LocalPlenumPalette
import com.plenumnation.wala.viewmodel.PlenumUserUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: PlenumUserUiState,
    onQueryChange: (String) -> Unit,
    onCommitQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onPlaySong: (MediaItem) -> Unit
) {
    val palette = LocalPlenumPalette.current
    var scopeFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Movies", "Videos", "Songs", "YouTube")

    val query = uiState.searchQuery.trim()
    val results = remember(query, scopeFilter, uiState.catalog) {
        uiState.catalog.filter { item ->
            val matchesScope = when (scopeFilter) {
                "Movies" -> item.type == MediaType.MOVIE
                "Videos" -> item.type == MediaType.VIDEO
                "Songs" -> item.type == MediaType.SONG
                "YouTube" -> item.type == MediaType.YOUTUBE || item.youtubeId.isNotBlank()
                else -> true
            }
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.artistOrDirector.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.genre.contains(query, ignoreCase = true)
            matchesScope && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Search movies, songs, artists, YouTube...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters, key = { "sf_$it" }) { f ->
                FilterChip(
                    selected = scopeFilter == f,
                    onClick = { scopeFilter = f },
                    label = { Text(f) }
                )
            }
        }

        if (query.isBlank() && uiState.searchHistory.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Searches",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary
                    )
                    TextButton(onClick = onClearHistory) {
                        Text("Clear", color = palette.accentRed)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.searchHistory.forEach { term ->
                        AssistChip(
                            onClick = { onQueryChange(term) },
                            label = { Text(term) },
                            leadingIcon = {
                                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }
        }

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(48.dp))
                    Text("No results for \"$query\"", color = palette.textMuted)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { "sr_${it.id}" }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (query.isNotBlank()) onCommitQuery(query)
                                if (item.type == MediaType.SONG) onPlaySong(item) else onOpenDetails(item)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(item.paletteStartHex), Color(item.paletteEndHex))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.posterUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = item.posterUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (item.type == MediaType.SONG) Icons.Rounded.MusicNote else Icons.Rounded.OndemandVideo,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.type.name} • ${item.artistOrDirector} • ${item.genre}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open",
                                tint = palette.accentPurple
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaDetailsScreen(
    media: MediaItem,
    relatedItems: List<MediaItem>,
    isFavorite: Boolean,
    isWatchlisted: Boolean,
    userIsPremium: Boolean,
    onBack: () -> Unit,
    onWatchNow: (MediaItem) -> Unit,
    onWatchYoutubeExternal: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onUpgradePremium: () -> Unit,
    onOpenRelated: (MediaItem) -> Unit
) {
    val palette = LocalPlenumPalette.current
    val context = LocalContext.current
    val lockedByPremium = media.isPremiumOnly && !userIsPremium

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Poster Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(272.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(media.paletteStartHex), Color(media.paletteEndHex))
                    )
                )
        ) {
            if (media.posterUrl.isNotBlank()) {
                AsyncImage(
                    model = media.posterUrl,
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x660A0B1E), Color.Transparent, palette.background)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) palette.accentRed else Color.White
                            )
                        }
                    }
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f)) {
                        IconButton(onClick = {
                            val shareText = "Watch ${media.title} on Plenum Nation! ${if (media.youtubeId.isNotBlank()) YoutubeUrlHelper.watchUrl(media.youtubeId) else ""}"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share ${media.title}"))
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(6.dp), color = palette.accentRed) {
                    Text(
                        text = media.type.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(16.dp))
                    Text("${media.rating}", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                }
                Text("• ${media.releaseYear} • ${media.formattedDuration}", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
            }

            Text(
                text = media.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )

            Text(
                text = "${media.genre} • Directed/By ${media.artistOrDirector}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            if (lockedByPremium) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.accentGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accentGold)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Premium Title", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("Upgrade to Plenum Nation VIP to stream this title.", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        }
                        Button(
                            onClick = onUpgradePremium,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                        ) {
                            Text("Upgrade", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (lockedByPremium) onUpgradePremium() else onWatchNow(media)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
                ) {
                    Icon(
                        imageVector = if (lockedByPremium) Icons.Rounded.WorkspacePremium else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lockedByPremium) "Unlock VIP" else if (media.type == MediaType.SONG) "Play Track" else "Watch Now",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = onToggleWatchlist,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Icon(
                        imageVector = if (isWatchlisted) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Watchlist",
                        tint = if (isWatchlisted) palette.accentPurple else palette.textPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isWatchlisted) "Saved" else "Watchlist", color = palette.textPrimary)
                }
            }

            if (media.youtubeId.isNotBlank()) {
                OutlinedButton(
                    onClick = { onWatchYoutubeExternal(media.youtubeId) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.accentRed.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = palette.accentRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Official YouTube Stream", color = palette.textPrimary)
                }
            }

            Text(
                text = "Synopsis",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Text(
                text = media.description.ifBlank { "Stream exclusively on Plenum Nation." },
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted
            )
        }

        if (relatedItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "More Like This",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(relatedItems, key = { "rel_${it.id}" }) { rel ->
                        MediaPosterCard(item = rel, onClick = { onOpenRelated(rel) })
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
