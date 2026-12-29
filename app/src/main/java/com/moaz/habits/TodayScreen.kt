package com.moaz.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun TodayScreen(
    habits: List<Habit>,
    today: LocalDate,
    onToggle: (Habit) -> Unit,
    onOpen: (Habit) -> Unit,
    onAdd: () -> Unit,
    onRestore: (Habit) -> Unit = {}
) {
    val active = habits.filter { !it.archived }
    val todayHabits = active.filter { it.scheduledOn(today) }
    val otherHabits = active.filterNot { it.scheduledOn(today) }
    val archived = habits.filter { it.archived }
    val total = todayHabits.size
    val doneCount = todayHabits.count { it.isDoneOn(today) }
    var showArchived by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Bg).systemBarsPadding()) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("سلسلة عادات", style = ts(13, FontWeight.Normal, TextDim))
                    Spacer(Modifier.height(3.dp))
                    Text(longDate(today), style = ts(26, FontWeight.Bold))
                }
                RoundButton("+") { onAdd() }
            }
            Spacer(Modifier.height(16.dp))
            Surface(color = Card, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$doneCount", style = ts(34, FontWeight.Bold, Gold))
                        Text(" من $total", style = ts(16, FontWeight.Normal, TextDim), modifier = Modifier.padding(bottom = 6.dp))
                        Spacer(Modifier.weight(1f))
                        val finished = total > 0 && doneCount == total
                        Text(
                            text = if (finished) "خلصت النهاردة 🎉" else "لسه فاضل ${total - doneCount}",
                            style = ts(13, FontWeight.Normal, if (finished) Gold else TextDim),
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(if (total == 0) 0f else doneCount.toFloat() / total)
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { SectionLabel("النهاردة") }
            if (todayHabits.isEmpty()) {
                item {
                    Text(
                        text = if (active.isEmpty()) "ابدأ بأول عادة: اضغط + فوق" else "مفيش عادات مظبوطة على النهاردة",
                        style = ts(15, FontWeight.Normal, TextDim)
                    )
                }
            }
            items(todayHabits, key = { it.id }) { h ->
                HabitRow(h, today, onToggle = { onToggle(h) }, onOpen = { onOpen(h) })
            }

            if (otherHabits.isNotEmpty()) {
                item { SectionLabel("أيام تانية") }
                items(otherHabits, key = { it.id }) { h -> QuietRow(h) }
            }

            if (archived.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showArchived = !showArchived }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الأرشيف", style = ts(13, FontWeight.Normal, TextDim))
                        Spacer(Modifier.width(6.dp))
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(CardHi)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("${archived.size}", style = ts(11, FontWeight.Bold, TextDim))
                        }
                        Spacer(Modifier.weight(1f))
                        Text(if (showArchived) "اخفاء" else "عرض", style = ts(13, FontWeight.Normal, Gold))
                    }
                }
                if (showArchived) {
                    items(archived, key = { "arch-" + it.id }) { h ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Card)
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(h.emoji, style = ts(18))
                            Spacer(Modifier.width(10.dp))
                            Text(h.name, style = ts(16, FontWeight.Normal, TextDim), maxLines = 1, modifier = Modifier.weight(1f))
                            Text(
                                "رجّع",
                                style = ts(14, FontWeight.Bold, Gold),
                                modifier = Modifier.clickable { onRestore(h) }.padding(6.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(30.dp)) }
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text, style = ts(13, FontWeight.Normal, TextDim), modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
}

@Composable
fun EmojiTile(emoji: String, size: Int = 56) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardHi),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, style = ts(28))
    }
}
