package com.moaz.habits

import java.time.LocalDate

private val months = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

fun dayName(d: LocalDate): String = when (d.dayOfWeek.value) {
    1 -> "الاتنين"
    2 -> "التلات"
    3 -> "الأربع"
    4 -> "الخميس"
    5 -> "الجمعة"
    6 -> "السبت"
    else -> "الأحد"
}

fun monthName(m: Int): String = months[m - 1]

fun longDate(d: LocalDate): String = "${dayName(d)} ${d.dayOfMonth} ${monthName(d.monthValue)}"

fun monthTitle(year: Int, month: Int): String = "${monthName(month)} $year"

/** عمود اليوم في شبكة بتبدأ بالسبت: السبت = 0 ... الجمعة = 6. */
fun weekCol(d: LocalDate): Int = (d.dayOfWeek.value - 6 + 7) % 7

val weekShort = listOf("س", "ح", "ن", "ث", "ر", "خ", "ج")
