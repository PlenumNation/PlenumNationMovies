package com.nh.plenumnationmovies.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nh.plenumnationmovies.model.Movie
import com.nh.plenumnationmovies.model.StatusFilter
import com.nh.plenumnationmovies.ui.components.AddMovieDialog
import com.nh.plenumnationmovies.ui.components.EmptyState
import com.nh.plenumnationmovies.ui.components.GenreChip
import com.nh.plenumnationmovies.ui.components.MovieGridCard
import com.nh.plenumnationmovies.ui.components.MovieWideCard
import com.nh.plenumnationmovies.ui.components.SortDialog
import com.nh.plenumnationmovies.viewmodel.AppState
import com.nh.plenumnationmovies.viewmodel.MovieViewModel
import com.nh.plenumnationmovies.viewmodel.filteredMovies

private val DECADES = listOf(0, 2020, 2010, 2000, 1990, 1880)

private fun decadeLabel(decade: Int): String = when (decade) {
    0 -> "Any decade"
    2020 -> "2020s"
    2010 -> "2010s"
    2000 -> "2000s"
    1990 -> "1990s"
    else -> "Classics (pre-1990)"
}

@Composable
fun DiscoverScreen(
    state: AppState,
    vm: MovieViewModel,
    onOpenMovie: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val movies = filteredMovies(state)
    var showAddDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showDecadeDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(start = 18.dp, top = 16.dp, end = 18.dp)) {
                Text(
                    text = "Discover",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${state.movies.size} films in your offline catalog",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = vm::setSearchQuery,
                    placeholder = { Text("Search title, director, cast, genre...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { vm.setSearchQuery("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    GenreChip(
                        label = "All",
                        selected = state.selectedGenre == "All",
                        onClick = { vm.setGenreFilter("All") }
                    )
                    Movie.GENRES.forEach { genre ->
                        GenreChip(
                            label = genre,
                            selected = state.selectedGenre == genre,
                            onClick = { vm.setGenreFilter(if (state.selectedGenre == genre) "All" else genre) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    StatusFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.statusFilter == filter,
                            onClick = { vm.setStatusFilter(filter) },
                            label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${movies.size} result${if (movies.size == 1) "" else "s"}  ·  ${state.sortOption.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        IconButton(onClick = { showDecadeDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = "Filter by decade",
                                tint = if (state.selectedDecade != 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showSortDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = "Sort films",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { vm.setCompactCards(!state.prefs.compactCards) }) {
                            Icon(
                                imageVector = if (state.prefs.compactCards) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                                contentDescription = if (state.prefs.compactCards) "Grid view" else "List view",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (movies.isEmpty()) {
                EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = "No films match your filters",
                    description = "Try another keyword, genre, or decade — or reset everything to see the full catalog.",
                    actionLabel = "Clear filters",
                    onAction = vm::clearFilters,
                    modifier = Modifier.weight(1f)
                )
            } else if (state.prefs.compactCards) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(movies, key = { it.id }) { movie ->
                        MovieWideCard(
                            movie = movie,
                            entry = state.entries[movie.id],
                            showRating = state.prefs.showRatings,
                            onClick = { onOpenMovie(movie.id) },
                            trailing = {
                                IconButton(onClick = { vm.toggleWatchlist(movie.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Toggle watchlist",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(movies, key = { it.id }) { movie ->
                        MovieGridCard(
                            movie = movie,
                            entry = state.entries[movie.id],
                            showRating = state.prefs.showRatings,
                            onClick = { onOpenMovie(movie.id) },
                            onWatchlistClick = { vm.toggleWatchlist(movie.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add custom movie")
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
    if (showSortDialog) {
        SortDialog(
            current = state.sortOption,
            onSelect = vm::setSortOption,
            onDismiss = { showSortDialog = false }
        )
    }
    if (showDecadeDialog) {
        Dialog(onDismissRequest = { showDecadeDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Release decade",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DECADES.forEach { decade ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = state.selectedDecade == decade,
                                onClick = {
                                    vm.setDecadeFilter(decade)
                                    showDecadeDialog = false
                                }
                            )
                            Text(
                                text = decadeLabel(decade),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        androidx.compose.material3.TextButton(onClick = { showDecadeDialog = false }) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    }
}
