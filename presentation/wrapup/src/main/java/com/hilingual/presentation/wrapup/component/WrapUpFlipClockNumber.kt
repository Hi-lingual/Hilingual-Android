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
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import java.util.Locale

@Composable
internal fun WrapUpFlipClockNumber(number: Int, delayMillis: Int, modifier: Modifier = Modifier) {
    val upper = rememberWrapUpProgress(170, delayMillis, CubicBezierEasing(0.42f, 0f, 1f, 1f))
    val lower = rememberWrapUpProgress(190, delayMillis + 170, CubicBezierEasing(0f, 0f, 0.58f, 1f))
    val value = String.format(Locale.US, "%02d", number)
    val white = HilingualTheme.colors.white
    Box(modifier = modifier.size(56.dp, 66.dp).clip(RoundedCornerShape(8.dp)).background(white)) {
        ClockNumberFace(value)
        Box(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(33.dp).clipToBounds()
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
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(33.dp).clipToBounds()
                    .background(white),
            ) {
                ClockNumberFace("00", Modifier.offset(y = (-33).dp))
            }
        }
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(33.dp).clipToBounds()
                .graphicsLayer {
                    scaleY = lower.value
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
                .background(white),
        ) {
            ClockNumberFace(value, Modifier.offset(y = (-33).dp))
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(
                33.dp,
            ).background(HilingualTheme.colors.black.copy(alpha = 0.08f)),
        )
    }
}

@Composable
private fun ClockNumberFace(value: String, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val text = textMeasurer.measure(
        text = value,
        style = HilingualTheme.typography.wrapUpDisplayEn40.copy(color = HilingualTheme.colors.hilingualOrange),
    )
    Canvas(modifier = modifier.size(56.dp, 66.dp)) {
        drawText(
            textLayoutResult = text,
            topLeft = Offset((56.dp.toPx() - text.size.width) / 2, (66.dp.toPx() - text.size.height) / 2),
        )
    }
}
