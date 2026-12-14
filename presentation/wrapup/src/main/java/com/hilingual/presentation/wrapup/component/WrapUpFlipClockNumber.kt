package com.hilingual.presentation.wrapup.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn50
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import java.util.Locale

@Composable
internal fun WrapUpFlipClockNumber(number: Int, delayMillis: Int, modifier: Modifier = Modifier) {
    val upper = rememberWrapUpProgress(170, delayMillis, CubicBezierEasing(0.42f, 0f, 1f, 1f))
    val lower = rememberWrapUpProgress(190, delayMillis + 170, CubicBezierEasing(0f, 0f, 0.58f, 1f))
    val value = String.format(Locale.US, "%02d", number)
    val white = HilingualTheme.colors.white
    Box(modifier = modifier.size(CLOCK_WIDTH, CLOCK_HEIGHT).clip(RoundedCornerShape(8.dp)).background(white)) {
        ClockNumberFace(value)
        Box(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(CLOCK_HALF_HEIGHT).clipToBounds()
                .graphicsLayer {
                    scaleY = 1f - upper.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
                .background(white),
        ) {
            ClockNumberFace("00")
        }
        if (lower.value < 1f) {
            Box(
                modifier = Modifier.align(
                    Alignment.BottomCenter,
                ).fillMaxWidth().height(CLOCK_HALF_HEIGHT).clipToBounds()
                    .background(white),
            ) {
                ClockNumberFace("00", Modifier.offset(y = -CLOCK_HALF_HEIGHT))
            }
        }
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(CLOCK_HALF_HEIGHT).clipToBounds()
                .graphicsLayer {
                    scaleY = lower.value
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
                .background(white),
        ) {
            ClockNumberFace(value, Modifier.offset(y = -CLOCK_HALF_HEIGHT))
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(CLOCK_HALF_HEIGHT)
                .background(HilingualTheme.colors.black.copy(alpha = 0.08f)),
        )
    }
}

@Composable
private fun ClockNumberFace(value: String, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val text = textMeasurer.measure(
        text = value,
        style = HilingualTheme.typography.wrapUpDisplayEn50.copy(color = HilingualTheme.colors.hilingualOrange),
    )
    Canvas(modifier = modifier.size(CLOCK_WIDTH, CLOCK_HEIGHT)) {
        drawText(
            textLayoutResult = text,
            topLeft = Offset(
                (CLOCK_WIDTH.toPx() - text.size.width) / 2,
                (CLOCK_HEIGHT.toPx() - text.size.height) / 2,
            ),
        )
    }
}

private val CLOCK_WIDTH = 66.dp
private val CLOCK_HEIGHT = 75.dp
private val CLOCK_HALF_HEIGHT = 37.5.dp
