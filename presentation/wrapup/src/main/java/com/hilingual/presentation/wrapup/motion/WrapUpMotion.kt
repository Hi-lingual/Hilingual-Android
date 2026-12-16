package com.hilingual.presentation.wrapup.motion

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.isActive

internal val LocalWrapUpMotionEnabled = staticCompositionLocalOf { true }

@Composable
internal fun rememberWrapUpMotionEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    fun isEnabled() = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    var enabled by remember(resolver) { mutableStateOf(isEnabled()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = isEnabled()
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled
}

@Composable
internal fun rememberWrapUpProgress(
    durationMillis: Int,
    delayMillis: Int = 0,
    easing: Easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f),
): Animatable<Float, AnimationVector1D> {
    val enabled = LocalWrapUpMotionEnabled.current
    val value = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(enabled) {
        if (enabled) {
            value.animateTo(1f, tween(durationMillis, delayMillis, easing))
        } else {
            value.snapTo(1f)
        }
    }
    return value
}

@Composable
internal fun rememberWrapUpOscillation(durationMillis: Int, delayMillis: Int = 0): State<Float> {
    if (!LocalWrapUpMotionEnabled.current) return remember { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "wrapup_oscillation")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMillis),
        ),
        label = "wrapup_oscillation_value",
    )
}

@Composable
internal fun rememberWrapUpElapsedSeconds(): State<Float> {
    val elapsed = remember { mutableFloatStateOf(0f) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val enabled = LocalWrapUpMotionEnabled.current
    LaunchedEffect(owner, enabled) {
        if (!enabled) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            var previous = 0L
            while (kotlinx.coroutines.currentCoroutineContext().isActive) {
                androidx.compose.runtime.withFrameNanos { frame ->
                    if (previous != 0L) elapsed.floatValue += (frame - previous) / 1_000_000_000f
                    previous = frame
                }
            }
        }
    }
    return elapsed
}
