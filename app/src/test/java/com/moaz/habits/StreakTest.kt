package com.moaz.habits

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakTest {

    // 2026-12-30 يوم الأربع (ISO 3)
    private val today = LocalDate.of(2026, 12, 30)
    private val allDays = setOf(1, 2, 3, 4, 5, 6, 7)

    private fun habit(
        days: Set<Int> = allDays,
        done: Set<LocalDate> = emptySet(),
        created: LocalDate = LocalDate.of(2026, 12, 1)
    ) = Habit("h1", "مذاكرة", "📖", days, created, false, done)

    private fun back(n: Int): Set<LocalDate> =
        (0 until n).map { today.minusDays(it.toLong()) }.toSet()

    @Test
    fun weekdayOfTodayIsWednesday() {
        assertEquals(3, today.dayOfWeek.value)
    }

    @Test
    fun todayDoneCountsInStreak() {
        assertEquals(5, Streaks.current(habit(done = back(5)), today))
    }

    @Test
    fun pendingTodayDoesNotBreakStreak() {
        val done = (1..3).map { today.minusDays(it.toLong()) }.toSet()
        assertEquals(3, Streaks.current(habit(done = done), today))
    }

    @Test
    fun missedDayBreaksStreak() {
        val done = setOf(today, today.minusDays(1), today.minusDays(3))
        assertEquals(2, Streaks.current(habit(done = done), today))
    }

    @Test
    fun onlyScheduledDaysCount() {
        // عادة يوم الأربع بس
        val wed = setOf(3)
        val done = setOf(today, LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 16))
        assertEquals(3, Streaks.current(habit(days = wed, done = done), today))
    }

    @Test
    fun streakStopsAtCreationDay() {
        val created = today.minusDays(2)
        val done = back(6)
        assertEquals(3, Streaks.current(habit(done = done, created = created), today))
    }

    @Test
    fun bestStreakFindsLongestRun() {
        val done = (10..13).map { today.minusDays(it.toLong()) }.toSet() + back(2)
        assertEquals(4, Streaks.best(habit(done = done), today))
    }

    @Test
    fun bestStreakCountsOnlyScheduledDays() {
        val wed = setOf(3)
        val done = setOf(today, LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 9))
        assertEquals(4, Streaks.best(habit(days = wed, done = done), today))
    }

    @Test
    fun bestStreakIsAtLeastCurrent() {
        val done = back(7)
        val h = habit(done = done)
        assertEquals(7, Streaks.current(h, today))
        assertEquals(7, Streaks.best(h, today))
    }

    @Test
    fun emptyScheduleHasNoStreak() {
        assertEquals(0, Streaks.current(habit(days = emptySet(), done = back(5)), today))
        assertEquals(0, Streaks.best(habit(days = emptySet(), done = back(5)), today))
    }

    @Test
    fun monthCountAndTotal() {
        val done = back(10)
        val h = habit(done = done)
        assertEquals(10, Streaks.total(h))
        assertEquals(10, Streaks.doneInMonth(h, 2026, 12))
        assertEquals(0, Streaks.doneInMonth(h, 2026, 11))
    }

    @Test
    fun weekColumnStartsOnSaturday() {
        assertEquals(0, weekCol(LocalDate.of(2026, 12, 26))) // السبت
        assertEquals(1, weekCol(LocalDate.of(2026, 12, 27))) // الأحد
        assertEquals(6, weekCol(LocalDate.of(2026, 12, 25))) // الجمعة
    }
}
