package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Track
import com.cloudpath.learn.data.Projects
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

private data class Badge(val title: String, val icon: ImageVector, val color: Color, val earned: Boolean)

@Composable
fun ProgressScreen(store: ProgressStore, nav: Navigator, embedded: Boolean = false) {
    val courses = Catalog.courses
    val brand = AppTheme.brand
    val overall = store.completed.size.toFloat() / Catalog.totalLessons
    val passed = courses.count { c -> (store.quizBest[c.id] ?: 0) * 100 / c.quiz.size >= 70 }
    val minutes = courses.sumOf { c -> c.lessons.filter { store.isDone(c, it) }.sumOf { it.minutes } }
    var showReset by remember { mutableStateOf(false) }
    var nameDraft by remember(store.name) { mutableStateOf(store.name) }

    fun trackDone(t: Track) = courses.filter { it.track == t }.all { store.isCourseComplete(it) }
    val badges = listOf(
        Badge("First lesson", Icons.Outlined.RocketLaunch, Color(0xFF2F6FED), store.completed.isNotEmpty()),
        Badge("Quiz passed", Icons.Outlined.Verified, Color(0xFF12A150), passed > 0),
        Badge("3-day streak", Icons.Outlined.LocalFireDepartment, Color(0xFFEF5A3C), store.activeStreak >= 3),
        Badge("Foundations", Icons.Outlined.School, Color(0xFF0F9D8A), trackDone(Track.Foundations)),
        Badge("Halfway there", Icons.Outlined.Flag, Color(0xFFE08A00), overall >= 0.5f),
        Badge("Infrastructure", Icons.Outlined.Lan, Color(0xFF5B5BD6), trackDone(Track.Infrastructure)),
        Badge("Automator", Icons.Outlined.PrecisionManufacturing, Color(0xFF7B42BC), trackDone(Track.Automation)),
        Badge("First build", Icons.Outlined.Construction, Color(0xFF0EA5E9), store.projectsCompleted() >= 1),
        Badge("5 projects", Icons.Outlined.Handyman, Color(0xFFDB2777), store.projectsCompleted() >= 5),
        Badge("Quiz master", Icons.Outlined.EmojiEvents, Color(0xFFEAB308), passed == courses.size),
        Badge("Capstone", Icons.Outlined.MilitaryTech, Color(0xFFB45309), store.isProjectComplete(Projects.byId("capstone"))),
        Badge("Cloud Engineer", Icons.Outlined.WorkspacePremium, Color(0xFFCA8A04), courses.all { store.isCourseComplete(it) }),
    )

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(if (embedded) Modifier.padding(top = 16.dp, bottom = 4.dp) else Modifier.statusBarsPadding().padding(top = 16.dp, bottom = 4.dp)) {
                if (!embedded) Text("Your progress", style = MaterialTheme.typography.headlineSmall)
                Text("Multi-cloud engineer path · AWS · Azure · Google Cloud", style = MaterialTheme.typography.bodyMedium, color = brand.textMuted)
            }
        }
        item {
            Panel(Modifier.fillMaxWidth(), padding = PaddingValues(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(overall, 104.dp, 10.dp, MaterialTheme.colorScheme.primary) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${(overall * 100).toInt()}%", style = MaterialTheme.typography.headlineSmall)
                            Text("complete", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                        }
                    }
                    Spacer(Modifier.width(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatLine("Lessons", "${store.completed.size} / ${Catalog.totalLessons}")
                        StatLine("Module quizzes passed", "$passed / ${courses.size}")
                        StatLine("Labs completed", "${com.cloudpath.learn.data.Labs.all.count { store.labProgress(it) >= 1f }} / ${com.cloudpath.learn.data.Labs.all.size}")
                        StatLine("Videos watched", "${com.cloudpath.learn.data.Videos.all.count { store.isWatched(it) }} / ${com.cloudpath.learn.data.Videos.all.size}")
                        StatLine("Projects shipped", "${store.projectsCompleted()} / ${Projects.all.size}")
                        StatLine("Study time", "${minutes / 60}h ${minutes % 60}m")
                        StatLine("Current streak", "${store.activeStreak} day" + if (store.activeStreak == 1) "" else "s")
                    }
                }
            }
        }
        item { SectionHeader("Achievements", Modifier.padding(top = 8.dp)) }
        item {
            Panel(Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                badges.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { b ->
                            Column(
                                Modifier.weight(1f).padding(vertical = 8.dp).alpha(if (b.earned) 1f else 0.35f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier.size(48.dp).clip(CircleShape).background(if (b.earned) b.color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center,
                                ) { Icon(b.icon, null, tint = if (b.earned) b.color else brand.textMuted, modifier = Modifier.size(24.dp)) }
                                Spacer(Modifier.height(6.dp))
                                Text(b.title, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
        item { SectionHeader("Exam readiness", Modifier.padding(top = 8.dp)) }
        items(com.cloudpath.learn.data.Exams.all, key = { "ex-" + it.id }) { e ->
            Panel(Modifier.fillMaxWidth(), onClick = { nav.push("exam/${e.id}") }, padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlatformBadge(e.provider)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.code, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        ThinProgress(store.examReadiness(e), color = e.provider.color, height = 5.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(store.examBest[e.id]?.let { "Best $it%" } ?: "No attempt", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                }
            }
        }
        item { SectionHeader("Modules", Modifier.padding(top = 8.dp)) }
        items(courses, key = { it.id }) { c ->
            val p = store.courseProgress(c)
            val best = store.quizBest[c.id]
            Panel(Modifier.fillMaxWidth(), onClick = { nav.push("course/${c.id}") }, padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(c.icon, c.accent, 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        ThinProgress(p, color = if (store.isCourseComplete(c)) brand.success else c.accent, height = 5.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${(p * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                        Text(if (best != null) "Quiz ${best * 100 / c.quiz.size}%" else "Quiz –", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                    }
                }
            }
        }
        item { SectionHeader("Skills profile", Modifier.padding(top = 8.dp)) }
        item {
            val sk = com.cloudpath.learn.data.Skills.all
            Panel(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                sk.sortedByDescending { store.skillEvidence(it) + store.rating(it).ordinal }.take(6).forEach { s ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { nav.push("skill/${s.id}") }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(s.icon, null, tint = s.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(s.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1)
                        LevelMeter(store.rating(s), s.accent)
                        Spacer(Modifier.width(10.dp))
                        Text("${(store.skillEvidence(s) * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = brand.textMuted, modifier = Modifier.width(36.dp))
                    }
                }
                Text("Bars = your self-rating · % = evidence from completed lessons and project steps", style = MaterialTheme.typography.bodySmall, color = brand.textMuted, modifier = Modifier.padding(top = 6.dp))
            }
        }
        item { SectionHeader("Projects", Modifier.padding(top = 8.dp)) }
        items(Projects.all.filter { store.projectProgress(it) > 0f }, key = { it.id }) { p ->
            ProjectRow(p, store) { nav.push("project/${p.id}") }
        }
        if (Projects.all.none { store.projectProgress(it) > 0f }) item {
            Text("No projects started yet – find them in the Projects tab.", style = MaterialTheme.typography.bodyMedium, color = brand.textMuted)
        }
        item { SectionHeader("Settings", Modifier.padding(top = 8.dp)) }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Text("Preferred platform", style = MaterialTheme.typography.titleSmall)
                Text("Labs and comparisons open on this cloud first.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                Spacer(Modifier.height(8.dp))
                PlatformSelector(store.platform) { store.choosePlatform(it) }
                Spacer(Modifier.height(16.dp))
                Text("Display name", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        nameDraft, { nameDraft = it.take(30) }, Modifier.weight(1f),
                        placeholder = { Text("Your name") }, singleLine = true, shape = RoundedCornerShape(10.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton({ store.updateName(nameDraft) }, enabled = nameDraft.trim() != store.name, shape = RoundedCornerShape(10.dp)) { Text("Save") }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = brand.divider)
                Spacer(Modifier.height(8.dp))
                TextButton({ showReset = true }, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Outlined.RestartAlt, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset all progress", color = MaterialTheme.colorScheme.error)
                }
            }
        }
        item {
            Text(
                "CloudPath 2.0 · A 16-module multi-cloud curriculum for AWS, Microsoft Azure and Google Cloud. All product names are trademarks of their owners; CloudPath is not affiliated with Amazon, Microsoft or Google.",
                style = MaterialTheme.typography.bodySmall, color = brand.textMuted, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }

    if (showReset) AlertDialog(
        onDismissRequest = { showReset = false },
        title = { Text("Reset progress?") },
        text = { Text("This clears completed lessons, assessment scores and your streak. This can't be undone.") },
        confirmButton = { TextButton({ store.reset(); showReset = false }) { Text("Reset", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton({ showReset = false }) { Text("Cancel") } },
        shape = RoundedCornerShape(16.dp),
    )
}

@Composable
private fun StatLine(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
