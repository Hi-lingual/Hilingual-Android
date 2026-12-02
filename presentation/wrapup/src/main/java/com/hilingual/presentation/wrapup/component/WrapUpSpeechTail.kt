package com.hilingual.presentation.wrapup.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

internal fun Modifier.wrapUpSpeechTail(color: Color): Modifier = drawBehind {
    val halfWidth = 7.dp.toPx()
    val tail = Path().apply {
        moveTo(size.width / 2 - halfWidth, size.height - 1.dp.toPx())
        lineTo(size.width / 2, size.height + 7.dp.toPx())
        lineTo(size.width / 2 + halfWidth, size.height - 1.dp.toPx())
        close()
    }
    drawPath(tail, color)
}
