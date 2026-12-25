package com.cloudpath.learn.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.data.Course
import com.cloudpath.learn.data.Level
import com.cloudpath.learn.ui.theme.AppTheme

/** Flat white card with a hairline border – the core surface of the app. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier.clip(shape).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) { Column(Modifier.padding(padding), content = content) }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                action, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onAction).padding(6.dp),
            )
        }
    }
}

@Composable
fun Eyebrow(text: String, color: Color = AppTheme.brand.textMuted) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color)
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color, size: Dp = 44.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.27f)).background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.52f)) }
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text, style = MaterialTheme.typography.labelMedium, color = color,
        modifier = modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun levelColor(level: Level): Color = when (level) {
    Level.Beginner -> AppTheme.brand.success
    Level.Intermediate -> MaterialTheme.colorScheme.primary
    Level.Advanced -> Color(0xFF8B5CF6)
}

@Composable
fun ThinProgress(progress: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, height: Dp = 6.dp) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), label = "p")
    LinearProgressIndicator(
        progress = { p },
        modifier = modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

@Composable
fun ProgressRing(
    progress: Float, size: Dp, stroke: Dp, color: Color,
    track: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), label = "ring")
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = Stroke(stroke.toPx(), cap = StrokeCap.Round)
            val inset = stroke.toPx() / 2
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val tl = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(track, 0f, 360f, false, tl, arcSize, style = s)
            if (p > 0f) drawArc(color, -90f, 360f * p, false, tl, arcSize, style = s)
        }
        content()
    }
}

@Composable
fun MetaRow(icon: ImageVector, text: String, color: Color = AppTheme.brand.textMuted) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

/** Full-width course row used in lists. */
@Composable
fun CourseRow(course: Course, progress: Float, complete: Boolean, onClick: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconBadge(course.icon, course.accent, 48.dp)
                if (course.awsServices.isNotEmpty()) AwsMark(Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                if (course.number > 0) Text(course.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = course.accent)
                Text(course.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(course.level.label, style = MaterialTheme.typography.bodySmall, color = levelColor(course.level), fontWeight = FontWeight.SemiBold)
                    Dot()
                    Text("${course.lessons.size} lessons", style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
                    Dot()
                    MetaRow(Icons.Outlined.Schedule, "${course.totalMinutes} min")
                }
                if (progress > 0f) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThinProgress(progress, Modifier.weight(1f), color = if (complete) AppTheme.brand.success else MaterialTheme.colorScheme.primary, height = 5.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted)
                    }
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = AppTheme.brand.textMuted)
        }
    }
}

/** Lets a horizontally scrolling row extend into the parent's side padding so it scrolls edge-to-edge. */
fun Modifier.bleed(horizontal: Dp): Modifier = layout { measurable, constraints ->
    val extra = (horizontal * 2).roundToPx()
    val w = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = w, maxWidth = w))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

@Composable
fun Dot() {
    Box(Modifier.padding(horizontal = 7.dp).size(3.dp).clip(CircleShape).background(AppTheme.brand.textMuted.copy(alpha = 0.6f)))
}

val AwsOrange = Color(0xFFFF9900)

/** Small "AWS" badge used to mark AWS-specific content. */
@Composable
fun AwsMark(modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF232F3E)).padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) { Text("AWS", style = MaterialTheme.typography.labelSmall, color = AwsOrange, fontWeight = FontWeight.Bold) }
}
