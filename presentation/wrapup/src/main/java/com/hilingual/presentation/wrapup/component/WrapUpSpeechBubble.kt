package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.hilingual.core.common.extension.dropShadow

internal fun Modifier.wrapUpSpeechBubble(color: Color): Modifier {
    val shape = RoundedCornerShape(19.dp)
    return dropShadow(
        shape = shape,
        color = Color.Black,
        alpha = 0.25f,
        offsetX = 0.dp,
        offsetY = 6.dp,
        spread = 0.dp,
        blur = 16.dp,
    )
        .drawBehind {
            val tailSize = 12.dp.toPx()
            val tailCenter = Offset(size.width / 2f, size.height - 1.dp.toPx())
            rotate(degrees = 45f, pivot = tailCenter) {
                drawRoundRect(
                    color = color,
                    topLeft = tailCenter - Offset(tailSize / 2f, tailSize / 2f),
                    size = Size(tailSize, tailSize),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                )
            }
        }
        .background(color, shape)
}
