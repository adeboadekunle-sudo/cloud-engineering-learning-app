package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Track
import com.cloudpath.learn.data.Videos
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun VideoLibraryScreen(store: ProgressStore, nav: Navigator) {
    var query by rememberSaveable { mutableStateOf("") }
    var track by rememberSaveable { mutableStateOf<String?>(null) }
    var unwatchedOnly by rememberSaveable { mutableStateOf(false) }
    val brand = AppTheme.brand
    val q = query.trim().lowercase()
    val watchedCount = Videos.all.count { store.isWatched(it) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar("Video lectures", nav::pop) }) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(watchedCount.toFloat() / Videos.all.size, 56.dp, 6.dp, MaterialTheme.colorScheme.primary) {
                            Text("$watchedCount", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("$watchedCount of ${Videos.all.size} lectures watched", style = MaterialTheme.typography.titleSmall)
                            Text("Hand-picked explainers from IBM, TechWorld with Nana, Fireship, freeCodeCamp and more", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SearchField(query, { query = it }, "Search lectures or channels")
                Spacer(Modifier.height(10.dp))
                LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(unwatchedOnly, { unwatchedOnly = !unwatchedOnly }, { Text("Not watched") }, shape = RoundedCornerShape(50)) }
                    item { FilterChip(track == null, { track = null }, { Text("All tracks") }, shape = RoundedCornerShape(50)) }
                    items(Track.entries) { t -> FilterChip(track == t.name, { track = if (track == t.name) null else t.name }, { Text(t.title) }, shape = RoundedCornerShape(50)) }
                }
                Spacer(Modifier.height(6.dp))
            }
            var any = false
            Catalog.courses.filter { track == null || it.track.name == track }.forEach { c ->
                val vids = Videos.forCourse(c).filter { v ->
                    (!unwatchedOnly || !store.isWatched(v)) &&
                        (q.isEmpty() || v.title.lowercase().contains(q) || v.channel.lowercase().contains(q) || c.title.lowercase().contains(q))
                }
                if (vids.isNotEmpty()) {
                    any = true
                    item(key = "h-${c.id}") {
                        Row(Modifier.padding(top = 14.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(c.icon, c.accent, 28.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(c.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text("${vids.size}", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                        }
                    }
                    items(vids, key = { "${c.id}-${it.id}" }) { v ->
                        VideoRow(v, c.accent, store.isWatched(v), subtitle = Videos.locate(v.id)?.second?.title ?: "Full course") {
                            nav.push("video/${v.id}")
                        }
                    }
                }
            }
            if (!any) item { Text("No lectures match.", color = brand.textMuted, modifier = Modifier.padding(vertical = 24.dp)) }
        }
    }
}
