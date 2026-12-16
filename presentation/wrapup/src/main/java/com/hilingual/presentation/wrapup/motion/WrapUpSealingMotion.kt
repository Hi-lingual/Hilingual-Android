package com.hilingual.presentation.wrapup.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

internal data class WrapUpSealSpark(val delta: Offset, val radius: Float, val delayMillis: Float, val color: Color)

internal val wrapUpSealSparks = listOf(
    WrapUpSealSpark(Offset(104.7f, 0.1f), 3.43f, 4750.0f, Color(0xFFFFFFFF)),
    WrapUpSealSpark(Offset(64.9f, -69.8f), 4.05f, 4480.0f, Color(0xFFFFD666)),
    WrapUpSealSpark(Offset(-89.2f, 14.1f), 3.16f, 4602.0f, Color(0xFFFFAA78)),
    WrapUpSealSpark(Offset(62.8f, 68.5f), 4.26f, 4706.0f, Color(0xFFFFAA78)),
    WrapUpSealSpark(Offset(-54.6f, 44.4f), 3.15f, 4630.0f, Color(0xFFFFAA78)),
    WrapUpSealSpark(Offset(-95.3f, -55.9f), 3.94f, 4564.0f, Color(0xFFFFFFFF)),
    WrapUpSealSpark(Offset(-47.8f, 112.5f), 2.53f, 4653.0f, Color(0xFFFFFFFF)),
    WrapUpSealSpark(Offset(-113.2f, -52.4f), 2.54f, 4569.0f, Color(0xFFFFD666)),
    WrapUpSealSpark(Offset(84.3f, -64.8f), 2.79f, 4471.0f, Color(0xFFFFD666)),
    WrapUpSealSpark(Offset(90.8f, -21.4f), 5.2f, 4449.0f, Color(0xFFFFFFFF)),
    WrapUpSealSpark(Offset(-27.6f, -118.8f), 5.35f, 4525.0f, Color(0xFFFFFFFF)),
    WrapUpSealSpark(Offset(67.4f, 104.5f), 5.34f, 4698.0f, Color(0xFFFFAA78)),
    WrapUpSealSpark(Offset(134.9f, -0.2f), 3.79f, 4436.0f, Color(0xFFFFFFFF)),
    WrapUpSealSpark(Offset(-51.3f, -40.7f), 5.36f, 4557.0f, Color(0xFFFFAA78)),
    WrapUpSealSpark(Offset(-84.2f, 101.5f), 2.5f, 4640.0f, Color(0xFFFFD666)),
    WrapUpSealSpark(Offset(108.2f, -30.7f), 4.54f, 4451.0f, Color(0xFFFFD666)),
    WrapUpSealSpark(Offset(62.5f, -73.9f), 5.28f, 4482.0f, Color(0xFFFFAA78)),
    WrapUpSealSpark(Offset(-121.2f, 54.9f), 4.02f, 4616.0f, Color(0xFFFFFFFF)),
)

private val sealShakeX = arrayOf(
    0.0f to 0.0f,
    0.0333f to 2.39f,
    0.0667f to 2.5f,
    0.1f to 0.85f,
    0.1333f to -0.96f,
    0.16670000000000001f to -1.64f,
    0.2f to -1.0f,
    0.23329999999999998f to 0.16f,
    0.2667f to 0.91f,
    0.3f to 0.84f,
    0.3333f to 0.2f,
    0.3667f to -0.41f,
    0.4f to -0.58f,
    0.43329999999999996f to -0.3f,
    0.4667f to 0.11f,
    0.5f to 0.34f,
    0.5333f to 0.27f,
    0.5667f to 0.03f,
    0.6f to -0.17f,
    0.6333f to -0.2f,
    0.6667000000000001f to -0.09f,
    0.7f to 0.06f,
    0.7333f to 0.12f,
    0.7667f to 0.09f,
    0.8f to -0.0f,
    0.8332999999999999f to -0.07f,
    0.8667f to -0.07f,
    0.9f to -0.02f,
    0.9333f to 0.03f,
    0.9667f to 0.04f,
    1.0f to 0.0f,
)

private val sealShakeY = arrayOf(
    0.0f to 1.5f,
    0.0333f to 0.91f,
    0.0667f to 0.0f,
    0.1f to -0.67f,
    0.1333f to -0.82f,
    0.16670000000000001f to -0.51f,
    0.2f to -0.01f,
    0.23329999999999998f to 0.37f,
    0.2667f to 0.45f,
    0.3f to 0.28f,
    0.3333f to 0.01f,
    0.3667f to -0.2f,
    0.4f to -0.25f,
    0.43329999999999996f to -0.15f,
    0.4667f to -0.01f,
    0.5f to 0.11f,
    0.5333f to 0.14f,
    0.5667f to 0.09f,
    0.6f to 0.0f,
    0.6333f to -0.06f,
    0.6667000000000001f to -0.07f,
    0.7f to -0.05f,
    0.7333f to -0.0f,
    0.7667f to 0.03f,
    0.8f to 0.04f,
    0.8332999999999999f to 0.03f,
    0.8667f to 0.0f,
    0.9f to -0.02f,
    0.9333f to -0.02f,
    0.9667f to -0.01f,
    1.0f to 0.0f,
)

internal fun wrapUpSealShake(progress: Float): Offset = Offset(
    wrapUpKeyframe(progress, *sealShakeX),
    wrapUpKeyframe(progress, *sealShakeY),
)

internal fun wrapUpEnvelopeArc(timeMillis: Float): Float = wrapUpKeyframe(
    timeMillis,
    0f to 0f, 314.15f to 3.5f, 628.3f to 0f, 942.45f to -3.5f, 1256.6f to 0f,
    1299.91f to 0f, 1725.08f to -34f, 2149.945f to 0f, 3050f to 0f,
    easing = { start ->
        when {
            start < 1256.6f -> WrapUpEasings.EaseInOut
            start == 1299.91f -> CubicBezierEasing(0.393f, 0.008f, 0.667f, 1.009f)
            start == 1725.08f -> CubicBezierEasing(0.333f, -0.009f, 0.607f, 0.992f)
            else -> androidx.compose.animation.core.LinearEasing
        }
    },
)
