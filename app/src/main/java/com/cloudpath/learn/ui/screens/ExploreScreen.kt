package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.Level
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Track
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun ExploreScreen(store: ProgressStore, nav: Navigator) {
    var query by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf<String?>(null) }
    val q = query.trim().lowercase()
    val filtered = Catalog.courses.filter { c ->
        (level == null || c.level.name == level) &&
            (q.isEmpty() || c.title.lowercase().contains(q) || c.subtitle.lowercase().contains(q) ||
                c.skills.any { it.lowercase().contains(q) } || c.lessons.any { it.title.lowercase().contains(q) })
    }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 16.dp)) {
                Text("Learn", style = MaterialTheme.typography.headlineSmall)
                Text("${Catalog.courses.size} modules · ${Catalog.totalLessons} lessons · AWS, Azure & Google Cloud", color = AppTheme.brand.textMuted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                SearchField(query, { query = it }, "Search courses, topics, skills")
                Spacer(Modifier.height(12.dp))
                LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(level == null, { level = null }, label = { Text("All levels") }, shape = RoundedCornerShape(50)) }
                    items(Level.entries) { l ->
                        FilterChip(level == l.name, { level = if (level == l.name) null else l.name }, label = { Text(l.label) }, shape = RoundedCornerShape(50))
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShortcutCard(Icons.AutoMirrored.Outlined.CompareArrows, "Comparison sheets", "${com.cloudpath.learn.data.Comparisons.capabilities.size} services mapped", androidx.compose.ui.graphics.Color(0xFF8C4FFF), Modifier.weight(1f)) { nav.push("compare") }
                ShortcutCard(Icons.Outlined.Terminal, "CLI cheat sheet", "aws · az · gcloud", androidx.compose.ui.graphics.Color(0xFFE08A00), Modifier.weight(1f)) { nav.push("cli") }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShortcutCard(Icons.Outlined.OndemandVideo, "Video library", "${com.cloudpath.learn.data.Videos.all.size} lectures", MaterialTheme.colorScheme.primary, Modifier.weight(1f)) { nav.push("videos") }
                ShortcutCard(Icons.AutoMirrored.Outlined.MenuBook, "Glossary", "${com.cloudpath.learn.data.glossary.size} terms", androidx.compose.ui.graphics.Color(0xFF0F9D8A), Modifier.weight(1f)) { nav.push("glossary") }
            }
        }
        if (filtered.isEmpty()) item {
            Text("No courses match “$query”.", color = AppTheme.brand.textMuted, modifier = Modifier.padding(vertical = 24.dp))
        }
        Track.entries.forEach { track ->
            val list = filtered.filter { it.track == track }
            if (list.isNotEmpty()) {
                item(key = track.name) {
                    Column(Modifier.padding(top = 8.dp)) {
                        Eyebrow(track.title, MaterialTheme.colorScheme.primary)
                        Text(track.blurb, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
                    }
                }
                items(list, key = { it.id }) { c ->
                    CourseRow(c, store.courseProgress(c), store.isCourseComplete(c)) { nav.push("course/${c.id}") }
                }
            }
        }
    }
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = AppTheme.brand.textMuted) },
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = AppTheme.brand.textMuted) },
        trailingIcon = { if (value.isNotEmpty()) IconButton({ onChange("") }) { Icon(Icons.Outlined.Close, "Clear") } },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

@Composable
private fun ShortcutCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, tint: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    Panel(modifier, onClick = onClick, padding = PaddingValues(14.dp)) {
        IconBadge(icon, tint, 36.dp)
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
    }
}
