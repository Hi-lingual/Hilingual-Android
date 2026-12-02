package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpDisplayKo28
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.delay
import com.hilingual.core.designsystem.R as DesignR

@Composable
internal fun WrapUpSealingScene(year: Int, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val enabled = LocalWrapUpMotionEnabled.current
    val progress = rememberWrapUpProgress(5750, easing = LinearEasing)
    LaunchedEffect(enabled) {
        if (enabled) delay(5750)
        onFinished()
    }
    // Read frame state inside layer/draw callbacks so the scene is not recomposed every frame.
    val motion = remember(progress) {
        object {
            val time get() = progress.value * 5750f
            val smooth = CubicBezierEasing(0.333f, 0f, 0.667f, 1f)
            val easeOut = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)
            val camera get() = smooth.transform(((time - 3250f) / 900f).coerceIn(0f, 1f))
            val riseEasing = CubicBezierEasing(0.33f, 1.317f, 0.652f, 1.007f)
            val keyEasing = CubicBezierEasing(0.333f, 1.73f, 0.667f, 1f)
            val rise get() = riseEasing.transform(((time - 700f) / 850f).coerceIn(0f, 1f))
            val shutter get() = easeOut.transform(((time - 4350f) / 350f).coerceIn(0f, 1f))
            val keyTime get() = ((time - 4650f) / 350f).coerceIn(0f, 1f)
            val keyScale get() = keyEasing.transform(keyTime)
            val message get() = easeOut.transform(((time - 5150f) / 550f).coerceIn(0f, 1f))
            val bodyWidth get() = 291f + 223f * camera
            val bodyHeight get() = 415f + 318f * camera
            val bodyTop get() = 82f - 4f * camera + 620f * (1f - rise)
            val shakeTime get() = ((time - 4750f) / 500f).coerceIn(0f, 1f)
            val shakeX get() = if (time in
                4750f..5250f
            ) {
                sin(shakeTime * PI.toFloat() * 10) * 3f * exp(-4f * shakeTime)
            } else {
                0f
            }
            val shakeY get() = if (time in
                4750f..5250f
            ) {
                cos(shakeTime * PI.toFloat() * 8) * 1.5f * exp(-4f * shakeTime)
            } else {
                0f
            }
        }
    }
    val showEnvelope by remember { derivedStateOf { motion.time < 3200f } }
    val white = HilingualTheme.colors.white
    Box(modifier = modifier.clipToBounds()) {
        Text(
            text = "TIME CAPSULE",
            style = HilingualTheme.typography.wrapUpDisplayEn40,
            modifier = Modifier.align(Alignment.TopCenter).graphicsLayer {
                alpha = 1f - ((motion.time - 4200f) / 400f).coerceIn(0f, 1f)
            },
        )
        Box(
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 78.dp)
                .wrapContentSize(Alignment.TopCenter, unbounded = true).requiredSize(514.dp, 733.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    scaleX = motion.bodyWidth / 514f
                    scaleY = motion.bodyHeight / 733f
                    translationX = (8f * motion.camera + motion.shakeX).dp.toPx()
                    translationY = (motion.bodyTop - 78f + motion.shakeY).dp.toPx()
                },
        ) {
            Image(
                painter = painterResource(R.drawable.img_wrapup_capsule_body),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            Icon(
                painter = painterResource(DesignR.drawable.img_logo_small_gray),
                contentDescription = null,
                tint = white,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = 36.dp)
                    .size(253.dp, 51.dp),
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val factor = size.width / 514f
                val left = 128.6f * factor
                val top = 169.267f * factor
                drawRect(
                    Color(0xFFD94313),
                    Offset(left, top),
                    Size(254.3f * factor, 77.22f * factor * motion.shutter),
                )
                if (motion.keyTime > 0f) {
                    val center = Offset(255.6f * factor, 200.267f * factor)
                    scale(motion.keyScale.coerceAtLeast(0.001f), pivot = center) {
                        val alpha = ((motion.time - 4650f) / 100f).coerceIn(0f, 1f)
                        drawCircle(Color(0xFF212121), 15f * factor, center, alpha)
                        drawRect(
                            Color(0xFF212121),
                            Offset(249.6f * factor, 200.267f * factor),
                            Size(
                                12f * factor,
                                30f * factor,
                            ),
                            alpha,
                        )
                    }
                }
            }
        }
        if (showEnvelope) {
            Box(
                modifier = Modifier.fillMaxSize().drawWithContent {
                    clipRect(bottom = if (motion.time >= 2150f) 209.1.dp.toPx() else size.height) {
                        this@drawWithContent.drawContent()
                    }
                },
            ) {
                Image(
                    painter = painterResource(R.drawable.img_wrapup_envelope),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopCenter)
                        .size(180.dp, 110.dp).graphicsLayer {
                            val fly = motion.smooth.transform(((motion.time - 1300f) / 850f).coerceIn(0f, 1f))
                            val insert = CubicBezierEasing(0.55f, 0.055f, 0.675f, 0.19f)
                                .transform(((motion.time - 2500f) / 550f).coerceIn(0f, 1f))
                            val bob = if (motion.time <
                                1300f
                            ) {
                                3.5f * sin(motion.time / 1260f * 2f * PI.toFloat())
                            } else {
                                0f
                            }
                            val arc = -34f * sin(PI.toFloat() * fly)
                            translationX = (3f * fly).dp.toPx()
                            translationY = (234f - 139f * fly + 135f * insert + bob + arc).dp.toPx()
                            rotationZ = -60f * fly
                            scaleX = 1f - 0.433f * fly
                            scaleY = scaleX
                        },
                )
            }
        }
        Text(
            text = "${year}년 타임캡슐이\n보관되었어요",
            style = HilingualTheme.typography.wrapUpDisplayKo28,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 421.dp)
                .graphicsLayer {
                    alpha = motion.message
                    translationY = (7f * (1f - motion.message)).dp.toPx()
                },
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val burst = ((motion.time - 4750f) / 1000f).coerceIn(0f, 1f)
            if (burst > 0f && burst < 1f) {
                val center = Offset(size.width / 2, 276.dp.toPx())
                val ring = ((motion.time - 4750f) / 600f).coerceIn(0f, 1f)
                drawCircle(
                    white,
                    radius = 62.dp.toPx() * motion.easeOut.transform(ring),
                    center = center,
                    alpha = 0.8f * (1f - ring),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                repeat(18) { index ->
                    val angle = index / 18f * 2f * PI.toFloat()
                    val distance = (80f + index % 4 * 12f).dp.toPx() * motion.easeOut.transform(burst)
                    val scale = if (burst <= 0.3f) 1f else (1f - burst) / 0.7f
                    val wobble = 1f + 0.3f * sin(motion.time / 314f * 2f * PI.toFloat() + index)
                    val radius = (2.5f + index % 3).dp.toPx() * scale * wobble
                    val point = center + Offset(cos(angle) * distance, sin(angle) * distance)
                    val path = Path().apply {
                        moveTo(point.x, point.y - radius)
                        lineTo(point.x + radius * 0.28f, point.y - radius * 0.28f)
                        lineTo(point.x + radius, point.y)
                        lineTo(point.x + radius * 0.28f, point.y + radius * 0.28f)
                        lineTo(point.x, point.y + radius)
                        lineTo(point.x - radius * 0.28f, point.y + radius * 0.28f)
                        lineTo(point.x - radius, point.y)
                        lineTo(point.x - radius * 0.28f, point.y - radius * 0.28f)
                        close()
                    }
                    drawPath(
                        path,
                        if (index % 2 ==
                            0
                        ) {
                            white
                        } else {
                            Color(0xFFFFD666)
                        },
                        alpha = if (burst < 0.5f) 1f else (1f - burst) * 2f,
                    )
                }
            }
        }
    }
}

@Composable
internal fun WrapUpSealedCapsuleScene(
    year: Int,
    modifier: Modifier = Modifier,
    messageAlpha: () -> Float = { 1f },
) {
    Box(modifier = modifier.clipToBounds()) {
        Image(
            painter = painterResource(R.drawable.img_wrapup_capsule_sealed_body),
            contentDescription = null,
            modifier = Modifier.align(
                Alignment.TopCenter,
            ).offset(x = 8.dp, y = 78.dp).wrapContentSize(Alignment.TopCenter, unbounded = true)
                .requiredSize(514.dp, 733.dp),
        )
        Icon(
            painter = painterResource(DesignR.drawable.img_logo_small_gray),
            contentDescription = null,
            tint = HilingualTheme.colors.white,
            modifier = Modifier.align(Alignment.TopCenter).offset(x = 8.dp, y = 114.dp).size(253.dp, 51.dp),
        )
        Text(
            text = "${year}년 타임캡슐이\n보관되었어요",
            style = HilingualTheme.typography.wrapUpDisplayKo28,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 421.dp).graphicsLayer { alpha = messageAlpha() },
        )
    }
}
