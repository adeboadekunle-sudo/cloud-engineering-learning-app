package com.cloudpath.learn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cloudpath.learn.data.VideoLecture
import com.cloudpath.learn.ui.theme.AppTheme

/** 16:9 thumbnail with a play button. Falls back to a branded gradient when offline. */
@Composable
fun VideoThumbnail(video: VideoLecture, accent: Color, watched: Boolean, modifier: Modifier = Modifier, playSize: Dp = 52.dp) {
    Box(
        modifier.aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(AppTheme.brand.heroStart, accent.copy(alpha = 0.85f)))),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = video.thumbnail, contentDescription = null,
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
        )
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f)))
        Box(
            Modifier.size(playSize).clip(CircleShape).background(Color.White.copy(alpha = 0.95f)),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.PlayArrow, "Play", tint = AppTheme.brand.heroStart, modifier = Modifier.size(playSize * 0.6f)) }
        Row(Modifier.align(Alignment.TopStart).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (video.fullCourse) Tag("FULL COURSE", Color(0xFFB45309))
            if (watched) Tag("WATCHED", AppTheme.brand.success)
        }
    }
}

@Composable
private fun Tag(text: String, color: Color) {
    Text(
        text, style = MaterialTheme.typography.labelSmall, color = Color.White,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(color).padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

/** Large card – used inside lessons and the player's "up next". */
@Composable
fun VideoCard(video: VideoLecture, accent: Color, watched: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Panel(modifier, onClick = onClick, padding = PaddingValues(10.dp)) {
        VideoThumbnail(video, accent, watched, Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp))
        Text(video.channel, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
    }
}

/** Compact list row. */
@Composable
fun VideoRow(video: VideoLecture, accent: Color, watched: Boolean, subtitle: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VideoThumbnail(video, accent, false, Modifier.width(132.dp), playSize = 30.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(video.channel, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (watched) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.CheckCircle, "Watched", tint = AppTheme.brand.success, modifier = Modifier.size(20.dp))
        }
    }
}
