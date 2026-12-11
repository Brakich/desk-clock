package org.sleepycoffee.deskclock.nothing

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer

@Composable
fun GifPane(
    bytes: ByteArray?,
    cardColor: Color,
    innerColor: Color,
    inkColor: Color,
    mutedColor: Color,
    fit: String = "contain",
    zoomPercent: Int = 100,
    radiusDp: Int = 16,
    modifier: Modifier = Modifier
) {
    if (bytes == null) {
        Box(
            modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
                .background(cardColor).padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.widthIn(max = 280.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BasicTextCentered("GIF можно поставить в приложении", 13.sp, inkColor)
                BasicTextCentered(
                    "Откройте DeskClock на Windows, раздел «Гифка», и выберите файл.",
                    10.5.sp, mutedColor
                )
            }
        }
        return
    }

    val context = LocalContext.current
    val drawable = remember(bytes) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeDrawable(ImageDecoder.createSource(ByteBuffer.wrap(bytes)))
            } else {
                BitmapDrawable(
                    context.resources,
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                )
            }
        }.getOrNull()
    }

    Box(
        modifier.fillMaxSize().clip(RoundedCornerShape(radiusDp.dp)).background(innerColor),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val s = zoomPercent / 100f
                scaleX = s
                scaleY = s
            },
            factory = { ctx ->
                ImageView(ctx).apply {
                    colorFilter = null
                    imageTintList = null
                }
            },
            update = { view ->
                view.scaleType = when (fit) {
                    "cover" -> ImageView.ScaleType.CENTER_CROP
                    "fill" -> ImageView.ScaleType.FIT_XY
                    else -> ImageView.ScaleType.FIT_CENTER
                }
                view.setImageDrawable(drawable)
                if (drawable is AnimatedImageDrawable && !drawable.isRunning) drawable.start()
            }
        )
        DisposableEffect(drawable) {
            onDispose { if (drawable is AnimatedImageDrawable) drawable.stop() }
        }
    }
}

@Composable
private fun BasicTextCentered(text: String, size: androidx.compose.ui.unit.TextUnit, color: Color) {
    androidx.compose.foundation.text.BasicText(
        text = text,
        style = androidx.compose.ui.text.TextStyle(
            color = color,
            fontSize = size,
            textAlign = TextAlign.Center
        )
    )
}