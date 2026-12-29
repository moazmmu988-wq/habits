package com.moaz.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

private val emojiChoices = listOf(
    "📖", "🏃", "🕌", "💧", "🧘", "📝", "💪", "🌙",
    "🍎", "🧠", "🎯", "🎧", "☀️", "💰", "🧹", "🚭"
)

@Composable
fun EditorScreen(
    existing: Habit?,
    today: LocalDate,
    onSave: (Habit) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var emoji by remember { mutableStateOf(existing?.emoji ?: "📖") }
    var days by remember { mutableStateOf(existing?.days ?: setOf(1, 2, 3, 4, 5, 6, 7)) }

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
                Text(if (existing == null) "عادة جديدة" else "تعديل العادة", style = ts(15, FontWeight.Bold, TextDim))
            }
            Spacer(Modifier.height(20.dp))

            Text("الاسم", style = ts(13, FontWeight.Normal, TextDim))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("مثال: مذاكرة", style = ts(17, FontWeight.Normal, TextDim)) },
                textStyle = ts(19, FontWeight.Bold),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Line,
                    focusedContainerColor = Card,
                    unfocusedContainerColor = Card,
                    cursorColor = Gold
                )
            )

            Spacer(Modifier.height(20.dp))
            Text("الشكل", style = ts(13, FontWeight.Normal, TextDim))
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                emojiChoices.forEach { e ->
                    val picked = e == emoji
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (picked) GoldSoft else Card)
                            .border(1.5.dp, if (picked) Gold else Line, RoundedCornerShape(16.dp))
                            .clickable { emoji = e },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(e, style = ts(23))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("أيام العادة", style = ts(13, FontWeight.Normal, TextDim))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (d in 1..7) {
                    val on = days.contains(d)
                    val label = when (d) {
                        1 -> "ن"
                        2 -> "ث"
                        3 -> "ر"
                        4 -> "خ"
                        5 -> "ج"
                        6 -> "س"
                        else -> "ح"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(if (on) Gold else Card)
                            .border(1.dp, if (on) Gold else Line, CircleShape)
                            .clickable {
                                days = if (on) days - d else days + d
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = ts(15, FontWeight.Bold, if (on) OnGold else TextDim))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(daysLabel(days), style = ts(12, FontWeight.Normal, TextFaint))

            Spacer(Modifier.height(26.dp))
            Button(
                onClick = {
                    val base = existing ?: Habit(
                        id = HabitStore.newId(),
                        name = "",
                        emoji = emoji,
                        days = days,
                        created = today
                    )
                    onSave(
                        base.copy(
                            name = name.trim(),
                            emoji = emoji,
                            days = days
                        )
                    )
                },
                enabled = name.isNotBlank() && days.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = OnGold,
                    disabledContainerColor = CardHi,
                    disabledContentColor = TextFaint
                )
            ) {
                Text("حفظ", style = ts(18, FontWeight.Bold, OnGold))
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}
