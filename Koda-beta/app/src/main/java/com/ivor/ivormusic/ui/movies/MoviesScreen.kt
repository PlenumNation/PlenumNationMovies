package com.ivor.ivormusic.ui.movies

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ivor.ivormusic.R
import com.ivor.ivormusic.data.movies.Movie
import com.ivor.ivormusic.data.movies.MovieFilter
import com.ivor.ivormusic.data.movies.MovieFilterEngine
import com.ivor.ivormusic.data.movies.MovieRepository
import com.ivor.ivormusic.data.movies.MovieSort
import com.ivor.ivormusic.data.movies.MovieYearBucket
import com.ivor.ivormusic.ui.components.ExpressivePullToRefresh
import com.ivor.ivormusic.ui.components.PredictiveBackStack
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesScreen(
    contentPadding: PaddingValues,
    onWatchMovie: (Movie) -> Unit,
    onWatchTrailer: (Movie) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    repository: MovieRepository = remember { MovieRepository() }
) {
    val uiState by repository.state.collectAsState()
    val scope = rememberCoroutineScope()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedGenre by rememberSaveable { mutableStateOf<String?>(null) }
    var yearBucketName by rememberSaveable { mutableStateOf(MovieYearBucket.ALL.name) }
    var minRating by rememberSaveable { mutableStateOf(0.0) }
    var selectedLanguage by rememberSaveable { mutableStateOf<String?>(null) }
    var sortName by rememberSaveable { mutableStateOf(MovieSort.FEATURED.name) }
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var selectedMovieId by rememberSaveable { mutableStateOf<String?>(null) }

    val yearBucket = remember(yearBucketName) {
        MovieYearBucket.entries.firstOrNull { it.name == yearBucketName } ?: MovieYearBucket.ALL
    }
    val sort = remember(sortName) {
        MovieSort.entries.firstOrNull { it.name == sortName } ?: MovieSort.FEATURED
    }

    val filter = remember(query, selectedGenre, yearBucket, minRating, selectedLanguage, sort) {
        MovieFilter(
            query = query,
            genre = selectedGenre,
            yearBucket = yearBucket,
            minRating = minRating,
            language = selectedLanguage,
            sort = sort
        )
    }

    LaunchedEffect(Unit) {
        repository.loadMovies(refresh = false)
    }

    val genres = remember(uiState.movies) { MovieFilterEngine.extractGenres(uiState.movies) }
    val languages = remember(uiState.movies) { MovieFilterEngine.extractLanguages(uiState.movies) }
    val filteredMovies = remember(uiState.movies, filter) {
        MovieFilterEngine.filterAndSort(uiState.movies, filter)
    }
    val featuredMovie = remember(uiState.movies) {
        uiState.movies.firstOrNull { it.isFeatured } ?: uiState.movies.firstOrNull()
    }
    val topRatedShelf = remember(uiState.movies) {
        uiState.movies.sortedByDescending { it.rating }.take(8)
    }
    val classicShelf = remember(uiState.movies) {
        uiState.movies.filter { it.releaseYear in 1..1999 }.sortedByDescending { it.rating }.take(8)
    }
    val selectedMovie = remember(selectedMovieId, uiState.movies) {
        selectedMovieId?.let { id -> uiState.movies.firstOrNull { it.id == id } }
    }

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val columns = if (screenWidthDp >= 720) 3 else 2
    val movieRows = remember(filteredMovies, columns) {
        filteredMovies.chunked(columns)
    }

    fun resetFilters() {
        query = ""
        selectedGenre = null
        yearBucketName = MovieYearBucket.ALL.name
        minRating = 0.0
        selectedLanguage = null
        sortName = MovieSort.FEATURED.name
    }

    PredictiveBackStack(
        childOpen = selectedMovie != null,
        onBack = { selectedMovieId = null },
        background = {
            ExpressivePullToRefresh(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { scope.launch { repository.loadMovies(refresh = true) } },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(
                        top = contentPadding.calculateTopPadding() + 12.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    item(key = "header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.movies_title),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (uiState.isLiveFromFirestore) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                    ) {
                                        Text(
                                            text = stringResource(
                                                if (uiState.isLiveFromFirestore) R.string.movies_source_live
                                                else R.string.movies_source_catalog
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (uiState.isLiveFromFirestore) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = uiState.statusMessage
                                        ?: stringResource(R.string.movies_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = { scope.launch { repository.loadMovies(refresh = true) } }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.movies_refresh),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Search bar + Filter button
                    item(key = "search_bar") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(999.dp),
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.movies_search_hint),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { query = "" }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.movies_clear_search)
                                            )
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.Transparent
                                )
                            )

                            Surface(
                                shape = CircleShape,
                                color = if (filter.activeFilterCount > 0) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                            ) {
                                IconButton(onClick = { showFilterSheet = true }) {
                                    BadgedBox(
                                        badge = {
                                            if (filter.activeFilterCount > 0) {
                                                Badge {
                                                    Text(filter.activeFilterCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = stringResource(R.string.movies_filters),
                                            tint = if (filter.activeFilterCount > 0) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Genre filter chips
                    item(key = "genre_chips") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(key = "genre_all") {
                                FilterChip(
                                    selected = selectedGenre == null,
                                    onClick = { selectedGenre = null },
                                    label = { Text(stringResource(R.string.movies_all_genres)) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                            items(genres, key = { "genre_$it" }) { genre ->
                                val isSelected = selectedGenre == genre
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedGenre = if (isSelected) null else genre },
                                    label = { Text(genre) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }

                    // Featured Hero Banner when browsing unfiltered
                    if (!filter.isFiltering && featuredMovie != null) {
                        item(key = "featured_hero") {
                            FeaturedMovieHero(
                                movie = featuredMovie,
                                onOpenDetails = { selectedMovieId = featuredMovie.id },
                                onWatchClick = { onWatchMovie(featuredMovie) },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }

                        item(key = "shelf_top_rated") {
                            MovieShelfRow(
                                title = stringResource(R.string.movies_top_rated),
                                movies = topRatedShelf,
                                onMovieClick = { selectedMovieId = it.id }
                            )
                        }

                        if (classicShelf.isNotEmpty()) {
                            item(key = "shelf_classics") {
                                MovieShelfRow(
                                    title = stringResource(R.string.movies_classics),
                                    movies = classicShelf,
                                    onMovieClick = { selectedMovieId = it.id }
                                )
                            }
                        }
                    }

                    // Grid Section Heading
                    item(key = "grid_heading") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (filter.isFiltering) {
                                    stringResource(R.string.movies_results_count, filteredMovies.size)
                                } else {
                                    stringResource(R.string.movies_all_movies)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (filter.isFiltering || sort != MovieSort.FEATURED) {
                                TextButton(onClick = { resetFilters() }) {
                                    Text(stringResource(R.string.movies_reset_filters))
                                }
                            }
                        }
                    }

                    if (filteredMovies.isEmpty()) {
                        item(key = "empty_state") {
                            MoviesEmptyState(onReset = { resetFilters() })
                        }
                    } else {
                        items(
                            items = movieRows,
                            key = { row -> "row_" + row.joinToString("_") { it.id } }
                        ) { rowMovies ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowMovies.forEach { movie ->
                                    MovieGridCard(
                                        movie = movie,
                                        onClick = { selectedMovieId = movie.id },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowMovies.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        },
        foreground = {
            selectedMovie?.let { movie ->
                MovieDetailScreen(
                    movie = movie,
                    allMovies = uiState.movies,
                    bottomPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                    onBack = { selectedMovieId = null },
                    onWatchClick = onWatchMovie,
                    onTrailerClick = onWatchTrailer,
                    onSelectRelated = { related -> selectedMovieId = related.id }
                )
            }
        }
    )

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState
        ) {
            MovieFilterSheetContent(
                genres = genres,
                languages = languages,
                selectedGenre = selectedGenre,
                selectedYear = yearBucket,
                selectedMinRating = minRating,
                selectedLanguage = selectedLanguage,
                selectedSort = sort,
                onGenreChange = { selectedGenre = it },
                onYearChange = { yearBucketName = it.name },
                onMinRatingChange = { minRating = it },
                onLanguageChange = { selectedLanguage = it },
                onSortChange = { sortName = it.name },
                onReset = { resetFilters() },
                onDone = { showFilterSheet = false }
            )
        }
    }
}

@Composable
private fun FeaturedMovieHero(
    movie: Movie,
    onOpenDetails: () -> Unit,
    onWatchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable(onClick = onOpenDetails)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MovieBackdropArtwork(
                movie = movie,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.16f),
                                Color.Black.copy(alpha = 0.52f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = movieAccentColor(movie).copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.movies_featured),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${movie.formattedRating} • ${movie.releaseYear} • ${movie.formattedRuntime} • ${movie.genres.take(2).joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onWatchClick,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(
                                if (movie.hasDirectPlayback) R.string.movies_watch_now
                                else R.string.movies_watch
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenDetails,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.movies_details),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieShelfRow(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(movies, key = { "${title}_${it.id}" }) { movie ->
                Column(
                    modifier = Modifier
                        .width(128.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onMovieClick(movie) },
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MoviePosterArtwork(
                        movie = movie,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${movie.releaseYear} • ${movie.formattedRuntime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieGridCard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MoviePosterArtwork(
            movie = movie,
            cornerRadius = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
        )
        Column(
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOf(
                    movie.releaseYear.toString(),
                    movie.formattedRuntime,
                    movie.genres.firstOrNull().orEmpty()
                ).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MoviesEmptyState(onReset: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Movie,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = stringResource(R.string.movies_empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.movies_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onReset, shape = RoundedCornerShape(999.dp)) {
            Text(stringResource(R.string.movies_reset_filters))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieFilterSheetContent(
    genres: List<String>,
    languages: List<String>,
    selectedGenre: String?,
    selectedYear: MovieYearBucket,
    selectedMinRating: Double,
    selectedLanguage: String?,
    selectedSort: MovieSort,
    onGenreChange: (String?) -> Unit,
    onYearChange: (MovieYearBucket) -> Unit,
    onMinRatingChange: (Double) -> Unit,
    onLanguageChange: (String?) -> Unit,
    onSortChange: (MovieSort) -> Unit,
    onReset: () -> Unit,
    onDone: () -> Unit
) {
    val ratingOptions = listOf(0.0 to "Any", 7.0 to "7.0+", 7.5 to "7.5+", 8.0 to "8.0+")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.movies_filter_sort_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onReset) {
                Text(stringResource(R.string.movies_reset_filters))
            }
        }

        FilterSection(title = stringResource(R.string.movies_sort_by)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MovieSort.entries.forEach { option ->
                    FilterChip(
                        selected = selectedSort == option,
                        onClick = { onSortChange(option) },
                        label = { Text(option.label) }
                    )
                }
            }
        }

        FilterSection(title = stringResource(R.string.movies_release_era)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MovieYearBucket.entries.forEach { bucket ->
                    FilterChip(
                        selected = selectedYear == bucket,
                        onClick = { onYearChange(bucket) },
                        label = { Text(bucket.label) }
                    )
                }
            }
        }

        FilterSection(title = stringResource(R.string.movies_min_rating)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ratingOptions.forEach { (value, label) ->
                    FilterChip(
                        selected = selectedMinRating == value,
                        onClick = { onMinRatingChange(value) },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (languages.size > 1) {
            FilterSection(title = stringResource(R.string.movies_language)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedLanguage == null,
                        onClick = { onLanguageChange(null) },
                        label = { Text(stringResource(R.string.movies_all_languages)) }
                    )
                    languages.forEach { language ->
                        FilterChip(
                            selected = selectedLanguage == language,
                            onClick = { onLanguageChange(if (selectedLanguage == language) null else language) },
                            label = { Text(language) }
                        )
                    }
                }
            }
        }

        if (genres.isNotEmpty()) {
            FilterSection(title = stringResource(R.string.movies_genre)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedGenre == null,
                        onClick = { onGenreChange(null) },
                        label = { Text(stringResource(R.string.movies_all_genres)) }
                    )
                    genres.forEach { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { onGenreChange(if (selectedGenre == genre) null else genre) },
                            label = { Text(genre) }
                        )
                    }
                }
            }
        }

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(R.string.movies_apply_filters),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FilterSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}
