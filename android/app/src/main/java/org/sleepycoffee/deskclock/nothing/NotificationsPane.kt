package org.sleepycoffee.deskclock.nothing

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sleepycoffee.deskclock.pc.PcNotification
import org.sleepycoffee.deskclock.pc.PcPrefs

@Composable
fun rememberPcQueue(context: Context = LocalContext.current): List<PcNotification> {
    var items by remember { mutableStateOf(PcPrefs.queue(context)) }
    DisposableEffect(context) {
        val sp = context.getSharedPreferences("deskclock_pc", Context.MODE_PRIVATE)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            items = PcPrefs.queue(context)
        }
        sp.registerOnSharedPreferenceChangeListener(listener)
        onDispose { sp.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return items
}

@Composable
internal fun NothingText(
    text: String,
    size: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    tracking: TextUnit = 0.sp
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(color = color, fontSize = size, letterSpacing = tracking)
    )
}

@Composable
fun NotificationsPane(
    items: List<PcNotification>,
    cardColor: Color,
    innerColor: Color,
    inkColor: Color,
    mutedColor: Color,
    dimColor: Color,
    accent: Color,
    swipeThresholdDp: Int = 90,
    onDismiss: (PcNotification) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
            .background(cardColor).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NothingText("УВЕДОМЛЕНИЯ", 10.sp, inkColor, tracking = 1.6.sp)
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                NothingText("НЕТ НОВЫХ", 11.sp, mutedColor, tracking = 1.4.sp)
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(items, key = { it.key }) { item ->
                    NotificationCard(
                        item, innerColor, inkColor, mutedColor, dimColor,
                        accent, swipeThresholdDp
                    ) { onDismiss(item) }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    item: PcNotification,
    innerColor: Color,
    inkColor: Color,
    mutedColor: Color,
    dimColor: Color,
    accent: Color,
    thresholdDp: Int,
    onDismiss: () -> Unit
) {
    var expanded by remember(item.key) { mutableStateOf(false) }
    var offset by remember(item.key) { mutableStateOf(0f) }
    val threshold = with(androidx.compose.ui.platform.LocalDensity.current) {
        thresholdDp.dp.toPx()
    }

    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(innerColor)
    ) {
        if (offset > 0f) {
            Box(Modifier.fillMaxSize().background(accent.copy(alpha = 0.85f)))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = offset }
                .background(innerColor)
                .pointerInput(item.key, threshold) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        var total = 0f
                        var claimed = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            total += change.position.x - change.previousPosition.x
                            if (!claimed && total > viewConfiguration.touchSlop) claimed = true
                            if (claimed) {
                                offset = total.coerceAtLeast(0f)
                                change.consume()
                            }
                            if (!change.pressed) {
                                if (claimed && offset > threshold) onDismiss()
                                offset = 0f
                                break
                            }
                        }
                    }
                }
                .clickable { expanded = !expanded }
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            NothingText(item.app.uppercase(), 8.5.sp, dimColor, tracking = 1.2.sp)
            NothingText(item.title, 12.5.sp, inkColor)
            NothingText(
                if (expanded) item.text
                else if (item.text.length > 62) item.text.take(62) + "…"
                else item.text,
                11.sp, mutedColor
            )
        }
    }
}