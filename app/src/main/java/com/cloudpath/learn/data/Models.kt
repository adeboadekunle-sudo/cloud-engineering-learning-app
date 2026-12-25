package com.cloudpath.learn.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Level(val label: String) { Beginner("Beginner"), Intermediate("Intermediate"), Advanced("Advanced") }

enum class Track(val title: String, val blurb: String) {
    Foundations("Phase 1 · Foundations", "Cloud basics, accounts, identity and networking"),
    Infrastructure("Phase 2 · Build", "Compute, storage, application architecture and security"),
    Automation("Phase 3 · Operate", "Infrastructure as code, DevOps, reliability and cost"),
    Architecture("Phase 4 · Design & deliver", "Data & AI, migration, architecture decisions and capstone"),
}

sealed interface Block {
    data class Paragraph(val text: String) : Block
    data class Heading(val text: String) : Block
    data class Bullets(val items: List<String>) : Block
    data class Code(val code: String, val label: String) : Block
    data class Tip(val text: String, val title: String = "Pro tip") : Block
    data class Table(val header: List<String>, val rows: List<List<String>>) : Block
}

data class Lesson(
    val id: String,
    val title: String,
    val minutes: Int,
    val blocks: List<Block>,
    val takeaways: List<String>,
    /** Stable progress key ("originCourse/lessonId"); kept when a lesson is reused in a module. */
    val key: String = "",
)

data class Question(
    val prompt: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String,
)

data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: Level,
    val track: Track,
    val icon: ImageVector,
    val accent: Color,
    val skills: List<String>,
    val lessons: List<Lesson>,
    val quiz: List<Question>,
    /** AWS services this course teaches. */
    val awsServices: List<String> = emptyList(),
    /** AWS certification(s) the course maps to. */
    val exam: String = "",
    /** Module number in the 16-module guide (0 for legacy courses). */
    val number: Int = 0,
    /** Detailed learning topics from the module guide. */
    val topics: List<String> = emptyList(),
) {
    val totalMinutes get() = lessons.sumOf { it.minutes }
    fun lessonKey(lessonId: String) = lessons.first { it.id == lessonId }.key
    val label get() = if (number > 0) "Module ${number.toString().padStart(2, '0')}" else title
}

/* ---------- small DSL used by the content catalogue ---------- */

class LessonBuilder(private val id: String, private val title: String, private val minutes: Int) {
    private val blocks = mutableListOf<Block>()
    private val takeaways = mutableListOf<String>()
    fun p(text: String) { blocks += Block.Paragraph(text.trimIndent()) }
    fun h(text: String) { blocks += Block.Heading(text) }
    fun bullets(vararg items: String) { blocks += Block.Bullets(items.toList()) }
    fun code(label: String, code: String) { blocks += Block.Code(code.trimIndent(), label) }
    fun tip(text: String) { blocks += Block.Tip(text) }
    fun table(vararg header: String, rows: List<List<String>>) { blocks += Block.Table(header.toList(), rows) }
    fun takeaways(vararg items: String) { takeaways += items }
    fun build() = Lesson(id, title, minutes, blocks, takeaways)
}

class CourseBuilder {
    val services = mutableListOf<String>()
    var exam = ""
    var number = 0
    val topics = mutableListOf<String>()
    fun number(n: Int) { number = n }
    fun topics(vararg t: String) { topics += t }
    /** Reuse an existing lesson (keeps its progress key). */
    fun include(c: Course, vararg lessonIds: String) { lessonIds.forEach { id -> lessons += c.lessons.first { it.id == id } } }
    fun include(l: Lesson) { lessons += l }
    /** Reuse questions from an existing course quiz by index. */
    fun quizFrom(c: Course, vararg idx: Int) { idx.forEach { quiz += c.quiz[it] } }
    fun aws(vararg s: String) { services += s }
    fun exam(e: String) { exam = e }
    val lessons = mutableListOf<Lesson>()
    val quiz = mutableListOf<Question>()
    fun lesson(id: String, title: String, minutes: Int, body: LessonBuilder.() -> Unit) {
        lessons += LessonBuilder(id, title, minutes).apply(body).build()
    }
    fun q(prompt: String, vararg options: String, answer: Int, why: String) {
        quiz += Question(prompt, options.toList(), answer, why)
    }
}

fun course(
    id: String, title: String, subtitle: String, level: Level, track: Track,
    icon: ImageVector, accent: Color, skills: List<String>, body: CourseBuilder.() -> Unit,
): Course {
    val b = CourseBuilder().apply(body)
    val keyed = b.lessons.map { if (it.key.isBlank()) it.copy(key = "$id/${it.id}") else it }
    return Course(id, title, subtitle, level, track, icon, accent, skills, keyed, b.quiz, b.services, b.exam, b.number, b.topics)
}

/** Standalone lesson used by the multi-cloud modules (key is assigned by the module). */
fun newLesson(id: String, title: String, minutes: Int, body: LessonBuilder.() -> Unit): Lesson =
    LessonBuilder(id, title, minutes).apply(body).build()

/* ---------------- Multi-cloud ---------------- */

enum class Platform(val label: String, val short: String, val color: Color) {
    AWS("Amazon Web Services", "AWS", Color(0xFFFF9900)),
    Azure("Microsoft Azure", "Azure", Color(0xFF0078D4)),
    GCP("Google Cloud", "Google Cloud", Color(0xFF34A853)),
}

/** One row of a platform comparison sheet. */
data class Capability(
    val id: String,
    val name: String,
    val category: String,
    val aws: String,
    val azure: String,
    val gcp: String,
    /** How the services differ in behaviour or design. */
    val note: String,
) {
    fun on(p: Platform) = when (p) { Platform.AWS -> aws; Platform.Azure -> azure; Platform.GCP -> gcp }
}

/** The service mapping shown in a lesson, plus behaviour/design differences. */
data class LessonComparison(val capabilityIds: List<String>, val differences: List<String>)

data class LabStep(val title: String, val detail: String, val commands: Map<Platform, String> = emptyMap())

data class Lab(
    val moduleId: String,
    val title: String,
    val objective: String,
    val minutes: Int,
    val steps: List<LabStep>,
    val deliverables: List<String>,
    val cleanup: Map<Platform, String>,
) {
    fun stepKey(i: Int) = "lab:$moduleId#$i"
}

data class ExamDomain(val name: String, val weight: String? = null)
data class ExamQuestion(val domain: Int, val question: Question)

data class Exam(
    val id: String,
    val provider: Platform,
    val code: String,
    val name: String,
    val level: Level,
    val summary: String,
    val audience: String,
    val domains: List<ExamDomain>,
    val moduleIds: List<String>,
    val studyPlan: List<String>,
    val keyFacts: List<String>,
    val questions: List<ExamQuestion>,
    val videoId: String?,
)
