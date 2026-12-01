package com.hilingual.presentation.wrapup.motion

internal fun wrapUpKeyframe(progress: Float, vararg frames: Pair<Float, Float>): Float {
    val end = frames.indexOfFirst { it.first >= progress }
    if (end <= 0) return if (end == 0) frames.first().second else frames.last().second
    val start = frames[end - 1]
    val finish = frames[end]
    val fraction = (progress - start.first) / (finish.first - start.first)
    return start.second + (finish.second - start.second) * fraction
}
