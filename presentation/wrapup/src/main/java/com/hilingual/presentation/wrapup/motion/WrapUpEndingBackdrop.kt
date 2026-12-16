package com.hilingual.presentation.wrapup.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.page.WrapUpCoverFooterHeight
import com.hilingual.presentation.wrapup.page.WrapUpCoverScene
import com.hilingual.presentation.wrapup.page.WrapUpMailboxEndPadding
import com.hilingual.presentation.wrapup.page.WrapUpMailboxHeight
import com.hilingual.presentation.wrapup.page.WrapUpMailboxWidth
import com.hilingual.presentation.wrapup.page.WrapUpSealedCapsuleArtworkOffsetX
import com.hilingual.presentation.wrapup.page.WrapUpSealedCapsuleArtworkOffsetY
import com.hilingual.presentation.wrapup.page.WrapUpSealedCapsuleArtworkWidth
import com.hilingual.presentation.wrapup.page.WrapUpSealedCapsuleScene
import com.hilingual.presentation.wrapup.page.wrapUpCoverInsets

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
            val sceneryExit get() = CubicBezierEasing(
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
    val showScenery by remember { derivedStateOf { motion.time < 5000f } }
    val coverInsets = wrapUpCoverInsets()
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    Box(modifier = modifier.clipToBounds()) {
        if (showScenery) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 1f - motion.sceneryExit }
                    .windowInsetsPadding(coverInsets)
                    .graphicsLayer {
                        val zoom = motion.scale / 0.09887f
                        val viewportScale = size.width / 360.dp.toPx()
                        val fromEnd = (WrapUpMailboxEndPadding + WrapUpMailboxWidth / 2).toPx() * viewportScale
                        val fromBottom =
                            WrapUpCoverFooterHeight.toPx() + (WrapUpMailboxHeight / 2).toPx() * viewportScale
                        transformOrigin = TransformOrigin(
                            pivotFractionX = if (isLtr) 1f - fromEnd / size.width else fromEnd / size.width,
                            pivotFractionY = 1f - fromBottom / size.height,
                        )
                        scaleX = zoom
                        scaleY = zoom
                    }
                    .padding(bottom = WrapUpCoverFooterHeight),
            ) {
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
        }
        if (showCapsule) {
            Box(
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = motion.navy }
                    .background(HilingualTheme.colors.wrapUpNightBase),
            )
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    alpha = 1f - ((motion.time - 2400f) / 10f).coerceIn(0f, 1f)
                }.windowInsetsPadding(coverInsets),
            ) {
                val viewportScale = maxWidth / 360.dp
                val mailboxWidth = WrapUpMailboxWidth * viewportScale
                val mailboxHeight = WrapUpMailboxHeight * viewportScale
                val endPadding = WrapUpMailboxEndPadding * viewportScale
                val targetLeft = if (isLtr) maxWidth - endPadding - mailboxWidth else endPadding
                val targetTop = maxHeight - WrapUpCoverFooterHeight - mailboxHeight
                val artworkOffsetX =
                    if (isLtr) WrapUpSealedCapsuleArtworkOffsetX else -WrapUpSealedCapsuleArtworkOffsetX
                val sourceLeft = (maxWidth - WrapUpSealedCapsuleArtworkWidth) / 2 + artworkOffsetX
                val sourceTop = 84.dp + WrapUpSealedCapsuleArtworkOffsetY
                val finalScale = mailboxWidth / WrapUpSealedCapsuleArtworkWidth
                WrapUpSealedCapsuleScene(
                    year = year,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        val progress = motion.cameraFraction
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = 1f + (finalScale - 1f) * progress
                        scaleY = scaleX
                        translationX = (targetLeft - sourceLeft * finalScale).toPx() * progress
                        translationY = (targetTop - sourceTop * finalScale).toPx() * progress
                    }.padding(top = 84.dp),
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
