package com.moaz.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun DetailScreen(
    habit: Habit,
    today: LocalDate,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onArchiveToggle: () -> Unit,
    onToggleDay: (LocalDate) -> Unit
) {
    var month by remember { mutableStateOf(YearMonth.from(today)) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundButton("›") { onBack() }
                Spacer(Modifier.weight(1f))
                Text(
                    if (habit.archived) "عادة مؤرشفة" else "عادة",
                    style = ts(13, FontWeight.Normal, TextDim)
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiTile(habit.emoji, 58)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(habit.name, style = ts(25, FontWeight.Bold), maxLines = 2)
                    Spacer(Modifier.height(2.dp))
                    Text(daysLabel(habit.days), style = ts(13, FontWeight.Normal, TextDim))
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("السلسلة الحالية", "${Streaks.current(habit, today)}", "يوم", Modifier.weight(1f))
                StatCard("أطول سلسلة", "${Streaks.best(habit, today)}", "يوم", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    "الشهر ده",
                    "${Streaks.doneInMonth(habit, month.year, month.monthValue)}",
                    "يوم",
                    Modifier.weight(1f)
                )
                StatCard("الإجمالي", "${Streaks.total(habit)}", "مرة", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Surface(color = Card, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoundButton("‹", 34) { month = month.minusMonths(1) }
                        Text(
                            monthTitle(month.year, month.monthValue),
                            style = ts(16, FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        RoundButton("›", 34) { month = month.plusMonths(1) }
                    }
                    Spacer(Modifier.height(12.dp))
                    MonthGrid(habit, month, today, onToggleDay)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = OnGold)
                ) {
                    Text("تعديل", style = ts(17, FontWeight.Bold, OnGold))
                }
                OutlinedButton(
                    onClick = onArchiveToggle,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        if (habit.archived) "رجّع من الأرشيف" else "أرشفة",
                        style = ts(16, FontWeight.Bold, TextDim)
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun MonthGrid(habit: Habit, month: YearMonth, today: LocalDate, onToggleDay: (LocalDate) -> Unit) {
    val first = month.atDay(1)
    val length = month.lengthOfMonth()
    val lead = weekCol(first)
    val rows = (lead + length + 6) / 7

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            weekShort.forEach { label ->
                Text(
                    label,
                    style = ts(11, FontWeight.Normal, TextDim),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val index = r * 7 + c - lead
                    if (index < 0 || index >= length) {
                        Box(Modifier.weight(1f).height(42.dp))
                    } else {
                        val day = month.atDay(index + 1)
                        DayCell(habit, day, today, onToggleDay, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    habit: Habit,
    day: LocalDate,
    today: LocalDate,
    onToggleDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val done = habit.isDoneOn(day)
    val scheduled = habit.scheduledOn(day)
    val future = day.isAfter(today)
    val beforeStart = day.isBefore(habit.created)

    val bg = if (done) Gold else if (day.isEqual(today)) GoldSoft else CardHi
    val textColor = when {
        done -> OnGold
        future -> TextFaint
        scheduled -> TextMain
        else -> TextFaint
    }
    val border = when {
        day.isEqual(today) -> Gold
        done -> Gold
        scheduled && !future && !beforeStart -> Line
        else -> Line
    }

    Box(modifier.height(42.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(bg)
                .border(1.dp, border, CircleShape)
                .clickable(enabled = !future && !beforeStart) { onToggleDay(day) },
            contentAlignment = Alignment.Center
        ) {
            Text("${day.dayOfMonth}", style = ts(13, FontWeight.Bold, textColor))
        }
    }
}
