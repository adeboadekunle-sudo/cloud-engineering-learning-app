package com.cloudpath.learn.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ProjectStep(val title: String, val detail: String, val code: String?, val codeLabel: String)

data class Project(
    val id: String,
    val title: String,
    val tagline: String,
    val level: Level,
    val hours: Int,
    val icon: ImageVector,
    val accent: Color,
    val brief: String,
    val architecture: String,
    val stack: List<String>,
    val equivalents: String,
    val courseIds: List<String>,
    val objectives: List<String>,
    val steps: List<ProjectStep>,
    val acceptance: List<String>,
    val stretch: List<String>,
    val number: Int = 0,
) {
    fun stepKey(i: Int) = "$id#$i"
}

class ProjectBuilder {
    var brief = ""; var architecture = ""; var equivalents = ""
    val stack = mutableListOf<String>(); val courses = mutableListOf<String>()
    val objectives = mutableListOf<String>(); val steps = mutableListOf<ProjectStep>()
    val acceptance = mutableListOf<String>(); val stretch = mutableListOf<String>()
    fun brief(t: String) { brief = t.trimIndent() }
    fun arch(t: String) { architecture = t.trimIndent() }
    fun stack(vararg s: String) { stack += s }
    fun alsoOn(t: String) { equivalents = t }
    fun courses(vararg ids: String) { courses += ids }
    fun objectives(vararg s: String) { objectives += s }
    fun step(title: String, detail: String, code: String? = null, label: String = "bash") {
        steps += ProjectStep(title, detail, code?.trimIndent(), label)
    }
    fun done(vararg s: String) { acceptance += s }
    fun stretch(vararg s: String) { stretch += s }
}

fun project(
    id: String, title: String, tagline: String, level: Level, hours: Int,
    icon: ImageVector, accent: Color, body: ProjectBuilder.() -> Unit,
): Project {
    val b = ProjectBuilder().apply(body)
    return Project(id, title, tagline, level, hours, icon, accent, b.brief, b.architecture,
        b.stack, b.equivalents, b.courses, b.objectives, b.steps, b.acceptance, b.stretch)
}
