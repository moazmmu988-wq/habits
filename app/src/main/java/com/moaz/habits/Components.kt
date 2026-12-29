package com.moaz.habits

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate

/** دايرة الشيك الكبيرة: بتتضغط باللمس، وبتتحرك بشويّة لما تتعلم. */
@Composable
fun CheckCircle(done: Boolean, size: Int = 54, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (done) 1f else 0.82f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "checkScale"
    )
    val bg by animateColorAsState(if (done) Gold else Color.Transparent, label = "checkBg")
    val ring by animateColorAsState(if (done) Gold else Line, label = "checkRing")
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, ring, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (done) {
            Text(
                text = "✓",
                style = ts(26, FontWeight.Bold, OnGold),
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            )
        } else {
            Box(Modifier.size(16.dp).clip(CircleShape).background(Line))
        }
    }
}

/** صف عادة في شاشة النهاردة. */
@Composable
fun HabitRow(habit: Habit, today: LocalDate, onToggle: () -> Unit, onOpen: () -> Unit) {
    val done = habit.isDoneOn(today)
    val streak = Streaks.current(habit, today)
    val haptic = LocalHapticFeedback.current
    Surface(
        color = if (done) CardHi else Card,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (done) GoldSoft else CardHi),
                contentAlignment = Alignment.Center
            ) {
                Text(habit.emoji, style = ts(23))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.name, style = ts(19, FontWeight.Bold), maxLines = 1)
                Spacer(Modifier.height(2.dp))
                if (streak > 0) {
                    Text("🔥 $streak يوم متواصل", style = ts(13, FontWeight.Normal, Gold), maxLines = 1)
                } else {
                    Text("ابدأ النهاردة", style = ts(13, FontWeight.Normal, TextDim), maxLines = 1)
                }
            }
            Spacer(Modifier.width(8.dp))
            CheckCircle(done = done) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            }
        }
    }
}

/** صف مصغّر لعادة مش من أيام النهاردة. */
@Composable
fun QuietRow(habit: Habit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Card)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(habit.emoji, style = ts(18))
        Spacer(Modifier.width(10.dp))
        Text(habit.name, style = ts(16, FontWeight.Normal, TextDim), maxLines = 1, modifier = Modifier.weight(1f))
        Text(daysLabel(habit.days), style = ts(12, FontWeight.Normal, TextFaint))
    }
}

fun daysLabel(days: Set<Int>): String {
    if (days.size == 7) return "كل يوم"
    if (days.isEmpty()) return "مفيش أيام"
    val order = listOf(6, 7, 1, 2, 3, 4, 5)
    return order.filter { days.contains(it) }.joinToString(" ") {
        when (it) {
            1 -> "ن"
            2 -> "ث"
            3 -> "ر"
            4 -> "خ"
            5 -> "ج"
            6 -> "س"
            else -> "ح"
        }
    }
}

/** كارت الإحصائيات في شاشة العادة. */
@Composable
fun StatCard(title: String, value: String, note: String, modifier: Modifier = Modifier) {
    Surface(color = Card, shape = RoundedCornerShape(22.dp), modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = ts(13, FontWeight.Normal, TextDim))
            Spacer(Modifier.height(6.dp))
            Text(value, style = ts(30, FontWeight.Bold, Gold))
            Spacer(Modifier.height(2.dp))
            Text(note, style = ts(12, FontWeight.Normal, TextFaint))
        }
    }
}

/** شريط تقدّم بسيط مرسوم بإيدينا. */
@Composable
fun ProgressBar(fraction: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(Line)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(CircleShape)
                .background(Gold)
        )
    }
}

/** زر دائري ذهبي (زائد / رجوع). */
@Composable
fun RoundButton(label: String, size: Int = 48, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(CardHi)
            .border(1.dp, Line, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // اتجاه ثابت عشان الأسهم ما تتقلبش في الواجهة العربي
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(label, style = ts(22, FontWeight.Bold, Gold))
        }
    }
}

@Composable
fun RowSpace(width: Int = 10) {
    Spacer(Modifier.width(width.dp))
}

@Composable
fun ColumnSpace(height: Int = 10) {
    Spacer(Modifier.height(height.dp))
}

@Composable
fun StatRow(vararg items: Pair<String, String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { (t, v) -> StatCard(t, v, "", Modifier.weight(1f)) }
    }
}
