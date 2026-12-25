package com.cloudpath.learn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.ui.screens.*
import com.cloudpath.learn.ui.theme.AppTheme
import com.cloudpath.learn.ui.theme.CloudPathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CloudPathTheme { AppRoot() } }
    }
}

/** Routes: "tabs", "course/{id}", "lesson/{moduleId}/{lessonId}", "quiz/{moduleId}", "project/{id}", "lab/{moduleId}", "exam/{id}", "practice/{id}/{mode}", "flashcards/{deck}", "compare", "cli", "progress". */
class Navigator(initial: List<String>) {
    var stack by mutableStateOf(initial)
        private set
    val current get() = stack.last()
    fun push(route: String) { stack = stack + route }
    fun replace(route: String) { stack = stack.dropLast(1) + route }
    fun pop() { if (stack.size > 1) stack = stack.dropLast(1) }
    fun popToTabs() { stack = listOf("tabs") }

    companion object {
        val saver = Saver<Navigator, ArrayList<String>>({ ArrayList(it.stack) }, { Navigator(it) })
    }
}

private enum class Tab(val label: String, val icon: ImageVector, val selected: ImageVector) {
    Home("Home", Icons.Outlined.Home, Icons.Filled.Home),
    Learn("Learn", Icons.Outlined.School, Icons.Filled.School),
    Exams("Exams", Icons.Outlined.WorkspacePremium, Icons.Filled.WorkspacePremium),
    Projects("Projects", Icons.Outlined.Construction, Icons.Filled.Construction),
    Skills("Skills", Icons.Outlined.Psychology, Icons.Filled.Psychology),
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context.applicationContext) }
    val nav = rememberSaveable(saver = Navigator.saver) { Navigator(listOf("tabs")) }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = nav.stack.size > 1 || tab != 0) {
        if (nav.stack.size > 1) nav.pop() else tab = 0
    }

    AnimatedContent(
        targetState = nav.current,
        transitionSpec = {
            val forward = nav.stack.contains(initialState)
            val dir = if (forward) 1 else -1
            (slideInHorizontally(tween(260)) { it / 6 * dir } + fadeIn(tween(220))) togetherWith
                (slideOutHorizontally(tween(260)) { -it / 6 * dir } + fadeOut(tween(160)))
        },
        label = "nav",
    ) { route ->
        val parts = route.split("/")
        when (parts[0]) {
            "course" -> CourseScreen(parts[1], store, nav)
            "lesson" -> LessonScreen(parts[1], parts[2], store, nav)
            "quiz" -> QuizScreen(parts[1], store, nav)
            "project" -> ProjectDetailScreen(parts[1], store, nav)
            "video" -> VideoPlayerScreen(route.removePrefix("video/"), store, nav)
            "videos" -> VideoLibraryScreen(store, nav)
            "skill" -> SkillDetailScreen(parts[1], store, nav)
            "lab" -> LabScreen(parts[1], store, nav)
            "compare" -> CompareScreen(store, nav)
            "exam" -> ExamDetailScreen(parts[1], store, nav)
            "practice" -> PracticeExamScreen(parts[1], parts.getOrNull(2) ?: "full", store, nav)
            "flashcards" -> FlashcardScreen(parts[1], store, nav)
            "cli" -> CliSheetScreen(store, nav)
            "progress" -> Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar("Your progress", nav::pop) }) { pad ->
                Box(Modifier.padding(pad)) { ProgressScreen(store, nav, embedded = true) }
            }
            "glossary" -> Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { DetailTopBar("Glossary", nav::pop) }) { pad ->
                Box(Modifier.padding(pad)) { GlossaryScreen(embedded = true) }
            }
            else -> TabsScaffold(tab, { tab = it }, store, nav)
        }
    }
}

@Composable
private fun TabsScaffold(tab: Int, onTab: (Int) -> Unit, store: ProgressStore, nav: Navigator) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = AppTheme.brand.divider)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Tab.entries.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { onTab(i) },
                            icon = { Icon(if (tab == i) t.selected else t.icon, t.label) },
                            label = { Text(t.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = AppTheme.brand.textMuted,
                                unselectedTextColor = AppTheme.brand.textMuted,
                            ),
                        )
                    }
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(bottom = pad.calculateBottomPadding())) {
            when (Tab.entries[tab]) {
                Tab.Home -> HomeScreen(store, nav, onExplore = { onTab(1) }, onProjects = { onTab(3) }, onProgress = { nav.push("progress") }, onExams = { onTab(2) })
                Tab.Learn -> ExploreScreen(store, nav)
                Tab.Exams -> ExamsScreen(store, nav)
                Tab.Projects -> ProjectsScreen(store, nav)
                Tab.Skills -> SkillsScreen(store, nav)
            }
        }
    }
}
