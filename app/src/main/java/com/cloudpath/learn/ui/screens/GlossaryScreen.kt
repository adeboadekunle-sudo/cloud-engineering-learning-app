package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.data.glossary
import com.cloudpath.learn.ui.components.Eyebrow
import com.cloudpath.learn.ui.components.Panel
import com.cloudpath.learn.ui.components.bleed
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun GlossaryScreen(embedded: Boolean = false) {
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = remember { glossary.map { it.category }.distinct().sorted() }
    val q = query.trim().lowercase()
    val terms = glossary
        .filter { (cat == null || it.category == cat) && (q.isEmpty() || it.term.lowercase().contains(q) || it.definition.lowercase().contains(q)) }
        .sortedBy { it.term.lowercase() }
    val grouped = terms.groupBy { it.term.first().uppercaseChar() }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(if (embedded) Modifier.padding(top = 16.dp) else Modifier.statusBarsPadding().padding(top = 16.dp)) {
                if (!embedded) Text("Glossary", style = MaterialTheme.typography.headlineSmall)
                Text("${glossary.size} essential cloud terms", style = MaterialTheme.typography.bodyMedium, color = AppTheme.brand.textMuted)
                Spacer(Modifier.height(14.dp))
                SearchField(query, { query = it }, "Search terms")
                Spacer(Modifier.height(12.dp))
                LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(cat == null, { cat = null }, { Text("All") }, shape = RoundedCornerShape(50)) }
                    items(categories) { c -> FilterChip(cat == c, { cat = if (cat == c) null else c }, { Text(c) }, shape = RoundedCornerShape(50)) }
                }
            }
        }
        if (terms.isEmpty()) item { Text("No matching terms.", color = AppTheme.brand.textMuted, modifier = Modifier.padding(vertical = 24.dp)) }
        grouped.forEach { (letter, list) ->
            item(key = "h$letter") { Box(Modifier.padding(top = 8.dp)) { Eyebrow(letter.toString(), MaterialTheme.colorScheme.primary) } }
            items(list, key = { it.term }) { t ->
                Panel(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                    Row {
                        Text(t.term, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(t.category, style = MaterialTheme.typography.labelMedium, color = AppTheme.brand.textMuted)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(t.definition, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                }
            }
        }
    }
}
