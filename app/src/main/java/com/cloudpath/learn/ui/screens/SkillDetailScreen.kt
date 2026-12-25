package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.*
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillDetailScreen(skillId: String, store: ProgressStore, nav: Navigator) {
    val s = Skills.byId(skillId)
    val brand = AppTheme.brand
    val level = store.rating(s)
    val courses = s.courseIds.map { Catalog.course(it) }
    val projects = s.projectIds.map { Projects.byId(it) }
    val videos = courses.flatMap { Videos.forCourse(it).filterNot { v -> v.fullCourse } }.take(3)
    val levelDescriptions = listOf("I haven't used this yet.") + s.levels

    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar("Skill", nav::pop) }) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    IconBadge(s.icon, s.accent, 60.dp)
                    Spacer(Modifier.height(16.dp))
                    Eyebrow(s.category.title, s.accent)
                    Spacer(Modifier.height(4.dp))
                    Text(s.name, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(s.summary, style = MaterialTheme.typography.bodyLarge, color = brand.textMuted)
                }
            }
            item { Heading("Why it matters", Icons.Outlined.Lightbulb, s.accent) }
            item { Text(s.why, style = MaterialTheme.typography.bodyLarge) }

            item { Heading("Rate your level", Icons.Outlined.Speed, s.accent) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Proficiency.entries.forEachIndexed { i, p ->
                        val sel = p == level
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) s.accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) s.accent else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { store.rate(s, p) },
                        ) {
                            Row(Modifier.padding(14.dp)) {
                                Box(
                                    Modifier.padding(top = 2.dp).size(20.dp).clip(CircleShape)
                                        .border(2.dp, if (sel) s.accent else MaterialTheme.colorScheme.outline, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) { if (sel) Box(Modifier.size(10.dp).clip(CircleShape).background(s.accent)) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(p.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                        if (i > 0) LevelMeter(p, s.accent)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(levelDescriptions[i], style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                                }
                            }
                        }
                    }
                }
            }
            if (courses.isNotEmpty() || projects.isNotEmpty()) item {
                val ev = store.skillEvidence(s)
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(ev, 48.dp, 5.dp, s.accent) { Text("${(ev * 100).toInt()}%", style = MaterialTheme.typography.labelMedium) }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Evidence from your work", style = MaterialTheme.typography.titleSmall)
                            Text("Lessons and project steps completed in the courses and projects below.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                        }
                    }
                }
            }

            item { Heading("How to apply it on the job", Icons.Outlined.Work, s.accent) }
            items(s.onTheJob) { sc ->
                Panel(Modifier.fillMaxWidth()) {
                    Eyebrow("Situation", brand.textMuted)
                    Text(sc.situation, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        Box(Modifier.width(3.dp).heightIn(min = 20.dp).fillMaxHeight().clip(RoundedCornerShape(50)).background(s.accent))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Eyebrow("What you do", s.accent)
                            Text(sc.approach, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item { Heading("Practise it", Icons.Outlined.FitnessCenter, s.accent) }
            item { BlockView(Block.Bullets(s.practice)) }

            item { Heading("Tools you'll use", Icons.Outlined.Handyman, s.accent) }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.tools.forEach { t ->
                        Text(
                            t, style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface).padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            item { Heading("Show it to employers", Icons.Outlined.Badge, s.accent) }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Eyebrow("Example CV bullet", s.accent)
                    Spacer(Modifier.height(6.dp))
                    Text("“${s.cvBullet}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
                    Spacer(Modifier.height(8.dp))
                    Text("Formula: action verb + what you built + tools + measurable result. Use your own numbers from the projects.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Eyebrow("Interview questions to prepare", s.accent)
                    Spacer(Modifier.height(6.dp))
                    s.interview.forEach { q ->
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Icon(Icons.Outlined.QuestionAnswer, null, tint = s.accent, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(q, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Answer with a real example from a project: what you did, why, and the result.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                }
            }

            if (courses.isNotEmpty() || projects.isNotEmpty() || videos.isNotEmpty()) {
                item { Heading("Build this skill in CloudPath", Icons.AutoMirrored.Outlined.MenuBook, s.accent) }
                items(courses, key = { "c-${it.id}" }) { c ->
                    LinkRow(c.icon, c.accent, c.title, "${c.label} · ${(store.courseProgress(c) * 100).toInt()}% complete") { nav.push("course/${c.id}") }
                }
                items(projects, key = { "p-${it.id}" }) { p ->
                    LinkRow(p.icon, p.accent, p.title, "Project ${p.number} · ${(store.projectProgress(p) * 100).toInt()}% complete") { nav.push("project/${p.id}") }
                }
                items(videos, key = { "v-${it.id}" }) { v -> VideoRow(v, s.accent, store.isWatched(v)) { nav.push("video/${v.id}") } }
            }
        }
    }
}

@Composable
private fun Heading(text: String, icon: ImageVector, tint: Color) {
    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LinkRow(icon: ImageVector, accent: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick, padding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, accent, 36.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = AppTheme.brand.textMuted)
        }
    }
}
