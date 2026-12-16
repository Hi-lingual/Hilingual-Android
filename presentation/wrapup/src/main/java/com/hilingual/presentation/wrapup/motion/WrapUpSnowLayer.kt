package com.hilingual.presentation.wrapup.motion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.hilingual.core.designsystem.theme.HilingualTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.isActive

private data class SnowTier(
    val size: Float,
    val alpha: Float,
    val speed: Float,
    val amplitude: Float,
    val swayPeriod: Float,
    val baseCount: Float,
    val minCount: Int,
)

private data class SnowFlake(val x: Float, val tier: SnowTier, val fallPhase: Float, val swayPhase: Float)

@Composable
internal fun WrapUpSnowLayer(modifier: Modifier = Modifier) {
    val enabled = LocalWrapUpMotionEnabled.current
    val seed = remember { Random.nextLong() }
    val startNanos = remember { System.nanoTime() }
    val lifecycleOwner = LocalLifecycleOwner.current
    if (!enabled) return
    BoxWithConstraints(modifier) {
        val width = maxWidth.value
        val height = maxHeight.value
        val flakes = remember(width, height, seed) {
            val random = Random(seed)
            listOf(
                SnowTier(2f, 0.35f, 44f, 4f, 8f, 22f, 1),
                SnowTier(3f, 0.60f, 60f, 8f, 7f, 14f, 1),
                SnowTier(4.5f, 0.90f, 84f, 12f, 5.5f, 7f, 7),
            ).flatMap { tier ->
                val count = max(tier.minCount, (tier.baseCount * width * height / (375f * 812f)).roundToInt())
                List(count) {
                    SnowFlake(
                        x = random.nextFloat() * (width - 6f).coerceAtLeast(0f) + tier.size / 2,
                        tier = tier,
                        fallPhase = random.nextFloat(),
                        swayPhase = random.nextFloat(),
                    )
                }
            }
        }
        var seconds by remember { mutableFloatStateOf((System.nanoTime() - startNanos) / 1_000_000_000f) }
        LaunchedEffect(lifecycleOwner, startNanos) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (isActive) withFrameNanos { seconds = (it - startNanos) / 1_000_000_000f }
            }
        }
        val white = HilingualTheme.colors.white
        Canvas(Modifier.fillMaxSize()) {
            val time = seconds
            val travel = height + 24f
            for (flake in flakes) {
                val progress = (time * flake.tier.speed / travel + flake.fallPhase) % 1f
                val x = flake.x - flake.tier.amplitude *
                    cos(2f * PI.toFloat() * (time / flake.tier.swayPeriod + flake.swayPhase))
                drawCircle(
                    color = white,
                    alpha = flake.tier.alpha,
                    radius = flake.tier.size / 2f * density,
                    center = Offset(x * density, (-12f + progress * travel) * density),
                )
            }
        }
    }
}
