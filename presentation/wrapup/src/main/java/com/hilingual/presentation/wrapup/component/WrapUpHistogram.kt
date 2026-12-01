package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.sp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpMist
import kotlin.math.max
import kotlin.math.sqrt
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun WrapUpHistogram(counts: ImmutableList<Int>, modifier: Modifier = Modifier) {
    val white = HilingualTheme.colors.white
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = size.minDimension / 290f
            val largest = max(1, counts.maxOrNull() ?: 0)
            repeat(24) { hour ->
                val count = counts.getOrElse(hour) { 0 }.coerceAtLeast(0)
                val width = max(1f, 11f * sqrt(count.toFloat() / largest)) * scale
                val length = width * 3.5f
                rotate(hour * 15f) {
                    drawRoundRect(
                        color = white,
                        topLeft = Offset(center.x - width / 2, center.y - 88f * scale - length),
                        size = Size(width, length),
                        cornerRadius = CornerRadius(width / 2),
                    )
                }
            }
        }
        listOf(
            "0" to Alignment.TopCenter,
            "6" to Alignment.CenterEnd,
            "12" to Alignment.BottomCenter,
            "18" to Alignment.CenterStart,
        ).forEach { (text, alignment) ->
            Text(
                text = text,
                color = HilingualTheme.colors.wrapUpMist,
                fontSize = 10.sp,
                modifier = Modifier.align(alignment),
            )
        }
    }
}
