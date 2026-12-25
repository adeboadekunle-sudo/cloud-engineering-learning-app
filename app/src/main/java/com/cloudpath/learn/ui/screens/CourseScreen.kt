package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Videos
import com.cloudpath.learn.data.Labs
import com.cloudpath.learn.data.Platform
import com.cloudpath.learn.data.Comparisons
import com.cloudpath.learn.data.Exams
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Science
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun DetailTopBar(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
        Row(
            Modifier.statusBarsPadding().fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, modifier = Modifier.weight(1f))
            trailing()
        }
        HorizontalDivider(color = AppTheme.brand.divider)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CourseScreen(courseId: String, store: ProgressStore, nav: Navigator) {
    val c = Catalog.course(courseId)
    val progress = store.courseProgress(c)
    val doneCount = c.lessons.count { store.isDone(c, it) }
    val next = c.lessons.firstOrNull { !store.isDone(c, it) }
    val best = store.quizBest[c.id]
    val brand = AppTheme.brand

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DetailTopBar(if (c.number > 0) "Module overview" else "Course overview", nav::pop) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Button(
                        onClick = {
                            if (next != null) nav.push("lesson/${c.id}/${next.id}") else nav.push("quiz/${c.id}")
                        },
                        modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            when {
                                doneCount == 0 -> "Start course"
                                next != null -> "Continue · ${next.title}"
                                else -> if (best == null) "Take the assessment" else "Retake assessment"
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    IconBadge(c.icon, c.accent, 60.dp)
                    Spacer(Modifier.height(16.dp))
                    Eyebrow(if (c.number > 0) "${c.label} · ${c.track.title}" else c.track.title, c.accent)
                    Spacer(Modifier.height(4.dp))
                    Text(c.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(c.subtitle, style = MaterialTheme.typography.bodyLarge, color = brand.textMuted)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(c.level.label, levelColor(c.level))
                        Pill("${c.lessons.size} lessons", brand.textMuted)
                        Pill("${c.totalMinutes} min", brand.textMuted)
                        Pill("${Videos.forCourse(c).size} videos", brand.textMuted)
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(progress, 56.dp, 6.dp, if (progress >= 1f) brand.success else MaterialTheme.colorScheme.primary) {
                            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("$doneCount of ${c.lessons.size} lessons complete", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (best != null) (if (c.number > 0) "Best quiz score: " else "Best assessment score: ") + "$best/${c.quiz.size}" else if (c.number > 0) "Quiz not attempted yet" else "Assessment not attempted yet",
                                style = MaterialTheme.typography.bodySmall, color = brand.textMuted,
                            )
                        }
                    }
                }
            }
            if (c.awsServices.isNotEmpty()) item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AwsMark()
                        Spacer(Modifier.width(10.dp))
                        Text("AWS services covered", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text("${c.awsServices.size}", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        c.awsServices.forEach { svc ->
                            Text(
                                svc, style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(AwsOrange.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                    if (c.exam.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = brand.divider)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WorkspacePremium, null, tint = Color(0xFFCA8A04), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Helps you prepare for", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                                Text(c.exam, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            if (c.topics.isNotEmpty()) item {
                Panel(Modifier.fillMaxWidth()) {
                    Text("Detailed learning topics", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    c.topics.forEach { t ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Box(Modifier.padding(top = 8.dp, end = 10.dp).size(5.dp).clip(CircleShape).background(c.accent))
                            Text(t, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Labs.forModule(c.id)?.let { lab ->
                item {
                    val lp = store.labProgress(lab)
                    Panel(Modifier.fillMaxWidth(), onClick = { nav.push("lab/${c.id}") }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Outlined.Science, c.accent, 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Hands-on lab · ~${lab.minutes} min", c.accent)
                                Text(lab.title, style = MaterialTheme.typography.titleSmall)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Platform.entries.forEach { PlatformBadge(it) }
                            Spacer(Modifier.weight(1f))
                            Text(if (lp > 0f) "${(lp * 100).toInt()}% done" else "${lab.steps.size} steps", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                        }
                    }
                }
            }
            val moduleCaps = Comparisons.forModule(c)
            if (moduleCaps.isNotEmpty()) {
                item {
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Services across platforms", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("All sheets", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { nav.push("compare") }.padding(6.dp))
                    }
                }
                item {
                    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("Capability", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.1f))
                            Platform.entries.forEach { Box(Modifier.weight(1f)) { PlatformBadge(it) } }
                        }
                        moduleCaps.take(8).forEachIndexed { i, cap ->
                            if (i > 0) HorizontalDivider(color = brand.divider)
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(cap.name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.1f).padding(end = 6.dp))
                                Platform.entries.forEach { p -> Text(cap.on(p), style = MaterialTheme.typography.bodySmall, color = brand.textMuted, modifier = Modifier.weight(1f).padding(end = 6.dp)) }
                            }
                        }
                    }
                }
            }
            val exams = Exams.all.filter { c.id in it.moduleIds }
            if (exams.isNotEmpty()) item {
                Text("Prepares you for", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    exams.forEach { e ->
                        Row(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(e.provider.color.copy(alpha = 0.10f))
                                .clickable { nav.push("exam/${e.id}") }.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) { Text(e.code, style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
            item {
                Text("Skills you'll gain", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    c.skills.forEach { s ->
                        Text(
                            s, style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            val courseVideos = Videos.forCourse(c)
            if (courseVideos.isNotEmpty()) {
                item { Text("Video lectures", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
                item {
                    LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(courseVideos, key = { it.id }) { v ->
                            VideoCard(v, c.accent, store.isWatched(v), Modifier.width(250.dp)) { nav.push("video/${v.id}") }
                        }
                    }
                }
            }
            val careerSkills = com.cloudpath.learn.data.Skills.forCourse(c.id)
            if (careerSkills.isNotEmpty()) item {
                Text("Builds career skills", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    careerSkills.forEach { s -> SkillChip(s) { nav.push("skill/${s.id}") } }
                }
            }
            item { Text("Syllabus", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
            itemsIndexed(c.lessons, key = { _, l -> l.id }) { i, l ->
                val done = store.isDone(c, l)
                Panel(Modifier.fillMaxWidth(), onClick = { nav.push("lesson/${c.id}/${l.id}") }, padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StepCircle(i + 1, done)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(l.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            val vc = Videos.forLesson(c, l).size
                            MetaRow(Icons.Outlined.Schedule, "${l.minutes} min read" + if (vc > 0) " · $vc video" + (if (vc > 1) "s" else "") else "")
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
                    }
                }
            }
            item {
                val passed = best != null && best * 100 / c.quiz.size >= 70
                Panel(Modifier.fillMaxWidth(), onClick = { nav.push("quiz/${c.id}") }, padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Outlined.Quiz, if (passed) brand.success else brand.warning, 36.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (c.number > 0) "Module quiz" else "Course assessment", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${c.quiz.size} questions · pass mark 70%" + if (best != null) " · best ${best * 100 / c.quiz.size}%" else "",
                                style = MaterialTheme.typography.bodySmall, color = brand.textMuted,
                            )
                        }
                        if (passed) Pill("Passed", brand.success)
                        else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun StepCircle(n: Int, done: Boolean) {
    val brand = AppTheme.brand
    Box(
        Modifier.size(32.dp).clip(CircleShape)
            .background(if (done) brand.success else Color.Transparent)
            .border(1.5.dp, if (done) brand.success else MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (done) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
        else Text("$n", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = brand.textMuted)
    }
}
