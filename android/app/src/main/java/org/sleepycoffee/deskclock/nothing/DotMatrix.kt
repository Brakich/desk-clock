package org.sleepycoffee.deskclock.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Glyphs {
    private val digits = mapOf(
        '0' to arrayOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
        '1' to arrayOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
        '2' to arrayOf("01110", "10001", "00001", "00010", "00100", "01000", "11111"),
        '3' to arrayOf("11111", "00010", "00100", "00010", "00001", "10001", "01110"),
        '4' to arrayOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
        '5' to arrayOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
        '6' to arrayOf("00110", "01000", "10000", "11110", "10001", "10001", "01110"),
        '7' to arrayOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
        '8' to arrayOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
        '9' to arrayOf("01110", "10001", "10001", "01111", "00001", "00010", "01100")
    )
    val colon = arrayOf("0", "1", "1", "0", "1", "1", "0")
    private val blank = arrayOf("000", "000", "000", "000", "000", "000", "000")

    fun of(c: Char): Array<String> = digits[c] ?: if (c == ':') colon else blank
}

const val CLOCK_CELLS = 25

@Composable
fun DotClock(
    hours: String,
    minutes: String,
    pitch: Dp,
    color: Color,
    colonVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val p = with(LocalDensity.current) { pitch.toPx() }
    val parts = listOf(
        Glyphs.of(hours.getOrElse(0) { '0' }),
        Glyphs.of(hours.getOrElse(1) { '0' }),
        Glyphs.colon,
        Glyphs.of(minutes.getOrElse(0) { '0' }),
        Glyphs.of(minutes.getOrElse(1) { '0' })
    )
    Canvas(modifier.size(pitch * CLOCK_CELLS, pitch * 7)) {
        var x = 0
        parts.forEachIndexed { index, glyph ->
            if (index != 2 || colonVisible) {
                for (row in 0..6) {
                    val line = glyph[row]
                    for (col in line.indices) {
                        if (line[col] == '1') {
                            drawCircle(
                                color = color,
                                radius = p * 0.38f,
                                center = Offset((x + col + 0.5f) * p, (row + 0.5f) * p)
                            )
                        }
                    }
                }
            }
            x += glyph[0].length + 1
        }
    }
}

@Composable
fun DotSeconds(
    second: Int,
    width: Dp,
    color: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val p = with(LocalDensity.current) { width.toPx() } / 60f
    Canvas(modifier.size(width, 6.dp)) {
        for (i in 0..59) {
            val current = i == second
            drawCircle(
                color = if (current) accent else color,
                radius = if (current) p * 0.40f else p * 0.26f,
                alpha = if (current) 1f else if (i < second) 0.72f else 0.26f,
                center = Offset((i + 0.5f) * p, size.height / 2f)
            )
        }
    }
}