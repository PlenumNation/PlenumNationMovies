package com.nh.plenumnationmovies.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nh.plenumnationmovies.model.Movie
import java.util.Locale

@Composable
fun PosterArt(
    movie: Movie,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 0.72f,
    showRating: Boolean = true,
    badge: String? = null,
    compact: Boolean = false
) {
    val base = Color(movie.accentArgb)
    val deep = lerp(base, Color(0xFF120C09L), 0.58f)
    val corner = if (compact) 12.dp else 18.dp

    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(corner))
            .background(Brush.linearGradient(listOf(base, deep)))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = (-28).dp)
                .size(if (compact) 70.dp else 108.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-18).dp, y = 34.dp)
                .size(if (compact) 28.dp else 46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )
        if (!compact) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 7.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                repeat(6) {
                    Box(
                        modifier = Modifier
                            .size(width = 3.dp, height = 7.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                    )
                }
            }
        }

        if (badge != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(if (compact) 6.dp else 10.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.42f)
            ) {
                Text(
                    text = badge,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(if (compact) 8.dp else 14.dp)
        ) {
            Text(
                text = "PLENUM NATION",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = (if (compact) 7 else 9).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                maxLines = 1
            )
            Text(
                text = movie.title,
                color = Color.White,
                style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = if (compact) 2 else 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = movie.year.toString(),
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = (if (compact) 10 else 12).sp
                )
                if (showRating && movie.rating > 0.0) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.36f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFCB6BL),
                                modifier = Modifier.size(if (compact) 10.dp else 12.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", movie.rating),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
