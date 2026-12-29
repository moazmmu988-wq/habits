package com.moaz.habits

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.time.LocalDate

sealed interface Screen {
    data object Today : Screen
    data class Detail(val id: String) : Screen
    data class Editor(val id: String?) : Screen
}

@Composable
fun HabitsApp(store: HabitStore) {
    val habits by store.habits.collectAsState()
    val today = remember { LocalDate.now() }
    var screen by remember { mutableStateOf<Screen>(Screen.Today) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().background(Bg)) {
            when (val s = screen) {
                is Screen.Today -> TodayScreen(
                    habits = habits,
                    today = today,
                    onToggle = { h -> store.toggle(h.id, today) },
                    onOpen = { h -> screen = Screen.Detail(h.id) },
                    onAdd = { screen = Screen.Editor(null) },
                    onRestore = { h -> store.setArchived(h.id, false) }
                )

                is Screen.Detail -> {
                    val habit = habits.firstOrNull { it.id == s.id }
                    if (habit == null) {
                        TodayScreen(
                            habits = habits,
                            today = today,
                            onToggle = { h -> store.toggle(h.id, today) },
                            onOpen = { h -> screen = Screen.Detail(h.id) },
                            onAdd = { screen = Screen.Editor(null) },
                            onRestore = { h -> store.setArchived(h.id, false) }
                        )
                    } else {
                        DetailScreen(
                            habit = habit,
                            today = today,
                            onBack = { screen = Screen.Today },
                            onEdit = { screen = Screen.Editor(habit.id) },
                            onArchiveToggle = {
                                store.setArchived(habit.id, !habit.archived)
                                screen = Screen.Today
                            },
                            onToggleDay = { d -> store.toggle(habit.id, d) }
                        )
                    }
                }

                is Screen.Editor -> {
                    val editing = s.id?.let { id -> habits.firstOrNull { it.id == id } }
                    EditorScreen(
                        existing = editing,
                        today = today,
                        onSave = { h ->
                            store.upsert(h)
                            screen = Screen.Today
                        },
                        onBack = { screen = Screen.Today }
                    )
                }
            }
        }
    }

    BackHandler(enabled = screen != Screen.Today) {
        screen = Screen.Today
    }
}
