package com.cloudpath.learn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.data.Capability
import com.cloudpath.learn.data.Platform
import com.cloudpath.learn.ui.theme.AppTheme

/** Small coloured label for AWS / Azure / Google Cloud. */
@Composable
fun PlatformBadge(p: Platform, modifier: Modifier = Modifier, width: androidx.compose.ui.unit.Dp? = null) {
    Box(
        modifier.then(if (width != null) Modifier.width(width) else Modifier)
            .clip(RoundedCornerShape(6.dp)).background(p.color.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            when (p) { Platform.AWS -> "AWS"; Platform.Azure -> "Azure"; Platform.GCP -> "Google" },
            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
            color = if (p == Platform.AWS) Color(0xFFB86E00) else p.color,
        )
    }
}

/** Three-way platform switcher. */
@Composable
fun PlatformSelector(selected: Platform, onSelect: (Platform) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp),
    ) {
        Platform.entries.forEach { p ->
            val sel = p == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                    .background(if (sel) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(p) }.padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(p.color))
                    Spacer(Modifier.width(6.dp))
                    Text(p.short, style = MaterialTheme.typography.labelLarge,
                        color = if (sel) MaterialTheme.colorScheme.onSurface else AppTheme.brand.textMuted)
                }
            }
        }
    }
}

/** One capability mapped across the three clouds, with its key difference. */
@Composable
fun CapabilityCard(c: Capability, highlight: Platform? = null, showNote: Boolean = true, modifier: Modifier = Modifier) {
    Panel(modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
        Text(c.name, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        Platform.entries.forEach { p ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .background(if (p == highlight) p.color.copy(alpha = 0.07f) else Color.Transparent)
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.Top,
            ) {
                PlatformBadge(p, width = 62.dp)
                Spacer(Modifier.width(10.dp))
                Text(c.on(p), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(top = 1.dp))
            }
        }
        if (showNote && c.note.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(c.note, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = AppTheme.brand.textMuted)
        }
    }
}
