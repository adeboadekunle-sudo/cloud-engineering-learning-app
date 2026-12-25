package com.cloudpath.learn

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.ComponentActivity
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.ui.theme.CloudPathTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val out = File(System.getProperty("shots.dir") ?: "build/shots").apply { mkdirs() }

    private fun shot(name: String) {
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1500)
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(Canvas(bmp)) }
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun seed() {
        val store = ProgressStore(ApplicationProvider.getApplicationContext())
        store.updateName("Alex")
        val f = Catalog.courses[0]
        f.lessons.forEach { store.setDone(f, it, true) }
        store.recordQuiz(f, 5)
        val l = Catalog.courses[1]
        store.setDone(l, l.lessons[0], true)
        store.openLesson(l, l.lessons[1])
        val ps = com.cloudpath.learn.data.Projects.all
        ps[0].steps.indices.forEach { store.setStep(ps[0], it, true) }
        store.setStep(ps[1], 0, true); store.setStep(ps[1], 1, true)
        store.recordExam(com.cloudpath.learn.data.Exams.byId("aws-clf"), 82)
    }

    @Test fun light() = run(false)

    @Test @Config(qualifiers = "w400dp-h860dp-night-xhdpi") fun dark() = run(true)

    private fun run(dark: Boolean) {
        seed()
        val sfx = if (dark) "-dark" else ""
        rule.setContent { CloudPathTheme(dark) { AppRoot() } }
        shot("01-home$sfx")
        if (dark) return
        rule.onNodeWithText("Learn").performClick(); shot("02-learn")
        rule.onNodeWithText("Comparison sheets").performClick(); shot("03-compare")
        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithText("Exams").performClick(); shot("04-exams")
        rule.onNodeWithText("AZ-104").performClick(); shot("05-exam-detail")
        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithText("Projects").performClick(); shot("06-projects")
        rule.onNodeWithText("Skills").performClick(); shot("07-skills")
        rule.onNodeWithText("Home").performClick()
        rule.onNodeWithText("Resume lesson").performClick(); shot("08-lesson")
        rule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Platform comparison")); shot("09-lesson-comparison")
        rule.onNodeWithContentDescription("Back").performClick(); shot("10-module")
        rule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Services across platforms")); shot("11-module-services")
        rule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("A controlled learning environment", substring = true))
        rule.onNodeWithText("A controlled learning environment", substring = true).performClick(); shot("12-lab")
        rule.onNodeWithText("Azure").performClick()
        rule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Add a location guardrail")); shot("13-lab-steps-azure")
        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithContentDescription("Your progress").performClick(); shot("15-progress")
    }
}
