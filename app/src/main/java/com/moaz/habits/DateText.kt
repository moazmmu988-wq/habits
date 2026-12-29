package com.moaz.habits

import java.time.LocalDate

private val months = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

fun dayName(d: LocalDate): String = when (d.dayOfWeek.value) {
    1 -> "الاثنين"
    2 -> "الثلاثاء"
    3 -> "الأربعاء"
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

/** ترتيب أيام الأسبوع زي شبكة الشهر: السبت أول يوم. */
val dayOrder = listOf(6, 7, 1, 2, 3, 4, 5)

/** اسم مختصر بس مقروء لكل يوم. */
fun dayShort(iso: Int): String = when (iso) {
    1 -> "اثن"
    2 -> "ثلا"
    3 -> "أرب"
    4 -> "خمي"
    5 -> "جمع"
    6 -> "سبت"
    else -> "أحد"
}
