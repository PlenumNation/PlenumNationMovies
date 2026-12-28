package com.plenumnation.wala.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.MediaType
import com.plenumnation.wala.ui.components.HeroFeaturedCarousel
import com.plenumnation.wala.ui.components.MediaPosterCard
import com.plenumnation.wala.ui.components.PlenumWordmark
import com.plenumnation.wala.ui.components.SectionHeaderRow
import com.plenumnation.wala.ui.theme.LocalPlenumPalette
import com.plenumnation.wala.viewmodel.PlenumUserUiState

@Composable
fun HomeScreen(
    uiState: PlenumUserUiState,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenMediaDetails: (MediaItem) -> Unit,
    onWatchNow: (MediaItem) -> Unit,
    onSeeAllMovies: (String) -> Unit,
    onOpenMusicTab: () -> Unit,
    onPlaySong: (MediaItem) -> Unit,
    onOpenPremium: () -> Unit,
    onSync: () -> Unit
) {
    val palette = LocalPlenumPalette.current
    val firstName = uiState.currentUser?.displayName?.split(" ")?.firstOrNull().orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top App Bar matching reference
        item(key = "top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open menu",
                            tint = palette.textPrimary
                        )
                    }
                    PlenumWordmark(badgeSize = 30.dp, fontSizeSp = 17)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSync) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Sync backend",
                            tint = if (uiState.isSyncing) palette.accentPurple else palette.textMuted,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onOpenSearch) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = palette.textPrimary
                        )
                    }
                    Box {
                        IconButton(onClick = onOpenNotifications) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = palette.textPrimary
                            )
                        }
                        if (uiState.unreadNotificationCount > 0) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp),
                                shape = CircleShape,
                                color = palette.accentRed
                            ) {
                                Text(
                                    text = uiState.unreadNotificationCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Greeting header matching reference
        item(key = "greeting") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (firstName.isNotBlank()) "Hello $firstName, Watch & Enjoy!" else "Hello, Watch & Enjoy!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Your Premium Entertainment Partner",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }

                if (uiState.currentUser?.isPremium == true) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.accentGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = palette.accentGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "VIP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentGold
                            )
                        }
                    }
                }
            }
        }

        // Featured Hero Banner Carousel
        item(key = "hero_carousel") {
            HeroFeaturedCarousel(
                items = uiState.featuredItems,
                onWatchNow = onWatchNow,
                onCardClick = onOpenMediaDetails
            )
        }

        // Trending Videos
        if (uiState.trendingVideos.isNotEmpty()) {
            item(key = "trending_videos") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Trending Videos",
                        actionLabel = "See All >",
                        onActionClick = { onSeeAllMovies("Trending") }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.trendingVideos, key = { "tr_${it.id}" }) { item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onOpenMediaDetails(item) }
                            )
                        }
                    }
                }
            }
        }

        // Popular Movies
        if (uiState.popularMovies.isNotEmpty()) {
            item(key = "popular_movies") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Popular Movies",
                        actionLabel = "See All >",
                        onActionClick = { onSeeAllMovies("Popular") }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.popularMovies, key = { "pop_${it.id}" }) { item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onOpenMediaDetails(item) }
                            )
                        }
                    }
                }
            }
        }

        // Continue Watching
        if (uiState.continueWatchingItems.isNotEmpty()) {
            item(key = "continue_watching") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Continue Watching",
                        actionLabel = "History >",
                        onActionClick = { onSeeAllMovies("History") }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.continueWatchingItems, key = { "cw_${it.first.id}" }) { (media, entry) ->
                            MediaPosterCard(
                                item = media,
                                width = 148.dp,
                                height = 104.dp,
                                progressFraction = entry.progressFraction,
                                onClick = { onWatchNow(media) }
                            )
                        }
                    }
                }
            }
        }

        // Categories & Genres
        item(key = "categories_row") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(title = "Categories & Genres", actionLabel = "Browse >", onActionClick = { onSeeAllMovies("All") })
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.categories.filter { it != "All" }, key = { "cat_$it" }) { category ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSeeAllMovies(category) },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // Recently Added
        if (uiState.recentlyAdded.isNotEmpty()) {
            item(key = "recently_added") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Recently Added",
                        actionLabel = "See All >",
                        onActionClick = { onSeeAllMovies("All") }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.recentlyAdded.filter { it.type != MediaType.SONG }, key = { "rec_${it.id}" }) { item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onOpenMediaDetails(item) }
                            )
                        }
                    }
                }
            }
        }

        // Music & Songs Quick Shelf
        if (uiState.songs.isNotEmpty()) {
            item(key = "music_shelf") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Music & Songs",
                        actionLabel = "Open Music >",
                        onActionClick = onOpenMusicTab
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.songs, key = { "song_${it.id}" }) { song ->
                            Surface(
                                modifier = Modifier
                                    .width(154.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onPlaySong(song) },
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(86.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(song.paletteStartHex), Color(song.paletteEndHex))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = song.artistOrDirector,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Official YouTube Integration Shelf
        if (uiState.platformConfig.youtubeEnabled && uiState.youtubeVideos.isNotEmpty()) {
            item(key = "youtube_shelf") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "YouTube Official Streams",
                        actionLabel = "All >",
                        onActionClick = { onSeeAllMovies("YouTube") }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.youtubeVideos, key = { "yt_${it.id}" }) { yt ->
                            MediaPosterCard(
                                item = yt,
                                width = 156.dp,
                                height = 104.dp,
                                onClick = { onOpenMediaDetails(yt) }
                            )
                        }
                    }
                }
            }
        }

        // Free Tier Sponsored Banner (Hidden automatically for Premium Users)
        if (uiState.platformConfig.adsEnabled && uiState.currentUser?.isPremium != true) {
            item(key = "ad_slot") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenPremium),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = palette.accentGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AdMob Banner (${if (uiState.platformConfig.admobTestMode) "Test Mode" else "Live"})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Go Ad-Free & unlock VIP 4K from Rs. ${uiState.platformConfig.monthlyPriceNpr}/mo",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted
                            )
                        }
                        Text(
                            text = "Go VIP",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoviesCatalogScreen(
    uiState: PlenumUserUiState,
    onSelectCategory: (String) -> Unit,
    onSelectFilter: (String) -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    val palette = LocalPlenumPalette.current
    val typeFilters = listOf("All", "Movies", "Videos", "YouTube", "Trending", "Popular", "VIP")

    val filtered = uiState.videoAndMovieCatalog.filter { item ->
        val matchesCategory = uiState.selectedCategory == "All" ||
            item.category.equals(uiState.selectedCategory, ignoreCase = true)
        val matchesType = when (uiState.selectedMediaFilter) {
            "Movies" -> item.type == MediaType.MOVIE
            "Videos" -> item.type == MediaType.VIDEO
            "YouTube" -> item.type == MediaType.YOUTUBE || item.youtubeId.isNotBlank()
            "Trending" -> item.isTrending
            "Popular" -> item.isPopular
            "VIP" -> item.isPremiumOnly
            else -> true
        }
        matchesCategory && matchesType
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(top = 12.dp)
    ) {
        Text(
            text = "Movies & Videos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Text(
            text = "${filtered.size} titles available",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(typeFilters, key = { "tf_$it" }) { f ->
                val selected = uiState.selectedMediaFilter == f
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(f) },
                    label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accentRed,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.categories, key = { "mc_$it" }) { cat ->
                val selected = uiState.selectedCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accentPurple,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(48.dp))
                    Text("No matching movies or videos", color = palette.textMuted)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 112.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { "grid_${it.id}" }) { item ->
                    MediaPosterCard(
                        item = item,
                        width = 120.dp,
                        height = 172.dp,
                        onClick = { onOpenDetails(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun MusicCatalogScreen(
    uiState: PlenumUserUiState,
    onPlaySong: (MediaItem, List<MediaItem>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenFullPlayer: () -> Unit
) {
    val palette = LocalPlenumPalette.current
    val songs = uiState.songs
    val currentSongId = uiState.musicState.currentSong?.id

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "music_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, palette.accentPurple.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF5B21B6), Color(0xFF312E81), Color(0xFF14162C))
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Plenum Music & Songs",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${songs.size} curated audio tracks ready to stream offline & online",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (songs.isNotEmpty()) {
                                    onPlaySong(songs.first(), songs)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play All", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                if (songs.isNotEmpty()) {
                                    val shuffled = songs.shuffled()
                                    onPlaySong(shuffled.first(), shuffled)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle", color = Color.White)
                        }
                    }
                }
            }
        }

        items(songs, key = { "trk_${it.id}" }) { song ->
            val isCurrent = currentSongId == song.id
            val isPlayingThis = isCurrent && uiState.musicState.isPlaying
            val isFav = uiState.favoriteIds.contains(song.id)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        if (isCurrent) onOpenFullPlayer() else onPlaySong(song, songs)
                    },
                shape = RoundedCornerShape(14.dp),
                color = if (isCurrent) palette.surfaceElevated else palette.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isCurrent) palette.accentPurple else palette.border
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(song.paletteStartHex), Color(song.paletteEndHex))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Rounded.Equalizer else Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrent) palette.accentPurple else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${song.artistOrDirector} • ${song.formattedDuration}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = { onToggleFavorite(song.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) palette.accentRed else palette.textMuted
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (isCurrent) onTogglePlayPause() else onPlaySong(song, songs)
                            },
                        shape = CircleShape,
                        color = palette.accentPurple.copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = palette.accentPurple
                            )
                        }
                    }
                }
            }
        }
    }
}
