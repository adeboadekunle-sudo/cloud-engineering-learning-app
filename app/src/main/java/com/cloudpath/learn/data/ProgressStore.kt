package com.cloudpath.learn.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

/** Persists learner progress in SharedPreferences and exposes it as Compose state. */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    var completed by mutableStateOf(prefs.getStringSet("completed", emptySet())!!.toSet())
        private set
    var quizBest by mutableStateOf(loadScores())
        private set
    var streak by mutableStateOf(prefs.getInt("streak", 0))
        private set
    var lastLesson by mutableStateOf(prefs.getString("last", null))
        private set
    var projectSteps by mutableStateOf(prefs.getStringSet("projectSteps", emptySet())!!.toSet())
        private set
    var watched by mutableStateOf(prefs.getStringSet("watched", emptySet())!!.toSet())
        private set
    var skillRatings by mutableStateOf(
        prefs.all.filterKeys { it.startsWith("skill:") }
            .mapNotNull { (k, v) -> (v as? Int)?.let { k.removePrefix("skill:") to Proficiency.entries[it.coerceIn(0, 3)] } }.toMap()
    )
        private set
    var labSteps by mutableStateOf(prefs.getStringSet("labSteps", emptySet())!!.toSet())
        private set
    var known by mutableStateOf(prefs.getStringSet("fcKnown", emptySet())!!.toSet())
        private set
    var examBest by mutableStateOf(
        prefs.all.filterKeys { it.startsWith("exam:") }.mapNotNull { (k, v) -> (v as? Int)?.let { k.removePrefix("exam:") to it } }.toMap()
    )
        private set
    var platform by mutableStateOf(Platform.entries[prefs.getInt("platform", 0).coerceIn(0, 2)])
        private set
    var name by mutableStateOf(prefs.getString("name", "") ?: "")
        private set

    private fun loadScores(): Map<String, Int> =
        prefs.all.filterKeys { it.startsWith("quiz:") }
            .mapNotNull { (k, v) -> (v as? Int)?.let { k.removePrefix("quiz:") to it } }.toMap()

    fun isDone(course: Course, lesson: Lesson) = lesson.key in completed

    fun courseProgress(course: Course): Float =
        if (course.lessons.isEmpty()) 0f
        else course.lessons.count { isDone(course, it) }.toFloat() / course.lessons.size

    fun isCourseComplete(course: Course) =
        course.lessons.all { isDone(course, it) } && course.quiz.isNotEmpty() && (quizBest[course.id] ?: 0) * 100 / course.quiz.size >= 70

    fun openLesson(course: Course, lesson: Lesson) {
        lastLesson = lesson.key
        prefs.edit().putString("last", lastLesson).apply()
    }

    fun setDone(course: Course, lesson: Lesson, done: Boolean) {
        val key = lesson.key
        completed = if (done) completed + key else completed - key
        prefs.edit().putStringSet("completed", completed).apply()
        if (done) touchStreak()
    }

    fun recordQuiz(course: Course, score: Int) {
        if (score > (quizBest[course.id] ?: -1)) {
            quizBest = quizBest + (course.id to score)
            prefs.edit().putInt("quiz:${course.id}", score).apply()
        }
        touchStreak()
    }

    fun isStepDone(p: Project, i: Int) = p.stepKey(i) in projectSteps
    fun projectProgress(p: Project) = p.steps.indices.count { isStepDone(p, it) }.toFloat() / p.steps.size
    fun isProjectComplete(p: Project) = p.steps.indices.all { isStepDone(p, it) }
    fun projectsCompleted() = Projects.all.count { isProjectComplete(it) }

    fun setStep(p: Project, i: Int, done: Boolean) {
        val key = p.stepKey(i)
        projectSteps = if (done) projectSteps + key else projectSteps - key
        prefs.edit().putStringSet("projectSteps", projectSteps).apply()
        if (done) touchStreak()
    }

    fun isWatched(v: VideoLecture) = v.id in watched
    fun markWatched(v: VideoLecture) {
        if (v.id in watched) return
        watched = watched + v.id
        prefs.edit().putStringSet("watched", watched).apply()
        touchStreak()
    }

    fun rating(skill: Skill) = skillRatings[skill.id] ?: Proficiency.None
    fun rate(skill: Skill, level: Proficiency) {
        skillRatings = skillRatings + (skill.id to level)
        prefs.edit().putInt("skill:${skill.id}", level.ordinal).apply()
    }

    /** Share of linked lessons + project steps completed: objective evidence for a skill. */
    fun skillEvidence(skill: Skill): Float {
        val courses = skill.courseIds.mapNotNull { id -> Catalog.courses.firstOrNull { it.id == id } }
        val projects = skill.projectIds.mapNotNull { id -> Projects.all.firstOrNull { it.id == id } }
        val total = courses.sumOf { it.lessons.size } + projects.sumOf { it.steps.size }
        if (total == 0) return 0f
        val done = courses.sumOf { c -> c.lessons.count { isDone(c, it) } } +
            projects.sumOf { p -> p.steps.indices.count { isStepDone(p, it) } }
        return done.toFloat() / total
    }

    fun isLabStepDone(lab: Lab, i: Int) = lab.stepKey(i) in labSteps
    fun labProgress(lab: Lab) = lab.steps.indices.count { isLabStepDone(lab, it) }.toFloat() / lab.steps.size
    fun setLabStep(lab: Lab, i: Int, done: Boolean) {
        labSteps = if (done) labSteps + lab.stepKey(i) else labSteps - lab.stepKey(i)
        prefs.edit().putStringSet("labSteps", labSteps).apply()
        if (done) touchStreak()
    }

    fun isKnown(deck: Deck, i: Int) = "${deck.id}#$i" in known
    fun setKnown(deck: Deck, i: Int, value: Boolean) {
        val k = "${deck.id}#$i"
        known = if (value) known + k else known - k
        prefs.edit().putStringSet("fcKnown", known).apply()
    }

    /** Best practice-exam score as a percentage. */
    fun recordExam(exam: Exam, percent: Int) {
        prefs.edit().putInt("examN:${exam.id}", attempts(exam) + 1).apply()
        if (percent > (examBest[exam.id] ?: -1)) {
            examBest = examBest + (exam.id to percent)
            prefs.edit().putInt("exam:${exam.id}", percent).apply()
        }
        touchStreak()
    }
    fun attempts(exam: Exam) = prefs.getInt("examN:${exam.id}", 0)

    /** Share of an exam's mapped modules completed (lessons). */
    fun examReadiness(exam: Exam): Float {
        val mods = exam.moduleIds.mapNotNull { id -> Catalog.courses.firstOrNull { it.id == id } }
        val total = mods.sumOf { it.lessons.size }
        return if (total == 0) 0f else mods.sumOf { m -> m.lessons.count { isDone(m, it) } }.toFloat() / total
    }

    fun choosePlatform(p: Platform) {
        platform = p
        prefs.edit().putInt("platform", p.ordinal).apply()
    }

    fun updateName(value: String) {
        name = value.trim()
        prefs.edit().putString("name", name).apply()
    }

    fun reset() {
        prefs.edit().clear().putString("name", name).apply()
        skillRatings = emptyMap(); labSteps = emptySet(); known = emptySet(); examBest = emptyMap()
        completed = emptySet(); projectSteps = emptySet(); watched = emptySet(); quizBest = emptyMap(); streak = 0; lastLesson = null
    }

    /** Current streak, treated as broken if the learner skipped a day. */
    val activeStreak: Int
        get() {
            val last = prefs.getString("lastDay", null)?.let(LocalDate::parse) ?: return 0
            return if (last >= LocalDate.now().minusDays(1)) streak else 0
        }

    private fun touchStreak() {
        val today = LocalDate.now()
        val last = prefs.getString("lastDay", null)?.let(LocalDate::parse)
        streak = when {
            last == today -> streak.coerceAtLeast(1)
            last == today.minusDays(1) -> streak + 1
            else -> 1
        }
        prefs.edit().putString("lastDay", today.toString()).putInt("streak", streak).apply()
    }
}
