package com.ivor.ivormusic.ui.movies

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ivor.ivormusic.data.movies.Movie

private data class MoviePalette(
    val start: Color,
    val mid: Color,
    val end: Color,
    val accent: Color
)

private val moviePalettes = listOf(
    MoviePalette(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364), Color(0xFF64DFDF)),
    MoviePalette(Color(0xFF3A1C71), Color(0xFFD76D77), Color(0xFF1F1135), Color(0xFFFFAF7B)),
    MoviePalette(Color(0xFF141E30), Color(0xFF243B55), Color(0xFF0B101B), Color(0xFF90CAF9)),
    MoviePalette(Color(0xFF4B1248), Color(0xFF8A234E), Color(0xFF230B22), Color(0xFFF0C27B)),
    MoviePalette(Color(0xFF232526), Color(0xFF414345), Color(0xFF141516), Color(0xFFE0A458)),
    MoviePalette(Color(0xFF134E5E), Color(0xFF2B6F68), Color(0xFF0C2B33), Color(0xFF71B280)),
    MoviePalette(Color(0xFF2C3E50), Color(0xFF5D4157), Color(0xFF1A252F), Color(0xFFA8CABA)),
    MoviePalette(Color(0xFF1D4350), Color(0xFF5B3736), Color(0xFF12232B), Color(0xFFA43931)),
    MoviePalette(Color(0xFF283048), Color(0xFF52617C), Color(0xFF141926), Color(0xFF859398)),
    MoviePalette(Color(0xFF1A0A0E), Color(0xFF4A151B), Color(0xFF0D0406), Color(0xFFE57373)),
    MoviePalette(Color(0xFF111827), Color(0xFF312E81), Color(0xFF090D16), Color(0xFFA5B4FC)),
    MoviePalette(Color(0xFF0B3B2E), Color(0xFF1B5E4A), Color(0xFF061E18), Color(0xFF6EE7B7)),
)

internal fun movieAccentColor(movie: Movie): Color =
    moviePalettes[Math.floorMod(movie.paletteSeed, moviePalettes.size)].accent

private fun movieGenreIcon(movie: Movie): ImageVector {
    val first = movie.genres.firstOrNull()?.lowercase().orEmpty()
    return when {
        "sci-fi" in first || "scifi" in first -> Icons.Rounded.RocketLaunch
        "action" in first -> Icons.Rounded.Bolt
        "animation" in first || "fantasy" in first -> Icons.Rounded.AutoAwesome
        "horror" in first || "mystery" in first || "thriller" in first -> Icons.Rounded.Nightlight
        "comedy" in first -> Icons.Rounded.SentimentSatisfiedAlt
        "drama" in first -> Icons.Rounded.TheaterComedy
        "classic" in first -> Icons.Rounded.HistoryEdu
        "documentary" in first -> Icons.Rounded.Public
        else -> Icons.Rounded.Movie
    }
}

@Composable
internal fun MoviePosterArtwork(
    movie: Movie,
    modifier: Modifier = Modifier,
    showOverlayLabels: Boolean = true,
    cornerRadius: Dp = 16.dp
) {
    val palette = moviePalettes[Math.floorMod(movie.paletteSeed, moviePalettes.size)]
    val icon = movieGenreIcon(movie)

    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(palette.start, palette.mid, palette.end)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = palette.accent.copy(alpha = 0.22f),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.85f, size.height * 0.2f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.12f, size.height * 0.82f)
            )
        }

        if (!movie.posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Crisp typographic poster fallback so catalog cards always look intentional.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = if (showOverlayLabels) 28.dp else 0.dp)
                    .size(44.dp)
            )
            if (showOverlayLabels) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = movie.title.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            movie.releaseYear.takeIf { it > 0 }?.toString(),
                            movie.genres.firstOrNull()
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showOverlayLabels) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.62f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = movie.formattedRating,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (movie.isPremium) Color(0xFFFFC107) else Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (movie.isPremium) "PRO" else movie.qualityBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (movie.isPremium) Color.Black else Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
internal fun MovieBackdropArtwork(
    movie: Movie,
    modifier: Modifier = Modifier
) {
    val palette = moviePalettes[Math.floorMod(movie.paletteSeed, moviePalettes.size)]
    val icon = movieGenreIcon(movie)

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(palette.end, palette.mid, palette.start)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = palette.accent.copy(alpha = 0.25f),
                radius = size.minDimension * 0.8f,
                center = Offset(size.width * 0.78f, size.height * 0.28f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.minDimension * 0.5f,
                center = Offset(size.width * 0.2f, size.height * 0.75f)
            )
        }

        if (!movie.backdropUrl.isNullOrBlank()) {
            AsyncImage(
                model = movie.backdropUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent.copy(alpha = 0.28f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp, bottom = 12.dp)
                    .size(120.dp)
            )
        }
    }
}
