package com.moaz.habits

import java.time.LocalDate

/**
 * عادة واحدة.
 * days: أيام الأسبوع اللي بتتحسب فيها العادة، بأرقام ISO (1 = الاتنين ... 7 = الأحد).
 * done: كل يوم اتعمل فيه، محفوظ كتاريخ.
 */
data class Habit(
    val id: String,
    val name: String,
    val emoji: String,
    val days: Set<Int>,
    val created: LocalDate,
    val archived: Boolean = false,
    val done: Set<LocalDate> = emptySet()
) {
    fun scheduledOn(d: LocalDate): Boolean = days.contains(d.dayOfWeek.value)
    fun isDoneOn(d: LocalDate): Boolean = done.contains(d)
}
