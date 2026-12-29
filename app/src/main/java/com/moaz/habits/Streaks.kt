package com.moaz.habits

import java.time.LocalDate

/** حساب السلاسل. دوال صافية، من غير أندرويد، عشان تتختبر لوحدها. */
object Streaks {

    /**
     * السلسلة الحالية: عدد أيام العادة المتتالية اللي اتعملت.
     * لو النهاردة يوم عادة ولسه ما اتعملش، النهاردة مش بتكسر السلسلة.
     */
    fun current(h: Habit, today: LocalDate): Int {
        if (h.days.isEmpty()) return 0
        var streak = 0
        if (h.scheduledOn(today) && h.isDoneOn(today)) streak++
        var d = today.minusDays(1)
        while (!d.isBefore(h.created)) {
            if (h.scheduledOn(d)) {
                if (h.isDoneOn(d)) streak++ else break
            }
            d = d.minusDays(1)
        }
        return streak
    }

    /** أطول سلسلة في تاريخ العادة. */
    fun best(h: Habit, today: LocalDate): Int {
        if (h.days.isEmpty()) return 0
        var best = 0
        var run = 0
        var d = h.created
        while (!d.isAfter(today)) {
            if (h.scheduledOn(d)) {
                if (h.isDoneOn(d)) {
                    run++
                    if (run > best) best = run
                } else if (!d.isEqual(today)) {
                    run = 0
                }
            }
            d = d.plusDays(1)
        }
        return best
    }

    /** عدد أيام العادة اللي اتعملت في شهر معين. */
    fun doneInMonth(h: Habit, year: Int, month: Int): Int =
        h.done.count { it.year == year && it.monthValue == month }

    /** إجمالي مرات العمل. */
    fun total(h: Habit): Int = h.done.size
}
