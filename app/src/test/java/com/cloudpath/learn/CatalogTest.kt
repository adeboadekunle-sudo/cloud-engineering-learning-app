package com.cloudpath.learn

import com.cloudpath.learn.data.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test fun sixteenModulesMatchTheGuide() {
        assertEquals(16, Catalog.courses.size)
        Catalog.courses.forEachIndexed { i, m ->
            assertEquals("m%02d".format(i + 1), m.id)
            assertEquals(i + 1, m.number)
            assertTrue("${m.id} topics", m.topics.isNotEmpty())
            assertTrue("${m.id} lessons", m.lessons.isNotEmpty())
            assertTrue("${m.id} quiz", m.quiz.size >= 3)
            assertTrue("${m.id} has no lab", Labs.forModule(m.id) != null)
            val ids = m.lessons.map { it.id }
            assertEquals("duplicate lesson ids in ${m.id}", ids.size, ids.toSet().size)
        }
    }
    @Test fun everyLegacyLessonIsInAModule() {
        val keys = Catalog.allLessons.map { it.key }.toSet()
        Catalog.legacyCourses.flatMap { it.lessons }.forEach { assertTrue("orphan ${it.key}", it.key in keys) }
        assertEquals(keys.size, Catalog.allLessons.size)
    }
    @Test fun everyLessonHasAPlatformComparison() {
        Catalog.allLessons.forEach { l ->
            val c = Comparisons.forLesson(l)
            assertTrue("no comparison for ${l.key}", c != null && c.capabilityIds.isNotEmpty() && c.differences.isNotEmpty())
            c!!.capabilityIds.forEach { Comparisons.get(it) }
        }
        Comparisons.byLesson.keys.forEach { assertTrue("unknown lesson $it", Catalog.findLesson(it) != null) }
        val ids = Comparisons.capabilities.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
    @Test fun labsCoverAllThreePlatforms() {
        Labs.all.forEach { lab ->
            lab.steps.filter { it.commands.isNotEmpty() }.forEach { s ->
                assertEquals("${lab.moduleId}: ${s.title}", Platform.entries.toSet(), s.commands.keys)
            }
        }
    }
    @Test fun examsAreWellFormed() {
        assertEquals(6, Exams.all.size)
        assertEquals(setOf(Platform.AWS, Platform.Azure, Platform.GCP), Exams.all.map { it.provider }.toSet())
        Exams.all.forEach { e ->
            assertTrue("${e.id} questions", e.questions.size >= 15)
            e.questions.forEach { q ->
                assertTrue(q.domain in e.domains.indices)
                assertTrue(q.question.answer in q.question.options.indices)
            }
            e.domains.indices.forEach { d -> assertTrue("${e.id} domain $d has no questions", e.questions.any { it.domain == d }) }
            e.moduleIds.forEach { Catalog.course(it) }
            assertTrue(Videos.examCourses.containsKey(e.id))
        }
    }
    @Test fun everyVideoKeyPointsAtARealLesson() {
        Videos.byLesson.keys.forEach { key -> assertTrue("unknown lesson $key", Catalog.findLesson(key) != null) }
        Videos.fullCourses.keys.forEach { id -> assertTrue("unknown module $id", Catalog.courses.any { it.id == id }) }
    }
    @Test fun everyLessonHasAVideo() {
        Catalog.courses.forEach { c -> c.lessons.forEach { l -> assertTrue("no video for ${l.key}", Videos.forLesson(c, l).isNotEmpty()) } }
    }
    @Test fun videoIdsAreUniqueAndWellFormed() {
        val ids = (Videos.byLesson.values.flatten() + Videos.fullCourses.values + Videos.examCourses.values).map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { assertTrue(it, Regex("[A-Za-z0-9_-]{11}").matches(it)) }
    }
    @Test fun projectsAndSkillsReferenceRealModules() {
        assertEquals(20, Projects.all.size)
        Projects.all.forEach { p -> p.courseIds.forEach { id -> assertTrue("${p.id} → $id", Catalog.courses.any { it.id == id }) } }
        Skills.all.forEach { s ->
            s.courseIds.forEach { id -> assertTrue("${s.id} → $id", Catalog.courses.any { it.id == id }) }
            s.projectIds.forEach { id -> assertTrue("${s.id} → $id", Projects.all.any { it.id == id }) }
        }
        Career.roles.flatMap { it.skillIds }.forEach { id -> assertTrue(Skills.all.any { it.id == id }) }
        val terms = glossary.map { it.term }
        assertEquals(terms.size, terms.toSet().size)
    }
}
