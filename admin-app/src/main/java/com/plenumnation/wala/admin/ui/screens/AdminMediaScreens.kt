package com.plenumnation.wala.admin.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.plenumnation.wala.admin.model.MediaItem
import com.plenumnation.wala.admin.model.MediaStatus
import com.plenumnation.wala.admin.model.MediaType
import com.plenumnation.wala.admin.ui.components.AdminBackTopBar
import com.plenumnation.wala.admin.ui.theme.LocalAdminPalette
import com.plenumnation.wala.admin.viewmodel.PlenumAdminUiState
import com.plenumnation.wala.admin.viewmodel.PlenumAdminViewModel

@Composable
fun AdminMediaManagementScreen(
    songsOnly: Boolean,
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onSaveMedia: (MediaItem) -> Unit,
    onDeleteMedia: (String) -> Unit,
    onTogglePublished: (MediaItem) -> Unit
) {
    val palette = LocalAdminPalette.current
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var editingItem by remember { mutableStateOf<MediaItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteConfirmItem by remember { mutableStateOf<MediaItem?>(null) }

    val baseItems = uiState.media.filter {
        if (songsOnly) it.type == MediaType.SONG else (it.type == MediaType.MOVIE || it.type == MediaType.VIDEO)
    }
    val filtered = baseItems.filter { item ->
        val matchesQuery = search.isBlank() ||
            item.title.contains(search, ignoreCase = true) ||
            item.artistOrDirector.contains(search, ignoreCase = true) ||
            item.category.contains(search, ignoreCase = true)
        val matchesFilter = when (filter) {
            "Published" -> item.status == MediaStatus.PUBLISHED
            "Draft" -> item.status == MediaStatus.DRAFT
            "Trending" -> item.isTrending
            "VIP" -> item.isPremiumOnly
            else -> true
        }
        matchesQuery && matchesFilter
    }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(
                title = if (songsOnly) "Music & Songs Manager" else "Movies & Videos Manager",
                subtitle = "${filtered.size} items in catalog",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showEditor = true
                },
                containerColor = if (songsOnly) palette.accentPurple else palette.accentRed,
                contentColor = Color.White
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (songsOnly) "Search songs or artists..." else "Search movies, directors, categories...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Published", "Draft", "Trending", "VIP"), key = { "mf_$it" }) { tag ->
                    FilterChip(
                        selected = filter == tag,
                        onClick = { filter = tag },
                        label = { Text(tag) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { "adm_${it.id}" }) { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(Color(item.paletteStartHex), Color(item.paletteEndHex)))),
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
                                        imageVector = if (songsOnly) Icons.Rounded.MusicNote else Icons.Rounded.Movie,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(item.title, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${item.artistOrDirector} • ${item.category}", style = MaterialTheme.typography.bodySmall, color = palette.textMuted, maxLines = 1)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(
                                        text = item.status.name,
                                        color = if (item.status == MediaStatus.PUBLISHED) palette.accentGreen else palette.accentGold
                                    )
                                    if (item.isTrending) StatusPill("TRENDING", palette.accentRed)
                                    if (item.isPremiumOnly) StatusPill("VIP", palette.accentGold)
                                }
                            }

                            IconButton(onClick = { onTogglePublished(item) }) {
                                Icon(
                                    imageVector = if (item.status == MediaStatus.PUBLISHED) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = "Toggle visibility",
                                    tint = palette.textSecondary
                                )
                            }
                            IconButton(onClick = {
                                editingItem = item
                                showEditor = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = palette.accentBlue)
                            }
                            IconButton(onClick = { deleteConfirmItem = item }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = palette.accentRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        MediaEditorDialog(
            songsOnly = songsOnly,
            existing = editingItem,
            onDismiss = { showEditor = false },
            onSave = { item ->
                onSaveMedia(item)
                showEditor = false
            }
        )
    }

    val toDelete = deleteConfirmItem
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmItem = null },
            title = { Text("Delete '${toDelete.title}'?") },
            text = { Text("This removes the item from both Admin and User App catalogs.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMedia(toDelete.id)
                        deleteConfirmItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmItem = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MediaEditorDialog(
    songsOnly: Boolean,
    existing: MediaItem?,
    onDismiss: () -> Unit,
    onSave: (MediaItem) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var subtitle by remember { mutableStateOf(existing?.subtitle ?: "") }
    var creator by remember { mutableStateOf(existing?.artistOrDirector ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: if (songsOnly) "Pop" else "Action") }
    var genre by remember { mutableStateOf(existing?.genre ?: if (songsOnly) "Pop" else "Action • Drama") }
    var isMovie by remember { mutableStateOf(existing?.type != MediaType.VIDEO) }
    var yearText by remember { mutableStateOf((existing?.releaseYear ?: 2025).toString()) }
    var durationText by remember { mutableStateOf((existing?.durationSeconds ?: if (songsOnly) 210 else 5400).toString()) }
    var posterUrl by remember { mutableStateOf(existing?.posterUrl ?: "") }
    var streamUrl by remember { mutableStateOf(existing?.streamUrl ?: if (songsOnly) "synth://custom_track" else "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4") }
    var youtubeId by remember { mutableStateOf(existing?.youtubeId ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var isTrending by remember { mutableStateOf(existing?.isTrending ?: true) }
    var isPopular by remember { mutableStateOf(existing?.isPopular ?: false) }
    var isFeatured by remember { mutableStateOf(existing?.isFeatured ?: false) }
    var isPremiumOnly by remember { mutableStateOf(existing?.isPremiumOnly ?: false) }
    var isPublished by remember { mutableStateOf(existing?.status != MediaStatus.DRAFT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    existing != null -> "Edit ${existing.title}"
                    songsOnly -> "Add New Song"
                    else -> "Add Movie / Video"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true)
                OutlinedTextField(value = creator, onValueChange = { creator = it }, label = { Text(if (songsOnly) "Artist *" else "Director / Channel *") }, singleLine = true)
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle / Album") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it },
                        label = { Text("Year") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, singleLine = true)
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Duration (seconds)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = streamUrl, onValueChange = { streamUrl = it }, label = { Text(if (songsOnly) "Audio URL (MP3/M4A or synth://)" else "Video Stream URL (MP4/HLS)") }, singleLine = true)
                OutlinedTextField(value = posterUrl, onValueChange = { posterUrl = it }, label = { Text("Poster / Artwork URL") }, singleLine = true)
                OutlinedTextField(value = youtubeId, onValueChange = { youtubeId = PlenumAdminViewModel.extractYoutubeId(it).ifBlank { it } }, label = { Text("Optional YouTube Video ID") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })

                if (!songsOnly) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isMovie, onClick = { isMovie = true }, label = { Text("Movie") })
                        FilterChip(selected = !isMovie, onClick = { isMovie = false }, label = { Text("Video") })
                    }
                }
                ToggleLine("Published (Visible in User App)", isPublished) { isPublished = it }
                ToggleLine("Trending Now", isTrending) { isTrending = it }
                ToggleLine("Popular / Top Chart", isPopular) { isPopular = it }
                ToggleLine("Featured Hero Carousel", isFeatured) { isFeatured = it }
                ToggleLine("VIP / Premium Only", isPremiumOnly) { isPremiumOnly = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val type = when {
                        songsOnly -> MediaType.SONG
                        isMovie -> MediaType.MOVIE
                        else -> MediaType.VIDEO
                    }
                    onSave(
                        MediaItem(
                            id = existing?.id ?: "",
                            title = title.trim(),
                            subtitle = subtitle.trim().ifBlank { category.uppercase() },
                            artistOrDirector = creator.trim().ifBlank { "Plenum Studio" },
                            category = category.trim().ifBlank { "Entertainment" },
                            genre = genre.trim().ifBlank { category.trim() },
                            type = type,
                            releaseYear = yearText.toIntOrNull() ?: 2025,
                            durationSeconds = durationText.toIntOrNull() ?: 0,
                            posterUrl = posterUrl.trim(),
                            streamUrl = streamUrl.trim(),
                            youtubeId = PlenumAdminViewModel.extractYoutubeId(youtubeId).ifBlank { youtubeId.trim() },
                            description = description.trim(),
                            rating = existing?.rating ?: 4.7,
                            isTrending = isTrending,
                            isPopular = isPopular,
                            isFeatured = isFeatured,
                            isRecentlyAdded = true,
                            isPremiumOnly = isPremiumOnly,
                            status = if (isPublished) MediaStatus.PUBLISHED else MediaStatus.DRAFT,
                            viewCount = existing?.viewCount ?: 100L,
                            paletteStartHex = existing?.paletteStartHex ?: if (songsOnly) 0xFF8B5CF6L else 0xFFEF4444L,
                            paletteEndHex = existing?.paletteEndHex ?: 0xFF1E1B4BL,
                            createdAt = existing?.createdAt ?: 0L
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminYoutubeManagementScreen(
    uiState: PlenumAdminUiState,
    onBack: () -> Unit,
    onAddOrUpdateYoutube: (
        existingId: String?,
        title: String,
        author: String,
        urlOrId: String,
        category: String,
        description: String,
        isTrending: Boolean,
        isPremiumOnly: Boolean
    ) -> Boolean,
    onDeleteMedia: (String) -> Unit
) {
    val palette = LocalAdminPalette.current
    val context = LocalContext.current
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var urlOrId by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Music Video") }
    var description by remember { mutableStateOf("") }
    var isTrending by remember { mutableStateOf(true) }
    var isPremiumOnly by remember { mutableStateOf(false) }

    val extractedPreviewId = PlenumAdminViewModel.extractYoutubeId(urlOrId)
    val ytItems = uiState.media.filter { it.type == MediaType.YOUTUBE || it.youtubeId.isNotBlank() }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            AdminBackTopBar(
                title = "Official YouTube Manager",
                subtitle = "${ytItems.size} integrated YouTube entries",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "yt_form") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (editingId == null) "Add Official YouTube Entry" else "Update YouTube Entry",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        OutlinedTextField(
                            value = urlOrId,
                            onValueChange = { urlOrId = it },
                            label = { Text("YouTube URL or 11-char Video ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (extractedPreviewId.isNotBlank()) {
                            Text(
                                text = "Detected Video ID: $extractedPreviewId",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentGreen
                            )
                        }
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Display Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Channel Name") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                        ToggleLine("Show in Trending Videos", isTrending) { isTrending = it }
                        ToggleLine("VIP Access Required", isPremiumOnly) { isPremiumOnly = it }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val ok = onAddOrUpdateYoutube(editingId, title, author, urlOrId, category, description, isTrending, isPremiumOnly)
                                    if (ok) {
                                        editingId = null
                                        title = ""
                                        author = ""
                                        urlOrId = ""
                                        description = ""
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentRed)
                            ) {
                                Text(if (editingId == null) "Publish to User App" else "Update Entry", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            if (editingId != null) {
                                OutlinedButton(onClick = {
                                    editingId = null
                                    title = ""
                                    author = ""
                                    urlOrId = ""
                                    description = ""
                                }) { Text("Cancel") }
                            }
                        }
                    }
                }
            }

            items(ytItems, key = { "ytm_${it.id}" }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 76.dp, height = 52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(item.paletteStartHex)),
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
                                Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = Color.White)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("YT ID: ${item.youtubeId} • ${item.artistOrDirector}", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        }
                        IconButton(onClick = {
                            if (item.youtubeId.isNotBlank()) {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${item.youtubeId}")))
                            }
                        }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Open on YouTube", tint = palette.accentRed)
                        }
                        IconButton(onClick = {
                            editingId = item.id
                            title = item.title
                            author = item.artistOrDirector
                            urlOrId = item.youtubeId
                            category = item.category
                            description = item.description
                            isTrending = item.isTrending
                            isPremiumOnly = item.isPremiumOnly
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = palette.accentBlue)
                        }
                        IconButton(onClick = { onDeleteMedia(item.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = palette.accentRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleLine(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalAdminPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(6.dp), color = color.copy(alpha = 0.16f)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
