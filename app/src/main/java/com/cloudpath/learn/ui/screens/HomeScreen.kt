package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Track
import com.cloudpath.learn.data.Project
import com.cloudpath.learn.data.Projects
import com.cloudpath.learn.data.Videos
import com.cloudpath.learn.data.Exams
import androidx.compose.material.icons.outlined.Insights
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme
import java.time.LocalTime

@Composable
fun HomeScreen(store: ProgressStore, nav: Navigator, onExplore: () -> Unit, onProjects: () -> Unit, onProgress: () -> Unit, onExams: () -> Unit = {}) {
    val courses = Catalog.courses
    val doneLessons = store.completed.size
    val quizzesPassed = courses.count { c -> (store.quizBest[c.id] ?: 0) * 100 / c.quiz.size >= 70 }
    val upNext = courses.filterNot { store.isCourseComplete(it) }.take(3)
    val greeting = when (LocalTime.now().hour) { in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening" }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(Modifier.statusBarsPadding().padding(top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greeting, style = MaterialTheme.typography.bodyMedium, color = AppTheme.brand.textMuted)
                    Text(store.name.ifBlank { "Future Cloud Engineer" }, style = MaterialTheme.typography.headlineSmall)
                }
                StreakChip(store.activeStreak)
                Spacer(Modifier.width(4.dp))
                IconButton(onProgress) { Icon(Icons.Outlined.Insights, "Your progress", tint = MaterialTheme.colorScheme.primary) }
            }
        }
        item { HeroCard(store, nav) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(Icons.Outlined.CheckCircle, "$doneLessons/${Catalog.totalLessons}", "Lessons", AppTheme.brand.success, Modifier.weight(1f), onProgress)
                StatTile(Icons.Outlined.EmojiEvents, "$quizzesPassed/${courses.size}", "Quizzes passed", AppTheme.brand.warning, Modifier.weight(1f), onProgress)
                StatTile(Icons.Outlined.LocalFireDepartment, "${store.activeStreak}", "Day streak", Color(0xFFEF5A3C), Modifier.weight(1f), onProgress)
            }
        }
        item { Spacer(Modifier.height(4.dp)); SectionHeader("Up next", action = "Browse all", onAction = onExplore) }
        if (upNext.isEmpty()) {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Text("Path complete 🎉", style = MaterialTheme.typography.titleMedium)
                    Text("You've finished every course. Revisit quizzes to keep your knowledge sharp.", color = AppTheme.brand.textMuted)
                }
            }
        }
        items(upNext, key = { it.id }) { c ->
            CourseRow(c, store.courseProgress(c), store.isCourseComplete(c)) { nav.push("course/${c.id}") }
        }
        item { Spacer(Modifier.height(4.dp)); SectionHeader("Exam prep", action = "All exams", onAction = onExams) }
        item {
            LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(Exams.all, key = { it.id }) { e ->
                    Panel(Modifier.width(200.dp), onClick = { nav.push("exam/${e.id}") }) {
                        PlatformBadge(e.provider)
                        Spacer(Modifier.height(10.dp))
                        Text(e.code, style = MaterialTheme.typography.titleMedium)
                        Text(e.name, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(10.dp))
                        ThinProgress(store.examReadiness(e), color = e.provider.color, height = 5.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(store.examBest[e.id]?.let { "Best practice score $it%" } ?: "${e.questions.size} practice questions", style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(4.dp)); SectionHeader("Video lectures", action = "All ${Videos.all.size}", onAction = { nav.push("videos") }) }
        item {
            val next = Catalog.courses.flatMap { c -> Videos.forCourse(c).map { c to it } }.filterNot { store.isWatched(it.second) }
                .ifEmpty { Catalog.courses.flatMap { c -> Videos.forCourse(c).map { c to it } } }
            LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(next.take(8), key = { it.second.id }) { (c, v) ->
                    VideoCard(v, c.accent, store.isWatched(v), Modifier.width(250.dp)) { nav.push("video/${v.id}") }
                }
            }
        }
        item { Spacer(Modifier.height(4.dp)); SectionHeader("Hands-on projects", action = "All ${Projects.all.size}", onAction = onProjects) }
        item {
            val featured = Projects.all.filter { store.projectProgress(it).let { p -> p > 0f && p < 1f } } +
                Projects.all.filter { store.projectProgress(it) == 0f }
            LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(featured.take(6), key = { it.id }) { p -> ProjectCard(p, store) { nav.push("project/${p.id}") } }
            }
        }
        item { Spacer(Modifier.height(4.dp)); SectionHeader("Learning phases") }
        item {
            LazyRow(
                Modifier.bleed(20.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(Track.entries) { t -> TrackCard(t, store, onClick = onExplore) }
            }
        }
    }
}

@Composable
private fun StreakChip(days: Int) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFEF5A3C).copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.LocalFireDepartment, null, tint = Color(0xFFEF5A3C), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("$days", style = MaterialTheme.typography.labelLarge, color = Color(0xFFEF5A3C))
    }
}

@Composable
private fun HeroCard(store: ProgressStore, nav: Navigator) {
    val last = store.lastLesson?.let { Catalog.findLesson(it) }
    val course = last?.first ?: Catalog.courses.firstOrNull { !store.isCourseComplete(it) } ?: Catalog.courses.first()
    val lesson = last?.second
        ?: course.lessons.firstOrNull { !store.isDone(course, it) } ?: course.lessons.first()
    val overall = store.completed.size.toFloat() / Catalog.totalLessons
    val brand = AppTheme.brand

    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(brand.heroStart, brand.heroEnd)))
            .clickable { nav.push("course/${course.id}"); nav.push("lesson/${course.id}/${lesson.id}") }
            .padding(20.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Eyebrow(if (last != null) "Continue learning" else "Start your path", Color(0xFF9DB8E8))
                    Spacer(Modifier.height(6.dp))
                    Text(course.title, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(lesson.title, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFC7D5EE), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(12.dp))
                ProgressRing(overall, 64.dp, 6.dp, Color(0xFF5EA0FF), track = Color.White.copy(alpha = 0.14f)) {
                    Text("${(overall * 100).toInt()}%", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.PlayCircle, null, tint = brand.heroStart, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (last != null) "Resume lesson" else "Begin", color = brand.heroStart, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.weight(1f))
                Text("${lesson.minutes} min read", color = Color(0xFF9DB8E8), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun StatTile(icon: ImageVector, value: String, label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Panel(modifier, onClick = onClick, padding = PaddingValues(12.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun TrackCard(track: Track, store: ProgressStore, onClick: () -> Unit) {
    val cs = Catalog.courses.filter { it.track == track }
    val total = cs.sumOf { it.lessons.size }
    val done = cs.sumOf { c -> c.lessons.count { store.isDone(c, it) } }
    Panel(Modifier.width(220.dp), onClick = onClick) {
        Row { cs.take(4).forEach { c -> IconBadge(c.icon, c.accent, 30.dp); Spacer(Modifier.width(6.dp)) } }
        Spacer(Modifier.height(12.dp))
        Text(track.title, style = MaterialTheme.typography.titleMedium)
        Text(track.blurb, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted, minLines = 2, maxLines = 2)
        Spacer(Modifier.height(12.dp))
        ThinProgress(if (total == 0) 0f else done.toFloat() / total, height = 5.dp)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${cs.size} modules · $done/$total lessons", style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ProjectCard(p: Project, store: ProgressStore, onClick: () -> Unit) {
    val progress = store.projectProgress(p)
    Panel(Modifier.width(240.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(p.icon, p.accent, 40.dp)
            Spacer(Modifier.weight(1f))
            Pill(p.level.label, levelColor(p.level))
        }
        Spacer(Modifier.height(12.dp))
        Text("PROJECT ${p.number.toString().padStart(2, '0')}", style = MaterialTheme.typography.labelSmall, color = p.accent)
        Text(p.title, style = MaterialTheme.typography.titleMedium, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(10.dp))
        if (progress > 0f) ThinProgress(progress, color = p.accent, height = 5.dp)
        else Text("~${p.hours}h · ${p.steps.size} steps", style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted)
    }
}
