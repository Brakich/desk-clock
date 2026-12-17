package org.sleepycoffee.deskclock.nothing

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PasswordPrompt(
    cardColor: Color,
    innerColor: Color,
    inkColor: Color,
    mutedColor: Color,
    onSave: (String) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    var value by remember { mutableStateOf("") }

    Box(
        modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.66f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.widthIn(max = 420.dp).clip(RoundedCornerShape(24.dp))
                .background(cardColor).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BasicText(
                "Пароль для разблокировки ПК",
                style = TextStyle(color = inkColor, fontSize = 17.sp)
            )
            BasicText(
                "Сохраняется один раз. Используется при двойном нажатии на замок.",
                style = TextStyle(color = mutedColor, fontSize = 11.sp)
            )
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
                    .background(innerColor).padding(horizontal = 16.dp, vertical = 13.dp)
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    cursorBrush = SolidColor(inkColor),
                    textStyle = TextStyle(color = inkColor, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                        .background(innerColor)
                        .clickable { onSkip() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText("Позже", style = TextStyle(color = mutedColor, fontSize = 12.sp))
                }
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                        .background(inkColor)
                        .clickable { if (value.isNotEmpty()) onSave(value) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText("Сохранить", style = TextStyle(color = cardColor, fontSize = 12.sp))
                }
            }
        }
    }
}