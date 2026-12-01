package com.hilingual.presentation.wrapup.motion

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.hilingual.core.designsystem.theme.HilingualTheme
import kotlin.random.Random

@Composable
internal fun WrapUpStars(modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(7)
        List(65) { Triple(random.nextFloat(), random.nextFloat(), random.nextFloat()) }
    }
    val white = HilingualTheme.colors.white
    Canvas(modifier = modifier) {
        stars.forEach { (x, y, phase) ->
            drawCircle(
                color = white,
                alpha = 0.3f + phase * 0.6f,
                radius = (0.6f + phase * 0.7f) * density,
                center = Offset(x * size.width, y * size.height),
            )
        }
    }
}
