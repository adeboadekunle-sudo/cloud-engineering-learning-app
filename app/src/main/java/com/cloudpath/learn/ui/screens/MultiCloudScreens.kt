package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.*
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

private fun cliLabel(p: Platform, cmd: String) = when {
    cmd.trimStart().startsWith("provider") || cmd.trimStart().startsWith("resource") || cmd.trimStart().startsWith("terraform {") -> "hcl"
    cmd.trimStart().startsWith("- uses") -> "yaml"
    else -> when (p) { Platform.AWS -> "aws"; Platform.Azure -> "az"; Platform.GCP -> "gcloud" }
}

/* ---------------- Lab ---------------- */

@Composable
fun LabScreen(moduleId: String, store: ProgressStore, nav: Navigator) {
    val lab = Labs.forModule(moduleId) ?: return
    val module = Catalog.course(moduleId)
    val brand = AppTheme.brand
    var platform by rememberSaveable { mutableStateOf(store.platform) }
    val next = lab.steps.indices.firstOrNull { !store.isLabStepDone(lab, it) }
    val progress = store.labProgress(lab)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DetailTopBar("Hands-on lab · ${module.label}", nav::pop) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Button(
                        onClick = { if (next != null) store.setLabStep(lab, next, true) else nav.pop() },
                        modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = if (next == null) ButtonDefaults.buttonColors(containerColor = brand.success) else ButtonDefaults.buttonColors(),
                    ) { Text(if (next != null) "Complete step ${next + 1} · ${lab.steps[next].title}" else "Lab complete · back to module", maxLines = 1) }
                }
            }
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Column {
                    IconBadge(Icons.Outlined.Science, module.accent, 56.dp)
                    Spacer(Modifier.height(14.dp))
                    Eyebrow("${module.label} · ${module.title}", module.accent)
                    Spacer(Modifier.height(4.dp))
                    Text(lab.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(lab.objective, style = MaterialTheme.typography.bodyLarge, color = brand.textMuted)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("~${lab.minutes} min", brand.textMuted)
                        Pill("${lab.steps.size} steps", brand.textMuted)
                        if (progress > 0f) Pill("${(progress * 100).toInt()}% done", brand.success)
                    }
                }
            }
            item {
                Text("Choose your platform", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                PlatformSelector(platform) { platform = it }
            }
            item { BlockView(Block.Tip("Use a sandbox with a budget alert (Module 2). Commands use placeholders like <SUBNET_ID> – replace them with your values. Clean up when you finish.", "Before you start")) }
            itemsIndexed(lab.steps) { i, step ->
                val done = store.isLabStepDone(lab, i)
                val cmd = step.commands[platform]
                Panel(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                    Row {
                        Box(Modifier.clip(CircleShape).clickable { store.setLabStep(lab, i, !done) }) { StepCircle(i + 1, done) }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(step.title, style = MaterialTheme.typography.titleSmall, color = if (done) brand.textMuted else MaterialTheme.colorScheme.onSurface)
                            if (step.detail.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(step.detail, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    if (cmd != null) {
                        Spacer(Modifier.height(12.dp))
                        BlockView(Block.Code(cmd, cliLabel(platform, cmd)))
                    } else if (step.commands.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("On ${platform.label}, do this step in the console.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Text("Deliverables", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    lab.deliverables.forEach { d ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Icon(Icons.Outlined.CheckBox, null, tint = brand.success, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(d, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            lab.cleanup[platform]?.let { c ->
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.DeleteSweep, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Clean up on ${platform.short}", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(c, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

/* ---------------- Comparison sheets ---------------- */

@Composable
fun CompareScreen(store: ProgressStore, nav: Navigator) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val q = query.trim().lowercase()
    val rows = Comparisons.capabilities.filter { c ->
        (category == null || c.category == category) &&
            (q.isEmpty() || listOf(c.name, c.aws, c.azure, c.gcp, c.category).any { it.lowercase().contains(q) })
    }
    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar("Comparison sheets", nav::pop) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("${Comparisons.capabilities.size} capabilities mapped across AWS, Azure and Google Cloud – with how they differ in behaviour and design.",
                    style = MaterialTheme.typography.bodyMedium, color = AppTheme.brand.textMuted)
                Spacer(Modifier.height(12.dp))
                SearchField(query, { query = it }, "Search any service, e.g. Lambda")
                Spacer(Modifier.height(10.dp))
                Text("Highlight", style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted)
                Spacer(Modifier.height(4.dp))
                PlatformSelector(store.platform) { store.choosePlatform(it) }
                Spacer(Modifier.height(10.dp))
                LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(category == null, { category = null }, { Text("All") }, shape = RoundedCornerShape(50)) }
                    items(Comparisons.categories) { c -> FilterChip(category == c, { category = if (category == c) null else c }, { Text(c) }, shape = RoundedCornerShape(50)) }
                }
            }
            if (rows.isEmpty()) item { Text("No matches.", color = AppTheme.brand.textMuted, modifier = Modifier.padding(vertical = 24.dp)) }
            rows.groupBy { it.category }.forEach { (cat, list) ->
                item(key = "h-$cat") { Box(Modifier.padding(top = 6.dp)) { Eyebrow(cat, MaterialTheme.colorScheme.primary) } }
                items(list, key = { it.id }) { c -> CapabilityCard(c, highlight = store.platform) }
            }
        }
    }
}

/* ---------------- CLI cheat sheet ---------------- */

@Composable
fun CliSheetScreen(store: ProgressStore, nav: Navigator) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar("CLI cheat sheet", nav::pop) }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("Everyday tasks with aws, az and gcloud.", style = MaterialTheme.typography.bodyMedium, color = AppTheme.brand.textMuted)
                Spacer(Modifier.height(10.dp))
                PlatformSelector(store.platform) { store.choosePlatform(it) }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Show all three side by side", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(showAll, { showAll = it })
                }
            }
            items(CliSheet.tasks, key = { it.task }) { t ->
                Panel(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                    Text(t.task, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    val platforms = if (showAll) Platform.entries else listOf(store.platform)
                    platforms.forEach { p ->
                        if (showAll) { PlatformBadge(p); Spacer(Modifier.height(4.dp)) }
                        BlockView(Block.Code(t.on(p), when (p) { Platform.AWS -> "aws"; Platform.Azure -> "az"; Platform.GCP -> "gcloud" }))
                        if (showAll) Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
