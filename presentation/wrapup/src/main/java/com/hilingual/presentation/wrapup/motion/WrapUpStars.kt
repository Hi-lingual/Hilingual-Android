package com.hilingual.presentation.wrapup.motion

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.hilingual.core.designsystem.theme.HilingualTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.random.Random

@Composable
internal fun WrapUpStars(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(7)
        List(65) { Triple(random.nextFloat(), random.nextFloat(), random.nextFloat()) }
    }
    val elapsed = rememberWrapUpElapsedSeconds()
    val enabled = LocalWrapUpMotionEnabled.current
    val white = HilingualTheme.colors.white
    Canvas(modifier = modifier) {
        stars.forEach { (x, y, phase) ->
            drawCircle(
                color = white,
                alpha = (0.3f + phase * 0.6f) * if (enabled && phase < 0.4f) {
                    val cycle = elapsed.value / (1.6f + phase * 5.5f) + phase * 5
                    0.65f + 0.35f * cos(2f * PI.toFloat() * cycle)
                } else {
                    1f
                },
                radius = (0.6f + phase * 0.7f) * density,
                center = Offset(x * size.width, y * size.height),
            )
        }
    }
}
