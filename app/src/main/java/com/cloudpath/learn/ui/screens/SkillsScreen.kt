package com.cloudpath.learn.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.*
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun SkillsScreen(store: ProgressStore, nav: Navigator) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 16.dp)) {
                Text("Skills", style = MaterialTheme.typography.headlineSmall)
                Text("What employers look for – and how to apply it", style = MaterialTheme.typography.bodyMedium, color = AppTheme.brand.textMuted)
                Spacer(Modifier.height(14.dp))
                Segmented(listOf("Skills framework", "Career playbook"), tab) { tab = it }
            }
        }
        if (tab == 0) skillsFramework(store, nav) else careerPlaybook(nav)
    }
}

@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp),
    ) {
        options.forEachIndexed { i, o ->
            val sel = i == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                    .background(if (sel) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(i) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(o, style = MaterialTheme.typography.labelLarge, color = if (sel) MaterialTheme.colorScheme.onSurface else AppTheme.brand.textMuted)
            }
        }
    }
}

/** Four-segment proficiency meter. */
@Composable
fun LevelMeter(level: Proficiency, color: Color, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        (1..3).forEach { i ->
            Box(
                Modifier.width(18.dp).height(6.dp).clip(RoundedCornerShape(50))
                    .background(if (level.ordinal >= i) color else MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.skillsFramework(store: ProgressStore, nav: Navigator) {
    item {
        val brand = AppTheme.brand
        val rated = Skills.all.count { store.rating(it) != Proficiency.None }
        val evidence = Skills.all.map { store.skillEvidence(it) }.average().toFloat()
        Panel(Modifier.fillMaxWidth()) {
            Text("Your skills profile", style = MaterialTheme.typography.titleMedium)
            Text("Rate yourself on each skill, then back it up with evidence from courses and projects.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
            Spacer(Modifier.height(14.dp))
            // Distribution bar of self-ratings
            val counts = Proficiency.entries.associateWith { p -> Skills.all.count { store.rating(it) == p } }
            val colors = mapOf(
                Proficiency.None to MaterialTheme.colorScheme.surfaceVariant,
                Proficiency.Foundational to Color(0xFF93B4F5),
                Proficiency.Working to MaterialTheme.colorScheme.primary,
                Proficiency.Advanced to brand.success,
            )
            Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50))) {
                Proficiency.entries.forEach { p -> val n = counts[p] ?: 0; if (n > 0) Box(Modifier.weight(n.toFloat()).fillMaxHeight().background(colors[p]!!)) }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Proficiency.entries.drop(1).forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(colors[p]!!))
                        Spacer(Modifier.width(4.dp))
                        Text("${p.label} ${counts[p]}", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = brand.divider)
            Spacer(Modifier.height(12.dp))
            Row {
                Column(Modifier.weight(1f)) {
                    Text("$rated / ${Skills.all.size}", style = MaterialTheme.typography.titleLarge)
                    Text("skills self-assessed", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                }
                Column(Modifier.weight(1f)) {
                    Text("${(evidence * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
                    Text("evidence from your work", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                }
            }
        }
    }
    SkillCategory.entries.forEach { cat ->
        item(key = "cat-${cat.name}") {
            Column(Modifier.padding(top = 8.dp)) {
                Eyebrow(cat.title, MaterialTheme.colorScheme.primary)
                Text(cat.blurb, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
            }
        }
        items(Skills.all.filter { it.category == cat }, key = { it.id }) { s -> SkillRow(s, store) { nav.push("skill/${s.id}") } }
    }
}

@Composable
fun SkillRow(s: Skill, store: ProgressStore, onClick: () -> Unit) {
    val brand = AppTheme.brand
    val level = store.rating(s)
    val ev = store.skillEvidence(s)
    Panel(Modifier.fillMaxWidth(), onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(s.icon, s.accent, 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(s.summary, style = MaterialTheme.typography.bodySmall, color = brand.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LevelMeter(level, s.accent)
                    Spacer(Modifier.width(8.dp))
                    Text(level.label, style = MaterialTheme.typography.labelMedium, color = if (level == Proficiency.None) brand.textMuted else s.accent)
                    Spacer(Modifier.weight(1f))
                    if (s.courseIds.isNotEmpty() || s.projectIds.isNotEmpty())
                        Text("Evidence ${(ev * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                }
            }
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun androidx.compose.foundation.lazy.LazyListScope.careerPlaybook(nav: Navigator) {
    item { SectionHeader("Roles you can target", Modifier.padding(top = 4.dp)) }
    items(Career.roles, key = { it.title }) { r ->
        Panel(Modifier.fillMaxWidth()) {
            Text(r.title, style = MaterialTheme.typography.titleMedium)
            Text(r.summary, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
            Spacer(Modifier.height(8.dp))
            r.dayToDay.forEach { d ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    Box(Modifier.padding(top = 8.dp, end = 10.dp).size(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    Text(d, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Key skills", style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                r.skillIds.map { Skills.byId(it) }.forEach { s -> SkillChip(s) { nav.push("skill/${s.id}") } }
            }
        }
    }
    item { SectionHeader("Certification paths", Modifier.padding(top = 8.dp)) }
    items(Career.certTracks, key = { it.provider }) { t ->
        Panel(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WorkspacePremium, null, tint = Color(0xFFCA8A04), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(t.provider, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            t.steps.forEachIndexed { i, (name, note) ->
                Row(Modifier.padding(vertical = 5.dp)) {
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text("${i + 1}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(name, style = MaterialTheme.typography.titleSmall)
                        Text(note, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
                    }
                }
            }
        }
    }
    item {
        Text(
            "Certification names and exam versions change – check the provider's site before booking.",
            style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted,
        )
    }
    item { SectionHeader("Put your skills to work", Modifier.padding(top = 8.dp)) }
    items(Career.guides, key = { it.title }) { g -> GuidePanel(g) }
}

@Composable
private fun GuidePanel(g: GuideSection) {
    var open by rememberSaveable(g.title) { mutableStateOf(false) }
    Panel(Modifier.fillMaxWidth().animateContentSize(), onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(g.title, style = MaterialTheme.typography.titleMedium)
                Text(g.intro, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
            }
            Icon(if (open) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, if (open) "Collapse" else "Expand", tint = AppTheme.brand.textMuted)
        }
        if (open) {
            Spacer(Modifier.height(10.dp))
            g.points.forEachIndexed { i, pt ->
                Row(Modifier.padding(vertical = 4.dp)) {
                    Text("${i + 1}.", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(24.dp))
                    Text(pt, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SkillChip(s: Skill, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(s.accent.copy(alpha = 0.10f)).clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(s.icon, null, tint = s.accent, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(s.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
