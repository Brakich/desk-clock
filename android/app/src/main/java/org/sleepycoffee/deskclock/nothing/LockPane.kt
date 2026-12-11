package org.sleepycoffee.deskclock.nothing

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun LockPane(
    connected: Boolean,
    cardColor: Color,
    inkColor: Color,
    dimColor: Color,
    accent: Color,
    holdMillis: Long = 1200L,
    doubleTapMillis: Long = 300L,
    onLock: () -> Unit,
    onUnlock: () -> Unit,
    onShutdown: () -> Unit,
    modifier: Modifier = Modifier
) {
    var progress by remember { mutableStateOf(0f) }

    Box(
        modifier.fillMaxSize().clip(CircleShape).background(cardColor),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(inkColor.copy(alpha = 0.07f))
                .pointerInput(connected, holdMillis, doubleTapMillis) {
                    if (!connected) return@pointerInput
                    coroutineScope {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            var fired = false
                            val hold = launch {
                                val start = SystemClock.uptimeMillis()
                                while (true) {
                                    val value = ((SystemClock.uptimeMillis() - start) /
                                        holdMillis.toFloat()).coerceIn(0f, 1f)
                                    progress = value
                                    if (value >= 1f) { fired = true; onShutdown(); break }
                                    delay(16)
                                }
                            }
                            val up = waitForUpOrCancellation()
                            hold.cancel()
                            progress = 0f
                            if (fired || up == null) return@awaitEachGesture
                            up.consume()

                            val second = withTimeoutOrNull(doubleTapMillis) { awaitFirstDown() }
                            if (second == null) {
                                onLock()
                            } else {
                                second.consume()
                                val up2 = waitForUpOrCancellation()
                                if (up2 != null) { up2.consume(); onUnlock() }
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (progress > 0f) {
                Canvas(Modifier.fillMaxSize(0.9f)) {
                    val stroke = 4.dp.toPx()
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke)
                    )
                }
            }
            LockGlyph(
                tint = if (progress > 0f) accent else if (connected) inkColor else dimColor,
                modifier = Modifier.fillMaxSize(0.40f)
            )
        }
    }
}

@Composable
private fun LockGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f

        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            style = Stroke(stroke, cap = StrokeCap.Round),
            topLeft = Offset(w * 0.26f, h * 0.06f),
            size = Size(w * 0.48f, h * 0.44f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.44f),
            size = Size(w * 0.72f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            style = Stroke(stroke)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.60f),
            end = Offset(w * 0.5f, h * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}