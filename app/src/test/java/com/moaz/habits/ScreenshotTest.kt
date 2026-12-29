package com.moaz.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 30)

    private fun back(n: Int): Set<LocalDate> =
        (0 until n).map { today.minusDays(it.toLong()) }.toSet()

    private fun sample(): List<Habit> = listOf(
        Habit("1", "مذاكرة", "📖", (1..7).toSet(), today.minusDays(60), false, back(12)),
        Habit("2", "رياضة", "🏃", (1..7).toSet(), today.minusDays(60), false, back(4)),
        Habit("3", "قرآن", "🕌", (1..7).toSet(), today.minusDays(60), false, setOf(today.minusDays(1), today.minusDays(2))),
        Habit("4", "مياه 8 كوبايات", "💧", (1..7).toSet(), today.minusDays(60), false, emptySet()),
        Habit("5", "نوم بدري", "🌙", setOf(1, 2, 3, 4, 5), today.minusDays(60), false, emptySet()),
        Habit("6", "قراءة صفحة", "📝", (1..7).toSet(), today.minusDays(60), true, back(9))
    )

    private fun shot(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent {
            HabitsTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.fillMaxSize().background(Bg)) { content() }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun todayView() = shot("today") {
        TodayScreen(
            habits = sample(),
            today = today,
            onToggle = {},
            onOpen = {},
            onAdd = {}
        )
    }

    @Test
    fun detailView() = shot("detail") {
        DetailScreen(
            habit = sample().first(),
            today = today,
            onBack = {},
            onEdit = {},
            onArchiveToggle = {},
            onToggleDay = {}
        )
    }

    @Test
    fun editorView() = shot("editor") {
        EditorScreen(existing = null, today = today, onSave = {}, onBack = {})
    }
}
