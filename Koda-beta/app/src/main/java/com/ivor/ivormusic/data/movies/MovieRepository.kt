package com.ivor.ivormusic.data.movies

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

data class MoviesUiState(
    val movies: List<Movie> = MovieCatalog.curated,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLiveFromFirestore: Boolean = false,
    val statusMessage: String? = null
)

/**
 * Pure parser for Firestore documents in the `media` collection (matching
 * `firestore.rules`: published documents readable by all clients).
 */
object MovieDocumentParser {
    fun fromMap(id: String, data: Map<String, Any?>): Movie? {
        val status = (data["status"] as? String)?.lowercase()
        if (status != null && status != "published") return null

        val type = (data["type"] as? String)?.lowercase()
        if (type != null && type != "movie" && type != "film" && type != "video") return null

        val title = (data["title"] as? String)?.trim().orEmpty()
        if (title.isEmpty()) return null

        val overview = (data["overview"] as? String)
            ?: (data["description"] as? String)
            ?: ""

        val genres = parseStringList(data["genres"])
            .ifEmpty { parseStringList(data["genre"]) }
            .ifEmpty { parseStringList(data["category"]) }
            .ifEmpty { listOf("Drama") }

        val cast = parseStringList(data["cast"])
        val releaseYear = parseInt(data["releaseYear"])
            ?: parseInt(data["year"])
            ?: 2024
        val runtimeMinutes = parseInt(data["runtimeMinutes"])
            ?: parseInt(data["durationMinutes"])
            ?: parseInt(data["duration"])?.let { if (it > 600) it / 60 else it }
            ?: 0
        val rating = parseDouble(data["rating"])?.coerceIn(0.0, 10.0) ?: 7.0

        val youtubeVideoId = (data["youtubeVideoId"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
            ?: extractYoutubeId(data["youtubeUrl"] as? String)
            ?: extractYoutubeId(data["videoUrl"] as? String)
        val trailerYoutubeId = (data["trailerYoutubeId"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
            ?: extractYoutubeId(data["trailerUrl"] as? String)

        return Movie(
            id = id,
            title = title,
            tagline = (data["tagline"] as? String)?.trim().orEmpty(),
            overview = overview.trim(),
            genres = genres,
            releaseYear = releaseYear,
            runtimeMinutes = runtimeMinutes,
            rating = rating,
            ageRating = (data["ageRating"] as? String)?.trim()?.ifEmpty { null } ?: "PG",
            language = (data["language"] as? String)?.trim()?.ifEmpty { null } ?: "English",
            country = (data["country"] as? String)?.trim().orEmpty(),
            director = (data["director"] as? String)?.trim().orEmpty(),
            cast = cast,
            posterUrl = (data["posterUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: (data["thumbnailUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() },
            backdropUrl = (data["backdropUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: (data["bannerUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
                ?: (data["thumbnailUrl"] as? String)?.trim()?.takeIf { it.isNotEmpty() },
            youtubeVideoId = youtubeVideoId,
            trailerYoutubeId = trailerYoutubeId,
            isFeatured = data["isFeatured"] as? Boolean ?: (data["featured"] as? Boolean ?: false),
            isPremium = data["isPremium"] as? Boolean ?: (data["premium"] as? Boolean ?: false),
            qualityBadge = (data["qualityBadge"] as? String)?.trim()?.ifEmpty { null } ?: "HD",
            paletteSeed = abs(id.hashCode()),
            source = MovieSource.FIRESTORE
        )
    }

    internal fun extractYoutubeId(urlOrId: String?): String? {
        val raw = urlOrId?.trim().orEmpty()
        if (raw.isEmpty()) return null
        if (raw.matches(Regex("^[a-zA-Z0-9_-]{11}$"))) return raw
        val vParam = Regex("[?&]v=([a-zA-Z0-9_-]{11})").find(raw)?.groupValues?.getOrNull(1)
        if (vParam != null) return vParam
        val shortUrl = Regex("youtu\\.be/([a-zA-Z0-9_-]{11})").find(raw)?.groupValues?.getOrNull(1)
        if (shortUrl != null) return shortUrl
        return Regex("youtube\\.com/(?:embed|shorts|live)/([a-zA-Z0-9_-]{11})")
            .find(raw)?.groupValues?.getOrNull(1)
    }

    private fun parseStringList(value: Any?): List<String> = when (value) {
        is List<*> -> value.mapNotNull { (it as? String)?.trim()?.takeIf(String::isNotEmpty) }
        is String -> value.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        else -> emptyList()
    }

    private fun parseInt(value: Any?): Int? = when (value) {
        is Int -> value
        is Long -> value.toInt()
        is Double -> value.toInt()
        is Float -> value.toInt()
        is String -> value.trim().toIntOrNull()
        else -> null
    }

    private fun parseDouble(value: Any?): Double? = when (value) {
        is Double -> value
        is Float -> value.toDouble()
        is Int -> value.toDouble()
        is Long -> value.toDouble()
        is String -> value.trim().toDoubleOrNull()
        else -> null
    }
}

class MovieRepository {
    private val _state = MutableStateFlow(MoviesUiState())
    val state: StateFlow<MoviesUiState> = _state.asStateFlow()

    suspend fun loadMovies(refresh: Boolean = false) {
        _state.value = _state.value.copy(
            isLoading = !refresh && _state.value.movies.isEmpty(),
            isRefreshing = refresh,
            statusMessage = null
        )

        val remote = runCatching {
            val snapshot = FirebaseFirestore.getInstance()
                .collection(MEDIA_COLLECTION)
                .whereEqualTo("status", "published")
                .limit(100)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                MovieDocumentParser.fromMap(doc.id, data)
            }
        }

        val liveMovies = remote.getOrNull().orEmpty()
        if (liveMovies.isNotEmpty()) {
            _state.value = MoviesUiState(
                movies = liveMovies,
                isLoading = false,
                isRefreshing = false,
                isLiveFromFirestore = true
            )
        } else {
            _state.value = MoviesUiState(
                movies = MovieCatalog.curated,
                isLoading = false,
                isRefreshing = false,
                isLiveFromFirestore = false,
                statusMessage = if (remote.isFailure) {
                    "Showing offline catalog"
                } else {
                    null
                }
            )
        }
    }

    companion object {
        const val MEDIA_COLLECTION = "media"
    }
}
