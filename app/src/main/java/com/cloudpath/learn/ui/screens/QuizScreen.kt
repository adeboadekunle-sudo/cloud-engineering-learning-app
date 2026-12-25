package com.cloudpath.learn.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun QuizScreen(courseId: String, store: ProgressStore, nav: Navigator) {
    val c = Catalog.course(courseId)
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val brand = AppTheme.brand

    fun restart() { index = 0; selected = -1; checked = false; score = 0; finished = false }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                DetailTopBar("${c.title} · Assessment", nav::pop)
                if (!finished) ThinProgress((index + if (checked) 1 else 0).toFloat() / c.quiz.size, Modifier.padding(0.dp), height = 3.dp)
            }
        },
        bottomBar = {
            if (!finished) Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = brand.divider)
                    Button(
                        enabled = selected >= 0,
                        onClick = {
                            if (!checked) {
                                checked = true
                                if (selected == c.quiz[index].answer) score++
                            } else if (index < c.quiz.lastIndex) {
                                index++; selected = -1; checked = false
                            } else {
                                finished = true
                                store.recordQuiz(c, score)
                            }
                        },
                        modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            when {
                                !checked -> "Check answer"
                                index < c.quiz.lastIndex -> "Next question"
                                else -> "See results"
                            },
                        )
                    }
                }
            }
        },
    ) { pad ->
        if (finished) {
            QuizResult(score, c.quiz.size, Modifier.padding(pad), onRetry = ::restart, onDone = nav::pop)
            return@Scaffold
        }
        val q = c.quiz[index]
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Eyebrow("Question ${index + 1} of ${c.quiz.size}", c.accent)
            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            q.options.forEachIndexed { i, opt ->
                val isAnswer = i == q.answer
                val (border, bg) = when {
                    checked && isAnswer -> brand.success to brand.success.copy(alpha = 0.10f)
                    checked && i == selected -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                    i == selected -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    else -> MaterialTheme.colorScheme.outlineVariant to MaterialTheme.colorScheme.surface
                }
                Surface(
                    shape = RoundedCornerShape(12.dp), color = bg,
                    border = BorderStroke(if (i == selected || (checked && isAnswer)) 1.5.dp else 1.dp, border),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(enabled = !checked) { selected = i },
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(28.dp).clip(RoundedCornerShape(8.dp))
                                .background(if (i == selected || (checked && isAnswer)) border else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                ('A' + i).toString(), style = MaterialTheme.typography.labelLarge,
                                color = if (i == selected || (checked && isAnswer)) Color.White else brand.textMuted,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        if (checked && isAnswer) Icon(Icons.Filled.CheckCircle, null, tint = brand.success)
                        else if (checked && i == selected) Icon(Icons.Filled.Cancel, null, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            AnimatedVisibility(checked) {
                val right = selected == q.answer
                Panel(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Text(
                        if (right) "Correct" else "Not quite",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (right) brand.success else MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun QuizResult(score: Int, total: Int, modifier: Modifier, onRetry: () -> Unit, onDone: () -> Unit) {
    val pct = score * 100 / total
    val passed = pct >= 70
    val brand = AppTheme.brand
    Column(
        modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ProgressRing(score.toFloat() / total, 150.dp, 12.dp, if (passed) brand.success else brand.warning) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$pct%", style = MaterialTheme.typography.displaySmall)
                Text("$score of $total", style = MaterialTheme.typography.bodySmall, color = brand.textMuted)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(if (passed) "Assessment passed" else "Keep going", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            if (passed) "Great work – you've demonstrated a solid understanding of this course."
            else "You need 70% to pass. Review the lessons and try again – you've got this.",
            textAlign = TextAlign.Center, color = brand.textMuted, style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(32.dp))
        Button(onDone, Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Back to course") }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onRetry, Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Retake assessment") }
    }
}
