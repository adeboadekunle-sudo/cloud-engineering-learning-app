package com.cloudpath.learn.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class SkillCategory(val title: String, val blurb: String) {
    Technical("Core technical", "The hands-on engineering skills employers test for"),
    Platform("Platform & delivery", "How modern teams build, ship and run software"),
    Professional("Professional", "The skills that turn technical ability into impact"),
}

/** Self-assessed proficiency. */
enum class Proficiency(val label: String) { None("Not started"), Foundational("Foundational"), Working("Working"), Advanced("Advanced") }

/** A real-world situation where the skill is used, and how to handle it. */
data class Scenario(val situation: String, val approach: String)

data class Skill(
    val id: String,
    val name: String,
    val category: SkillCategory,
    val icon: ImageVector,
    val accent: Color,
    val summary: String,
    val why: String,
    /** What Foundational / Working / Advanced look like. */
    val levels: List<String>,
    val tools: List<String>,
    val onTheJob: List<Scenario>,
    val practice: List<String>,
    val cvBullet: String,
    val interview: List<String>,
    val courseIds: List<String>,
    val projectIds: List<String>,
)

class SkillBuilder {
    var summary = ""; var why = ""; var cv = ""
    val levels = mutableListOf<String>(); val tools = mutableListOf<String>()
    val scenarios = mutableListOf<Scenario>(); val practice = mutableListOf<String>()
    val interview = mutableListOf<String>(); val courses = mutableListOf<String>(); val projects = mutableListOf<String>()
    fun summary(t: String) { summary = t }
    fun why(t: String) { why = t }
    fun levels(foundational: String, working: String, advanced: String) { levels += listOf(foundational, working, advanced) }
    fun tools(vararg t: String) { tools += t }
    fun onTheJob(situation: String, approach: String) { scenarios += Scenario(situation, approach) }
    fun practice(vararg t: String) { practice += t }
    fun cv(t: String) { cv = t }
    fun interview(vararg q: String) { interview += q }
    fun courses(vararg ids: String) { courses += ids }
    fun projects(vararg ids: String) { projects += ids }
}

fun skill(id: String, name: String, category: SkillCategory, icon: ImageVector, accent: Color, body: SkillBuilder.() -> Unit): Skill {
    val b = SkillBuilder().apply(body)
    return Skill(id, name, category, icon, accent, b.summary, b.why, b.levels, b.tools, b.scenarios, b.practice, b.cv, b.interview, b.courses, b.projects)
}
