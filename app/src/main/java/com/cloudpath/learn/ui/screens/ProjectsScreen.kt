package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Level
import com.cloudpath.learn.data.Project
import com.cloudpath.learn.data.Projects
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun ProjectsScreen(store: ProgressStore, nav: Navigator) {
    var filter by rememberSaveable { mutableStateOf("All") }
    val brand = AppTheme.brand
    val all = Projects.all
    val list = all.filter { p ->
        when (filter) {
            "All" -> true
            "In progress" -> store.projectProgress(p).let { it > 0f && it < 1f }
            "Completed" -> store.isProjectComplete(p)
            else -> p.level.name == filter
        }
    }
    val totalSteps = all.sumOf { it.steps.size }
    val doneSteps = store.projectSteps.size
    val completed = store.projectsCompleted()

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 16.dp)) {
                Text("Projects", style = MaterialTheme.typography.headlineSmall)
                Text("${all.size} hands-on builds for your portfolio", style = MaterialTheme.typography.bodyMedium, color = brand.textMuted)
            }
        }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(completed.toFloat() / all.size, 56.dp, 6.dp, brand.success) {
                        Text("$completed", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("$completed of ${all.size} projects shipped", style = MaterialTheme.typography.titleSmall)
                        Text("$doneSteps / $totalSteps build steps checked off", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                        Spacer(Modifier.height(8.dp))
                        ThinProgress(doneSteps.toFloat() / totalSteps, color = brand.success, height = 5.dp)
                    }
                }
            }
        }
        item {
            val filters = listOf("All", "In progress", "Completed") + Level.entries.map { it.name }
            LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(filter == f, { filter = f }, { Text(f) }, shape = RoundedCornerShape(50))
                }
            }
        }
        if (list.isEmpty()) item {
            Text(
                if (filter == "In progress") "No projects in progress. Open one and tick off its first step."
                else "Nothing here yet.",
                color = brand.textMuted, modifier = Modifier.padding(vertical = 24.dp),
            )
        }
        items(list, key = { it.id }) { p -> ProjectRow(p, store) { nav.push("project/${p.id}") } }
    }
}

@Composable
fun ProjectRow(p: Project, store: ProgressStore, onClick: () -> Unit) {
    val brand = AppTheme.brand
    val progress = store.projectProgress(p)
    val complete = store.isProjectComplete(p)
    Panel(Modifier.fillMaxWidth(), onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconBadge(p.icon, p.accent, 48.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("PROJECT ${p.number.toString().padStart(2, '0')}", style = MaterialTheme.typography.labelSmall, color = p.accent)
                Text(p.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(p.tagline, style = MaterialTheme.typography.bodySmall, color = brand.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.level.label, style = MaterialTheme.typography.bodySmall, color = levelColor(p.level), fontWeight = FontWeight.SemiBold)
                    Dot()
                    MetaRow(Icons.Outlined.Schedule, "~${p.hours}h")
                    Dot()
                    MetaRow(Icons.Outlined.Checklist, "${p.steps.size} steps")
                }
                if (progress > 0f) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThinProgress(progress, Modifier.weight(1f), color = if (complete) brand.success else p.accent, height = 5.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(if (complete) "Done" else "${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                    }
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
        }
    }
}
