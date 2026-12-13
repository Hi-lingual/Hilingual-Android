package com.hilingual.presentation.wrapup.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.page.WrapUpCoverScene
import com.hilingual.presentation.wrapup.page.WrapUpSealedCapsuleScene

@Composable
internal fun WrapUpEndingBackdrop(year: Int, isSealed: Boolean, modifier: Modifier = Modifier) {
    val progress = rememberWrapUpProgress(6000, easing = LinearEasing)
    // Read frame state inside layer/draw callbacks so the scene is not recomposed every frame.
    val motion = remember(progress) {
        object {
            val time get() = progress.value * 6000f
            val camera get() = ((time - 600f) / 1800f).coerceIn(0f, 1f)
            val scale get() = wrapUpKeyframe(
                camera,
                0f to 1f, 0.0625f to 0.99774f, 0.125f to 0.98208f, 0.1875f to 0.94081f,
                0.25f to 0.86535f, 0.3125f to 0.75393f, 0.375f to 0.61380f, 0.4375f to 0.46067f,
                0.5f to 0.31444f, 0.5625f to 0.21463f, 0.625f to 0.16108f, 0.6875f to 0.13114f,
                0.75f to 0.11426f, 0.8125f to 0.10509f, 0.875f to 0.10068f, 0.9375f to 0.09910f,
                1f to 0.09887f,
            )
            val cameraFraction get() = (1f - scale) / (1f - 0.09887f)
            val world get() = CubicBezierEasing(
                0.45f,
                0f,
                0.2f,
                1f,
            ).transform(((time - 2600f) / 2400f).coerceIn(0f, 1f))
            val mailboxGlow get() = WrapUpEasings.EaseOut.transform(((time - 2400f) / 700f).coerceIn(0f, 1f))
            val navy get() = 1f - WrapUpEasings.EaseInOut.transform(((time - 700f) / 600f).coerceIn(0f, 1f))
        }
    }
    val showCapsule by remember { derivedStateOf { motion.time < 2410f } }
    val showMailbox by remember { derivedStateOf { motion.time >= 2400f } }
    val breathe = rememberWrapUpOscillation(2000)
    val bottomInset = with(LocalDensity.current) { WindowInsets.systemBars.getBottom(this).toFloat() }
    val topInset = with(LocalDensity.current) { WindowInsets.systemBars.getTop(this).toFloat() }
    Box(modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val zoom = motion.scale / 0.09887f
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = zoom
                scaleY = zoom
                translationX = -(zoom - 1f) * (size.width - 26.dp.toPx())
                translationY = -(zoom - 1f) * (size.height - bottomInset - 123.dp.toPx()) + 788.dp.toPx() * motion.world
            }.windowInsetsPadding(WindowInsets.systemBars).padding(bottom = 86.dp),
        ) {
            Canvas(
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 35.dp, y = (-769).dp).size(200.dp),
            ) {
                val radius = size.minDimension / 2f * (1f + 0.08f * breathe.value)
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color(0xFFFFF2C4).copy(alpha = 0.18f * (1f - 0.2f * breathe.value)),
                        0.65f to Color.Transparent,
                        center = center,
                        radius = radius,
                    ),
                    center = center,
                    radius = radius,
                )
            }
            Image(
                painter = painterResource(R.drawable.ic_wrapup_moon),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-41).dp, y = (-693).dp).size(48.dp),
            )
            CompositionLocalProvider(LocalWrapUpMotionEnabled provides false) {
                WrapUpCoverScene(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(380.dp),
                    playIntro = false,
                    interactive = false,
                    mailboxGlow = { motion.mailboxGlow },
                    showMailbox = showMailbox,
                )
            }
        }
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                alpha = motion.navy
            }.background(HilingualTheme.colors.wrapUpNightBase),
        )
        if (showCapsule) {
            Box(
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    alpha = 1f - ((motion.time - 2400f) / 10f).coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = motion.scale
                    scaleY = motion.scale
                    val finalScale = 0.09887f
                    val sourceLeft = size.width / 2 - 249.dp.toPx()
                    val sourceTop = topInset + 162.dp.toPx()
                    translationX = (size.width - 52.dp.toPx() - sourceLeft * finalScale) * motion.cameraFraction
                    translationY =
                        (size.height - bottomInset - 160.dp.toPx() - sourceTop * finalScale) * motion.cameraFraction
                }.windowInsetsPadding(WindowInsets.systemBars).padding(top = 84.dp),
            ) {
                WrapUpSealedCapsuleScene(
                    year = year,
                    modifier = Modifier.fillMaxSize(),
                    messageAlpha = {
                        if (isSealed) {
                            1f -
                                WrapUpEasings.EaseOut.transform(((motion.time - 200f) / 400f).coerceIn(0f, 1f))
                        } else {
                            0f
                        }
                    },
                )
            }
        }
    }
}
