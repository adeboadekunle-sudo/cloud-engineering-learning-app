package com.cloudpath.learn.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.*
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme
import kotlinx.coroutines.delay

/* ---------------- Exams tab ---------------- */

@Composable
fun ExamsScreen(store: ProgressStore, nav: Navigator) {
    var provider by rememberSaveable { mutableStateOf<String?>(null) }
    val brand = AppTheme.brand
    val list = Exams.all.filter { provider == null || it.provider.name == provider }
    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 16.dp)) {
                Text("Exam prep", style = MaterialTheme.typography.headlineSmall)
                Text("Practice exams, study plans and flashcards for AWS, Azure and Google Cloud", style = MaterialTheme.typography.bodyMedium, color = brand.textMuted)
                Spacer(Modifier.height(12.dp))
                LazyRow(Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(provider == null, { provider = null }, { Text("All providers") }, shape = RoundedCornerShape(50)) }
                    items(Platform.entries) { p -> FilterChip(provider == p.name, { provider = if (provider == p.name) null else p.name }, { Text(p.short) }, shape = RoundedCornerShape(50)) }
                }
            }
        }
        items(list, key = { it.id }) { e -> ExamCard(e, store) { nav.push("exam/${e.id}") } }
        item { SectionHeader("Study tools", Modifier.padding(top = 8.dp)) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolCard(Icons.Outlined.Style, "Service flashcards", "${Comparisons.capabilities.size} cards", Color(0xFF9333EA), Modifier.weight(1f)) { nav.push("flashcards/services") }
                ToolCard(Icons.AutoMirrored.Outlined.CompareArrows, "Comparison sheets", "AWS · Azure · Google", MaterialTheme.colorScheme.primary, Modifier.weight(1f)) { nav.push("compare") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolCard(Icons.Outlined.Terminal, "CLI cheat sheet", "aws · az · gcloud", Color(0xFF0F9D8A), Modifier.weight(1f)) { nav.push("cli") }
                ToolCard(Icons.AutoMirrored.Outlined.MenuBook, "Glossary cards", "${glossary.size} terms", Color(0xFFE08A00), Modifier.weight(1f)) { nav.push("flashcards/glossary") }
            }
        }
        item {
            Text("Exam domains and weightings reflect the providers' published exam guides at the time of writing. Always check the official exam page for the current version, format, length and price before booking.",
                style = MaterialTheme.typography.bodySmall, color = brand.textMuted, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun ExamCard(e: Exam, store: ProgressStore, onClick: () -> Unit) {
    val brand = AppTheme.brand
    val readiness = store.examReadiness(e)
    val best = store.examBest[e.id]
    Panel(Modifier.fillMaxWidth(), onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PlatformBadge(e.provider)
            Spacer(Modifier.width(8.dp))
            Text(e.code, style = MaterialTheme.typography.labelLarge, color = brand.textMuted)
            Spacer(Modifier.weight(1f))
            Pill(e.level.label, levelColor(e.level))
        }
        Spacer(Modifier.height(8.dp))
        Text(e.name, style = MaterialTheme.typography.titleMedium)
        Text(e.summary, style = MaterialTheme.typography.bodySmall, color = brand.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Readiness ${(readiness * 100).toInt()}% · ${e.moduleIds.size} modules", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                Spacer(Modifier.height(4.dp))
                ThinProgress(readiness, color = e.provider.color, height = 5.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(best?.let { "$it%" } ?: "–", style = MaterialTheme.typography.titleMedium, color = if ((best ?: 0) >= 75) brand.success else MaterialTheme.colorScheme.onSurface)
                Text("best practice", style = MaterialTheme.typography.labelSmall, color = brand.textMuted)
            }
        }
    }
}

@Composable
private fun ToolCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Panel(modifier, onClick = onClick, padding = PaddingValues(14.dp)) {
        IconBadge(icon, tint, 36.dp)
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
    }
}

/* ---------------- Exam detail ---------------- */

@Composable
fun ExamDetailScreen(examId: String, store: ProgressStore, nav: Navigator) {
    val e = Exams.byId(examId)
    val brand = AppTheme.brand
    val video = Videos.examCourses[e.id]
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DetailTopBar(e.code, nav::pop) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Row(Modifier.navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton({ nav.push("practice/${e.id}/quick") }, Modifier.height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Quick 10") }
                        Button({ nav.push("practice/${e.id}/full") }, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Practice exam · ${e.questions.size} Qs") }
                    }
                }
            }
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlatformBadge(e.provider); Spacer(Modifier.width(8.dp)); Pill(e.level.label, levelColor(e.level))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(e.name, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(e.summary, style = MaterialTheme.typography.bodyLarge, color = brand.textMuted)
                    Spacer(Modifier.height(6.dp))
                    Text("Who it's for: ${e.audience}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row {
                        Stat("${(store.examReadiness(e) * 100).toInt()}%", "readiness", Modifier.weight(1f))
                        Stat(store.examBest[e.id]?.let { "$it%" } ?: "–", "best score", Modifier.weight(1f))
                        Stat("${store.attempts(e)}", "attempts", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Aim for 80%+ on practice exams before booking.", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                }
            }
            item { SectionHeader("Exam domains") }
            item {
                Panel(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                    e.domains.forEachIndexed { i, d ->
                        if (i > 0) HorizontalDivider(color = brand.divider)
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${i + 1}", style = MaterialTheme.typography.labelLarge, color = e.provider.color, modifier = Modifier.width(24.dp))
                            Text(d.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            d.weight?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = brand.textMuted) }
                        }
                    }
                }
            }
            item { SectionHeader("Modules to study") }
            items(e.moduleIds, key = { "m-$it" }) { id ->
                val m = Catalog.course(id)
                Panel(Modifier.fillMaxWidth(), onClick = { nav.push("course/$id") }, padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(m.icon, m.accent, 34.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(m.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = m.accent)
                            Text(m.title, style = MaterialTheme.typography.titleSmall)
                        }
                        Text("${(store.courseProgress(m) * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
                    }
                }
            }
            item { SectionHeader("Study plan") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    e.studyPlan.forEachIndexed { i, s ->
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(e.provider.color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Text("${i + 1}", style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(s, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item { SectionHeader("Key facts to know") }
            item { BlockView(Block.Bullets(e.keyFacts)) }
            item { SectionHeader("Revise") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolCard(Icons.Outlined.Style, "Question cards", "${e.questions.size} cards", e.provider.color, Modifier.weight(1f)) { nav.push("flashcards/exam-${e.id}") }
                    ToolCard(Icons.Outlined.Style, "Service mapping", "${Comparisons.capabilities.size} cards", Color(0xFF9333EA), Modifier.weight(1f)) { nav.push("flashcards/services") }
                }
            }
            video?.let { v ->
                item { SectionHeader("Free full-length course") }
                item { VideoCard(v, e.provider.color, store.isWatched(v), Modifier.fillMaxWidth()) { nav.push("video/${v.id}") } }
            }
            item {
                Text("CloudPath practice questions are original and written to match each exam's published domains. They are not real exam questions. Check the official exam guide for the current outline.",
                    style = MaterialTheme.typography.bodySmall, color = brand.textMuted, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodySmall, color = AppTheme.brand.textMuted)
    }
}

/* ---------------- Practice exam ---------------- */

@Composable
fun PracticeExamScreen(examId: String, mode: String, store: ProgressStore, nav: Navigator) {
    val e = Exams.byId(examId)
    val brand = AppTheme.brand
    val quick = mode == "quick"
    val order = rememberSaveable(examId, mode) {
        e.questions.indices.shuffled().let { if (quick) it.take(minOf(10, it.size)) else it }.toIntArray()
    }
    var answers by rememberSaveable { mutableStateOf(IntArray(order.size) { -1 }) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(if (quick) 0 else order.size * 90) }

    fun submit() {
        if (finished) return
        finished = true
        val correct = order.indices.count { answers[it] == e.questions[order[it]].question.answer }
        store.recordExam(e, correct * 100 / order.size)
    }

    if (!quick) LaunchedEffect(finished) {
        while (!finished && secondsLeft > 0) { delay(1000); secondsLeft-- }
        if (!finished && secondsLeft <= 0) submit()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                DetailTopBar(if (quick) "${e.code} · quick quiz" else "${e.code} · practice exam", nav::pop) {
                    if (!quick && !finished) Text("%d:%02d".format(secondsLeft / 60, secondsLeft % 60), style = MaterialTheme.typography.labelLarge,
                        color = if (secondsLeft < 120) MaterialTheme.colorScheme.error else brand.textMuted, modifier = Modifier.padding(end = 16.dp))
                }
                if (!finished) ThinProgress((index + 1).toFloat() / order.size, height = 3.dp, color = e.provider.color)
            }
        },
        bottomBar = {
            if (!finished) Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Row(Modifier.navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton({ if (index > 0) index-- }, Modifier.height(50.dp), enabled = index > 0, shape = RoundedCornerShape(12.dp)) { Text("Back") }
                        Button(
                            onClick = { if (index < order.lastIndex) index++ else submit() },
                            modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp),
                        ) { Text(if (index < order.lastIndex) "Next" else "Submit exam") }
                    }
                }
            }
        },
    ) { pad ->
        if (finished) {
            ExamResults(e, order, answers, Modifier.padding(pad), onRetry = nav::pop)
            return@Scaffold
        }
        val eq = e.questions[order[index]]
        Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("Question ${index + 1} of ${order.size} · ${e.domains[eq.domain].name}", e.provider.color)
            Text(eq.question.prompt, style = MaterialTheme.typography.titleLarge)
            eq.question.options.forEachIndexed { i, opt ->
                val sel = answers[index] == i
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (sel) e.provider.color.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) e.provider.color else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                        answers = answers.copyOf().also { it[index] = i }
                    },
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(if (sel) e.provider.color else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) { Text(('A' + i).toString(), style = MaterialTheme.typography.labelLarge, color = if (sel) Color.White else brand.textMuted) }
                        Spacer(Modifier.width(12.dp))
                        Text(opt, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Text("${answers.count { it >= 0 }} of ${order.size} answered · answers are revealed at the end, like the real exam.",
                style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
        }
    }
}

@Composable
private fun ExamResults(e: Exam, order: IntArray, answers: IntArray, modifier: Modifier, onRetry: () -> Unit) {
    val brand = AppTheme.brand
    val correct = order.indices.count { answers[it] == e.questions[order[it]].question.answer }
    val pct = correct * 100 / order.size
    val passed = pct >= 75
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                ProgressRing(correct.toFloat() / order.size, 140.dp, 12.dp, if (passed) brand.success else brand.warning) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$pct%", style = MaterialTheme.typography.displaySmall)
                        Text("$correct of ${order.size}", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(if (passed) "Looking exam-ready" else "Keep practising", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Aim for a consistent 80%+ before booking. Real exams use scaled scores.", textAlign = TextAlign.Center, color = brand.textMuted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onRetry, shape = RoundedCornerShape(12.dp)) { Text("Back to exam overview") }
            }
        }
        item { SectionHeader("Score by domain") }
        item {
            Panel(Modifier.fillMaxWidth()) {
                e.domains.forEachIndexed { d, dom ->
                    val idx = order.indices.filter { e.questions[order[it]].domain == d }
                    if (idx.isNotEmpty()) {
                        val ok = idx.count { answers[it] == e.questions[order[it]].question.answer }
                        Text(dom.name, style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ThinProgress(ok.toFloat() / idx.size, Modifier.weight(1f), color = if (ok * 100 / idx.size >= 75) brand.success else brand.warning, height = 6.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("$ok/${idx.size}", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
        item { SectionHeader("Review answers") }
        itemsIndexed(order.toList()) { i, qi ->
            val q = e.questions[qi].question
            val right = answers[i] == q.answer
            Panel(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(if (right) Icons.Filled.CheckCircle else Icons.Filled.Cancel, null, tint = if (right) brand.success else MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(q.prompt, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        if (!right) Text("Your answer: " + (answers[i].takeIf { it >= 0 }?.let { q.options[it] } ?: "–"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        Text("Correct: ${q.options[q.answer]}", style = MaterialTheme.typography.bodySmall, color = brand.success)
                        Spacer(Modifier.height(4.dp))
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                    }
                }
            }
        }
    }
}

/* ---------------- Flashcards ---------------- */

@Composable
fun FlashcardScreen(deckId: String, store: ProgressStore, nav: Navigator) {
    val deck = Flashcards.byId(deckId)
    val brand = AppTheme.brand
    var onlyUnknown by rememberSaveable { mutableStateOf(false) }
    val pool = deck.cards.indices.filter { !onlyUnknown || !store.isKnown(deck, it) }
    var pos by rememberSaveable(onlyUnknown) { mutableIntStateOf(0) }
    var flipped by rememberSaveable { mutableStateOf(false) }
    val knownCount = deck.cards.indices.count { store.isKnown(deck, it) }
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, tween(350), label = "flip")

    fun advance() { flipped = false; if (pool.isNotEmpty()) pos = (pos + 1) % pool.size }

    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar(deck.title, nav::pop) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(20.dp)) {
            Text(deck.subtitle, style = MaterialTheme.typography.bodyMedium, color = brand.textMuted)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ThinProgress(knownCount.toFloat() / deck.cards.size, Modifier.weight(1f), color = brand.success)
                Spacer(Modifier.width(10.dp))
                Text("$knownCount/${deck.cards.size} known", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Only cards I don't know yet", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(onlyUnknown, { onlyUnknown = it })
            }
            Spacer(Modifier.height(8.dp))
            if (pool.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("You know every card in this deck 🎉", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                val cardIndex = pool[pos.coerceIn(0, pool.lastIndex)]
                val card = deck.cards[cardIndex]
                Text("Card ${pos.coerceIn(0, pool.lastIndex) + 1} of ${pool.size}", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (rotation <= 90f) MaterialTheme.colorScheme.surface else brand.tipBg)
                        .clickable { flipped = !flipped }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier.graphicsLayer { rotationY = if (rotation > 90f) 180f else 0f }.verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Eyebrow(if (rotation <= 90f) "Question" else "Answer", if (rotation <= 90f) brand.textMuted else brand.tipAccent)
                        Spacer(Modifier.height(12.dp))
                        Text(if (rotation <= 90f) card.front else card.back, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        if (rotation <= 90f) {
                            Spacer(Modifier.height(16.dp))
                            Text("Tap to flip", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.navigationBarsPadding(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton({ store.setKnown(deck, cardIndex, false); advance() }, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Again") }
                    Button({ store.setKnown(deck, cardIndex, true); advance() }, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = brand.success)) { Text("Got it") }
                }
            }
        }
    }
}
