package com.cloudpath.learn.ui.screens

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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Block
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.Projects
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Videos
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectDetailScreen(projectId: String, store: ProgressStore, nav: Navigator) {
    val p = Projects.byId(projectId)
    val brand = AppTheme.brand
    val progress = store.projectProgress(p)
    val nextStep = p.steps.indices.firstOrNull { !store.isStepDone(p, it) }
    val doneCount = p.steps.indices.count { store.isStepDone(p, it) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DetailTopBar("Project ${p.number.toString().padStart(2, '0')}", nav::pop) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Button(
                        onClick = { if (nextStep != null) store.setStep(p, nextStep, true) else nav.pop() },
                        modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = if (nextStep == null) ButtonDefaults.buttonColors(containerColor = brand.success) else ButtonDefaults.buttonColors(),
                    ) {
                        Text(
                            if (nextStep != null) "Complete step ${nextStep + 1} · ${p.steps[nextStep].title}"
                            else "Project shipped · back to projects",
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
                    IconBadge(p.icon, p.accent, 60.dp)
                    Spacer(Modifier.height(16.dp))
                    Eyebrow("Hands-on project ${p.number}", p.accent)
                    Spacer(Modifier.height(4.dp))
                    Text(p.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(p.tagline, style = MaterialTheme.typography.bodyLarge, color = brand.textMuted)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(p.level.label, levelColor(p.level))
                        Pill("~${p.hours} hours", brand.textMuted)
                        Pill("${p.steps.size} steps", brand.textMuted)
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(progress, 56.dp, 6.dp, if (progress >= 1f) brand.success else p.accent) {
                            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("$doneCount of ${p.steps.size} steps complete", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (progress >= 1f) "Shipped – add it to your portfolio!" else "Tick steps off as you build",
                                style = MaterialTheme.typography.bodySmall, color = brand.textMuted,
                            )
                        }
                    }
                }
            }
            item { SectionTitle("The brief", Icons.Outlined.Description) }
            item { Text(p.brief, style = MaterialTheme.typography.bodyLarge) }
            item { SectionTitle("Architecture", Icons.Outlined.AccountTree) }
            item { BlockView(Block.Code(p.architecture, "architecture")) }
            item { SectionTitle("Tech stack", Icons.Outlined.Layers) }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    p.stack.forEach { s ->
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
            if (p.equivalents.isNotBlank()) item { BlockView(Block.Tip(p.equivalents, "On other clouds")) }
            val skillsShown = com.cloudpath.learn.data.Skills.forProject(p.id)
            if (skillsShown.isNotEmpty()) {
                item { SectionTitle("Skills you'll demonstrate", Icons.Outlined.Psychology) }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        skillsShown.forEach { s -> SkillChip(s) { nav.push("skill/${s.id}") } }
                    }
                }
            }
            item { SectionTitle("You'll practise", Icons.Outlined.School) }
            item { BlockView(Block.Bullets(p.objectives)) }
            if (p.courseIds.isNotEmpty()) {
                item { SectionTitle("Recommended modules first", Icons.AutoMirrored.Outlined.MenuBook) }
                items(p.courseIds.sorted()) { cid ->
                    val c = Catalog.course(cid)
                    val cp = store.courseProgress(c)
                    Panel(Modifier.fillMaxWidth(), onClick = { nav.push("course/$cid") }, padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(c.icon, c.accent, 34.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(c.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (store.isCourseComplete(c)) Pill("Done", brand.success)
                            else Text("${(cp * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
                        }
                    }
                }
            }
            val related = Videos.forProject(p)
            if (related.isNotEmpty()) {
                item { SectionTitle("Watch before you build", Icons.Outlined.OndemandVideo) }
                items(related, key = { "v-${it.id}" }) { v -> VideoRow(v, p.accent, store.isWatched(v)) { nav.push("video/${v.id}") } }
            }
            item { SectionTitle("Build steps", Icons.Outlined.Construction) }
            itemsIndexed(p.steps) { i, step ->
                val done = store.isStepDone(p, i)
                Panel(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                    Row {
                        Box(Modifier.clip(CircleShape).clickable { store.setStep(p, i, !done) }) { StepCircle(i + 1, done) }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(step.title, style = MaterialTheme.typography.titleSmall, color = if (done) brand.textMuted else MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(4.dp))
                            Text(step.detail, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (step.code != null) {
                        Spacer(Modifier.height(12.dp))
                        BlockView(Block.Code(step.code, step.codeLabel))
                    }
                }
            }
            item { SectionTitle("Done when…", Icons.Outlined.Verified) }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    p.acceptance.forEach { a ->
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Icon(Icons.Outlined.CheckBox, null, tint = brand.success, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(a, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item { SectionTitle("Stretch goals", Icons.AutoMirrored.Outlined.TrendingUp) }
            item { BlockView(Block.Bullets(p.stretch)) }
        }
    }
}

@Composable
private fun SectionTitle(text: String, icon: ImageVector, tint: Color = MaterialTheme.colorScheme.primary) {
    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    }
}
