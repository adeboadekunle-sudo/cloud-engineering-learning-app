package com.cloudpath.learn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Block
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Videos
import com.cloudpath.learn.data.Comparisons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.OndemandVideo
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun LessonScreen(courseId: String, lessonId: String, store: ProgressStore, nav: Navigator) {
    val c = Catalog.course(courseId)
    val index = c.lessons.indexOfFirst { it.id == lessonId }
    val lesson = c.lessons[index]
    val done = store.isDone(c, lesson)
    val isLast = index == c.lessons.lastIndex
    val brand = AppTheme.brand
    val listState = rememberLazyListState()

    LaunchedEffect(lesson.id) { store.openLesson(c, lesson) }

    // Reading progress derived from scroll position.
    val readProgress by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            when {
                total == 0 || !listState.canScrollBackward -> 0f
                !listState.canScrollForward -> 1f
                else -> {
                    val first = info.visibleItemsInfo.firstOrNull()
                    val frac = if (first == null || first.size == 0) 0f else listState.firstVisibleItemScrollOffset.toFloat() / first.size
                    ((listState.firstVisibleItemIndex + frac) / (total - info.visibleItemsInfo.size + 1)).coerceIn(0f, 1f)
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                DetailTopBar(c.title, nav::pop) {
                    Text("${index + 1}/${c.lessons.size}", style = MaterialTheme.typography.labelLarge, color = brand.textMuted, modifier = Modifier.padding(end = 16.dp))
                }
                LinearProgressIndicator(
                    progress = { readProgress }, modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = c.accent, trackColor = MaterialTheme.colorScheme.surface, gapSize = 0.dp, drawStopIndicator = {},
                )
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Row(Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { store.setDone(c, lesson, !done) },
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.height(48.dp),
                        ) {
                            Icon(if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle, null,
                                tint = if (done) brand.success else MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (done) "Completed" else "Mark done")
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = {
                                store.setDone(c, lesson, true)
                                if (isLast) nav.replace("quiz/${c.id}") else nav.replace("lesson/${c.id}/${c.lessons[index + 1].id}")
                            },
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text(if (isLast) "Finish & take quiz" else "Next lesson", maxLines = 1) }
                    }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Eyebrow("Lesson ${index + 1}", c.accent)
                Spacer(Modifier.height(6.dp))
                Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                MetaRow(Icons.Outlined.Schedule, "${lesson.minutes} min read")
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(Modifier.padding(top = 12.dp), color = brand.divider)
            }
            val videos = Videos.forLesson(c, lesson)
            if (videos.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.OndemandVideo, null, tint = c.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (videos.size == 1) "Video lecture" else "Video lectures · ${videos.size}", style = MaterialTheme.typography.titleMedium)
                    }
                }
                item { VideoCard(videos.first(), c.accent, store.isWatched(videos.first()), Modifier.fillMaxWidth()) { nav.push("video/${videos.first().id}") } }
                items(videos.drop(1), key = { it.id }) { v -> VideoRow(v, c.accent, store.isWatched(v)) { nav.push("video/${v.id}") } }
                item { HorizontalDivider(Modifier.padding(top = 4.dp), color = brand.divider) }
            }
            items(lesson.blocks) { BlockView(it) }
            Comparisons.forLesson(lesson)?.let { cmp ->
                item {
                    Column(Modifier.padding(top = 12.dp)) {
                        HorizontalDivider(color = brand.divider)
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Outlined.CompareArrows, null, tint = c.accent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Platform comparison", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            Text("All sheets", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { nav.push("compare") }.padding(6.dp))
                        }
                        Text("Service mapping across AWS, Azure and Google Cloud", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                    }
                }
                items(cmp.capabilityIds, key = { "cap-" + it }) { id -> CapabilityCard(Comparisons.get(id), highlight = store.platform) }
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Text("How they differ in behaviour and design", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        cmp.differences.forEach { d ->
                            Row(Modifier.padding(vertical = 4.dp)) {
                                Box(Modifier.padding(top = 8.dp, end = 10.dp).size(6.dp).clip(CircleShape).background(c.accent))
                                Text(d, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.TaskAlt, null, tint = brand.success, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Key takeaways", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    lesson.takeaways.forEach { t ->
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Text("✓", color = brand.success, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                            Text(t, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BlockView(block: Block) {
    val brand = AppTheme.brand
    when (block) {
        is Block.Paragraph -> Text(block.text, style = MaterialTheme.typography.bodyLarge)
        is Block.Heading -> Text(block.text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
        is Block.Bullets -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            block.items.forEach { item ->
                Row {
                    Box(Modifier.padding(top = 10.dp, end = 12.dp).size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    Text(item, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        is Block.Code -> Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(brand.codeBg)) {
            Row(Modifier.fillMaxWidth().background(brand.codeText.copy(alpha = 0.06f)).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(0xFFFF5F57, 0xFFFEBC2E, 0xFF28C840).forEach {
                    Box(Modifier.padding(end = 6.dp).size(9.dp).clip(CircleShape).background(androidx.compose.ui.graphics.Color(it)))
                }
                Spacer(Modifier.width(8.dp))
                Text(block.label, style = MaterialTheme.typography.labelMedium, color = brand.codeText.copy(alpha = 0.6f))
            }
            Text(
                block.code, color = brand.codeText, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, lineHeight = 19.sp,
                softWrap = false,
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp),
            )
        }
        is Block.Tip -> Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(brand.tipBg).padding(14.dp),
        ) {
            Icon(Icons.Outlined.Lightbulb, null, tint = brand.tipAccent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(block.title, style = MaterialTheme.typography.labelLarge, color = brand.tipAccent)
                Spacer(Modifier.height(2.dp))
                Text(block.text, style = MaterialTheme.typography.bodyMedium)
            }
        }
        is Block.Table -> Panel(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
            val header = block.header
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 12.dp, vertical = 10.dp)) {
                header.forEach { Text(it, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f).padding(end = 8.dp)) }
            }
            block.rows.forEachIndexed { i, row ->
                if (i > 0) HorizontalDivider(color = brand.divider)
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    row.forEachIndexed { j, cell ->
                        Text(
                            cell, style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (j == 0) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (j == 0) MaterialTheme.colorScheme.onSurface else brand.textMuted,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
