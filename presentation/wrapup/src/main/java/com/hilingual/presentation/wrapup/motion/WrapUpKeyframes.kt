package com.hilingual.presentation.wrapup.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

internal object WrapUpEasings {
    val Ease = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
}

internal fun wrapUpKeyframe(
    progress: Float,
    vararg frames: Pair<Float, Float>,
    easing: (Float) -> Easing = { LinearEasing },
): Float {
    val end = frames.indexOfFirst { it.first >= progress }
    if (end <= 0) return if (end == 0) frames.first().second else frames.last().second
    val start = frames[end - 1]
    val finish = frames[end]
    val fraction = easing(start.first).transform((progress - start.first) / (finish.first - start.first))
    return start.second + (finish.second - start.second) * fraction
}

internal fun wrapUpDigitSteps(value: String, index: Int): Int {
    val digitIndex = value.take(index).count { it.isDigit() }
    val turns = if (value.count { it.isDigit() } == 1) 1 else digitIndex
    return turns * 10 + value[index].digitToInt()
}
