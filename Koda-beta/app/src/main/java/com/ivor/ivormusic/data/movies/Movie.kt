package com.ivor.ivormusic.data.movies

import com.ivor.ivormusic.data.VideoItem
import java.util.Locale

enum class MovieSource {
    FIRESTORE,
    CATALOG
}

enum class MovieSort(val label: String) {
    FEATURED("Featured"),
    TOP_RATED("Top Rated"),
    NEWEST("Newest"),
    TITLE("Title A–Z"),
    RUNTIME("Shortest First")
}

enum class MovieYearBucket(val label: String) {
    ALL("All Years"),
    RECENT_2020S("2020s"),
    DECADE_2010S("2010s"),
    DECADE_2000S("2000s"),
    CLASSICS("Before 2000");

    fun matches(year: Int): Boolean = when (this) {
        ALL -> true
        RECENT_2020S -> year >= 2020
        DECADE_2010S -> year in 2010..2019
        DECADE_2000S -> year in 2000..2009
        CLASSICS -> year in 1..1999
    }
}

data class Movie(
    val id: String,
    val title: String,
    val tagline: String = "",
    val overview: String,
    val genres: List<String>,
    val releaseYear: Int,
    val runtimeMinutes: Int,
    val rating: Double,
    val ageRating: String = "PG",
    val language: String = "English",
    val country: String = "",
    val director: String = "",
    val cast: List<String> = emptyList(),
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val youtubeVideoId: String? = null,
    val trailerYoutubeId: String? = null,
    val isFeatured: Boolean = false,
    val isPremium: Boolean = false,
    val qualityBadge: String = "HD",
    val paletteSeed: Int = 0,
    val source: MovieSource = MovieSource.CATALOG
) {
    val formattedRuntime: String
        get() = formatRuntime(runtimeMinutes)

    val formattedRating: String
        get() = String.format(Locale.US, "%.1f", rating)

    val hasDirectPlayback: Boolean
        get() = !youtubeVideoId.isNullOrBlank()

    fun toVideoItem(useTrailer: Boolean = false): VideoItem? {
        val targetId = if (useTrailer) trailerYoutubeId else youtubeVideoId
        if (targetId.isNullOrBlank()) return null
        return VideoItem(
            videoId = targetId,
            title = if (useTrailer) "$title — Trailer" else title,
            channelName = director.ifBlank { "Plenum Nation Movies" },
            thumbnailUrl = backdropUrl ?: posterUrl,
            duration = (runtimeMinutes.coerceAtLeast(1) * 60L),
            viewCount = "$formattedRating ★",
            uploadedDate = releaseYear.toString(),
            description = overview
        )
    }

    companion object {
        fun formatRuntime(minutes: Int): String {
            if (minutes <= 0) return "—"
            val hours = minutes / 60
            val mins = minutes % 60
            return when {
                hours > 0 && mins > 0 -> "${hours}h ${mins}m"
                hours > 0 -> "${hours}h"
                else -> "${mins}m"
            }
        }
    }
}

data class MovieFilter(
    val query: String = "",
    val genre: String? = null,
    val yearBucket: MovieYearBucket = MovieYearBucket.ALL,
    val minRating: Double = 0.0,
    val language: String? = null,
    val sort: MovieSort = MovieSort.FEATURED
) {
    val isFiltering: Boolean
        get() = query.isNotBlank() ||
            genre != null ||
            yearBucket != MovieYearBucket.ALL ||
            minRating > 0.0 ||
            language != null

    val activeFilterCount: Int
        get() = listOfNotNull(
            genre,
            yearBucket.takeIf { it != MovieYearBucket.ALL },
            minRating.takeIf { it > 0.0 },
            language,
            sort.takeIf { it != MovieSort.FEATURED }
        ).size
}

object MovieFilterEngine {
    fun filterAndSort(movies: List<Movie>, filter: MovieFilter): List<Movie> {
        val needle = filter.query.trim().lowercase(Locale.ROOT)
        val filtered = movies.filter { movie ->
            val matchesQuery = needle.isEmpty() ||
                movie.title.lowercase(Locale.ROOT).contains(needle) ||
                movie.tagline.lowercase(Locale.ROOT).contains(needle) ||
                movie.overview.lowercase(Locale.ROOT).contains(needle) ||
                movie.director.lowercase(Locale.ROOT).contains(needle) ||
                movie.language.lowercase(Locale.ROOT).contains(needle) ||
                movie.country.lowercase(Locale.ROOT).contains(needle) ||
                movie.releaseYear.toString().contains(needle) ||
                movie.genres.any { it.lowercase(Locale.ROOT).contains(needle) } ||
                movie.cast.any { it.lowercase(Locale.ROOT).contains(needle) }

            val matchesGenre = filter.genre == null ||
                movie.genres.any { it.equals(filter.genre, ignoreCase = true) }

            val matchesYear = filter.yearBucket.matches(movie.releaseYear)
            val matchesRating = movie.rating >= filter.minRating
            val matchesLanguage = filter.language == null ||
                movie.language.equals(filter.language, ignoreCase = true)

            matchesQuery && matchesGenre && matchesYear && matchesRating && matchesLanguage
        }

        return when (filter.sort) {
            MovieSort.FEATURED -> filtered.sortedWith(
                compareByDescending<Movie> { it.isFeatured }
                    .thenByDescending { it.rating }
                    .thenByDescending { it.releaseYear }
            )
            MovieSort.TOP_RATED -> filtered.sortedWith(
                compareByDescending<Movie> { it.rating }
                    .thenByDescending { it.releaseYear }
            )
            MovieSort.NEWEST -> filtered.sortedWith(
                compareByDescending<Movie> { it.releaseYear }
                    .thenByDescending { it.rating }
            )
            MovieSort.TITLE -> filtered.sortedBy { it.title.lowercase(Locale.ROOT) }
            MovieSort.RUNTIME -> filtered.sortedWith(
                compareBy<Movie> { if (it.runtimeMinutes > 0) it.runtimeMinutes else Int.MAX_VALUE }
                    .thenByDescending { it.rating }
            )
        }
    }

    fun extractGenres(movies: List<Movie>): List<String> =
        movies.flatMap { it.genres }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key }

    fun extractLanguages(movies: List<Movie>): List<String> =
        movies.map { it.language.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

    fun relatedMovies(target: Movie, catalog: List<Movie>, limit: Int = 8): List<Movie> {
        val targetGenres = target.genres.map { it.lowercase(Locale.ROOT) }.toSet()
        return catalog
            .asSequence()
            .filter { it.id != target.id }
            .map { candidate ->
                val sharedGenres = candidate.genres.count { it.lowercase(Locale.ROOT) in targetGenres }
                val sameLanguage = if (candidate.language.equals(target.language, ignoreCase = true)) 1 else 0
                candidate to (sharedGenres * 3 + sameLanguage)
            }
            .sortedWith(
                compareByDescending<Pair<Movie, Int>> { it.second }
                    .thenByDescending { it.first.rating }
            )
            .take(limit)
            .map { it.first }
            .toList()
    }
}
