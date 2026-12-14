package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn50
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.component.WrapUpSingleLineText
import com.hilingual.presentation.wrapup.component.WrapUpWindow
import com.hilingual.presentation.wrapup.component.wrapUpSpeechBubble
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.rememberWrapUpOscillation
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe

@Composable
internal fun WrapUpCoverPage(modifier: Modifier = Modifier) {
    val subtitle = rememberWrapUpProgress(400, 3200, WrapUpEasings.EaseOut)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        WrapUpSingleLineText(
            text = "2026 HILINGUAL REPORT",
            style = HilingualTheme.typography.wrapUpLabel13,
            color = HilingualTheme.colors.wrapUpMist,
            modifier = Modifier.graphicsLayer {
                alpha = subtitle.value
                translationY = 10.dp.toPx() * (1f - subtitle.value)
            },
        )
        Column(modifier = Modifier.padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CoverWord("ENGLISH", 3400)
                CoverWord("DIARY", 3550)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CoverWord("WRAP", 3700)
                CoverWord("UP", 3850)
            }
        }
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 25.dp),
        ) {
            val houseHeight = 342.dp
            val hintHeight = 38.dp
            val hintToHouse = 18.dp
            val sceneScale = minOf(
                (maxWidth + 32.dp) / 360.dp,
                ((maxHeight - hintHeight - hintToHouse) / houseHeight).coerceAtLeast(0f),
            )
            WrapUpCoverScene(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                    .requiredSize(maxWidth + 32.dp, houseHeight * sceneScale),
                sceneScale = sceneScale,
            )
            WrapUpCoverHint(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .offset(x = (-2).dp)
                    .padding(bottom = houseHeight * sceneScale + hintToHouse),
            )
        }
    }
}

@Composable
private fun WrapUpCoverHint(modifier: Modifier = Modifier) {
    val bubble = rememberWrapUpProgress(500, 4400, LinearEasing)
    val bob = rememberWrapUpOscillation(800, 5000)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.graphicsLayer {
            alpha = wrapUpKeyframe(bubble.value, 0f to 0f, 0.6f to 1f, 1f to 1f, easing = { WrapUpEasings.EaseOut })
            scaleX = wrapUpKeyframe(
                bubble.value,
                0f to 0.3f,
                0.6f to 1.16f,
                1f to 1f,
                easing = { WrapUpEasings.EaseOut },
            )
            scaleY = scaleX
            translationY = wrapUpKeyframe(
                bubble.value,
                0f to 12f,
                0.6f to 0f,
                1f to 0f,
                easing = { WrapUpEasings.EaseOut },
            ).dp.toPx() - 5.dp.toPx() * bob.value
        }
            .wrapUpSpeechBubble(HilingualTheme.colors.white)
            .height(38.dp).padding(horizontal = 16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_wrapup_asterisk),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "창문을 열어보세요!",
            style = HilingualTheme.typography.wrapUpBody15,
            color = HilingualTheme.colors.wrapUpNightBase,
        )
    }
}

@Composable
internal fun WrapUpCoverScene(
    modifier: Modifier = Modifier,
    playIntro: Boolean = true,
    interactive: Boolean = true,
    mailboxGlow: () -> Float = { 0f },
    showMailbox: Boolean = true,
    introOffset: (() -> Float)? = null,
    sceneScale: Float? = null,
) {
    val world = rememberCoverIntroOffset(playIntro)
    val openedWindows = remember { mutableStateMapOf<Int, Boolean>() }
    BoxWithConstraints(
        modifier = modifier.graphicsLayer {
            translationY =
                (introOffset?.invoke() ?: world.value) * density
        },
    ) {
        val viewportScale = maxWidth.value / 360f
        val scale = sceneScale ?: viewportScale
        Image(
            painter = painterResource(R.drawable.img_wrapup_scenery),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomCenter).wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .requiredSize((499 * viewportScale).dp, (392 * viewportScale).dp),
        )
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).width((292 * scale).dp).height((342 * scale).dp)
                .drawBehind {
                    val glowCenter = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.55f)
                    val radius = (249f * scale).dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to Color(0xFFFFD666).copy(alpha = 0.26f),
                            0.72f to Color.Transparent,
                            center = glowCenter,
                            radius = radius,
                        ),
                        center = glowCenter,
                        radius = radius,
                    )
                },
        ) {
            Image(
                painter = painterResource(R.drawable.img_wrapup_house),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_house_star),
                contentDescription = null,
                modifier = Modifier.offset((133.47f * scale).dp, (33.11f * scale).dp)
                    .size((23.87f * scale).dp, (22.78f * scale).dp),
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_house_door),
                contentDescription = null,
                modifier = Modifier.offset((116.96f * scale).dp, (282.73f * scale).dp)
                    .size((57.28f * scale).dp, (58.87f * scale).dp).drawBehind {
                        val radius = (48f * scale).dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFFFD45E).copy(alpha = 0.5f), Color.Transparent),
                                center,
                                radius,
                            ),
                            center = center,
                            radius = radius,
                        )
                    },
            )
            val shutters = listOf(
                listOf(1f, 34.9f, 175.04f, 47.73f, 66.82f, -3f),
                listOf(2f, 197.61f, 175.81f, 49.32f, 68.41f, 5f),
                listOf(3f, 202.08f, 262.16f, 49.32f, 49.32f, 0f),
                listOf(4f, 110.03f, 167.14f, 66.82f, 79.55f, -2f),
                listOf(5f, 40.7f, 261.46f, 46.14f, 46.14f, 6f),
                listOf(6f, 104.2f, 93.67f, 82.73f, 49.32f, 2f),
            )
            val fronts = listOf(
                R.drawable.img_wrapup_shutter_1,
                R.drawable.img_wrapup_shutter_2,
                R.drawable.img_wrapup_shutter_3,
                R.drawable.img_wrapup_shutter_4,
                R.drawable.img_wrapup_shutter_5,
                R.drawable.img_wrapup_shutter_6_left,
            )
            val interiors = listOf(
                R.drawable.img_wrapup_window_card,
                R.drawable.img_wrapup_window_diary,
                R.drawable.img_wrapup_window_clock,
                R.drawable.img_wrapup_window_scroll,
                R.drawable.img_wrapup_window_letter,
                R.drawable.img_wrapup_window_characters,
            )
            shutters.forEachIndexed { index, spec ->
                val number = index + 1
                WrapUpWindow(
                    number = number,
                    interactive = interactive,
                    front = fronts[index],
                    inside = interiors[index],
                    isOpen = openedWindows[number] == true,
                    onClick = { openedWindows[number] = true },
                    onFinished = { openedWindows.remove(number) },
                    modifier = Modifier.offset((spec[1] * scale).dp, (spec[2] * scale).dp)
                        .size((spec[3] * scale).dp, (spec[4] * scale).dp)
                        .graphicsLayer { rotationZ = spec[5] },
                )
            }
            Image(
                painter = painterResource(R.drawable.img_wrapup_window_numbers),
                contentDescription = null,
                modifier = Modifier.offset((40.36f * scale).dp, (78.94f * scale).dp)
                    .size((206.584f * scale).dp, (200.474f * scale).dp),
            )
        }
        Image(
            painter = painterResource(R.drawable.img_wrapup_ground),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = (230 * viewportScale).dp)
                .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                .requiredSize(maxWidth, (251 * viewportScale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_tree_big),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomStart).offset(x = 3.dp).size((44 * scale).dp, (70 * scale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_snowman),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomStart).offset(x = (23 * scale).dp)
                .size((33 * scale).dp, (43 * scale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_tree_small),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-45 * scale).dp)
                .size((27 * scale).dp, (45 * scale).dp),
        )
        if (showMailbox) {
            Image(
                painter = painterResource(R.drawable.img_wrapup_mailbox),
                contentDescription = null,
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-8 * scale).dp)
                    .size((52 * scale).dp, (74 * scale).dp)
                    .drawBehind {
                        val glow = mailboxGlow()
                        if (glow > 0f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = 0.69f * glow), Color.Transparent),
                                    center,
                                    size.maxDimension * 0.8f,
                                ),
                                radius = size.maxDimension * 0.8f,
                            )
                        }
                    },
            )
        }
    }
}

@Composable
private fun CoverWord(text: String, delay: Int) {
    val progress = rememberWrapUpProgress(450, delay, LinearEasing)
    WrapUpSingleLineText(
        text = text,
        style = HilingualTheme.typography.wrapUpDisplayEn50,
        modifier = Modifier.graphicsLayer {
            alpha = wrapUpKeyframe(
                progress.value,
                0f to 0f,
                0.6f to 1f,
                1f to 1f,
                easing = { WrapUpEasings.EaseOut },
            )
            transformOrigin = TransformOrigin(0.5f, 1f)
            translationY = wrapUpKeyframe(
                progress.value,
                0f to 12f,
                0.6f to 0f,
                1f to 0f,
                easing = { WrapUpEasings.EaseOut },
            ).dp.toPx()
            val scale = wrapUpKeyframe(
                progress.value,
                0f to 0.3f,
                0.6f to 1.16f,
                1f to 1f,
                easing = { WrapUpEasings.EaseOut },
            )
            scaleX = scale
            scaleY = scale
        },
    )
}

@Composable
private fun rememberCoverIntroOffset(
    playIntro: Boolean,
): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
    val enabled = LocalWrapUpMotionEnabled.current
    val world = remember { Animatable(if (enabled && playIntro) 1200f else 0f) }
    LaunchedEffect(enabled, playIntro) {
        if (enabled && playIntro) {
            world.animateTo(
                0f,
                keyframes {
                    durationMillis = 3400
                    1200f at 0
                    1200f at 408 using CubicBezierEasing(0.55f, 0f, 0.25f, 1f)
                    -8f at 3060 using WrapUpEasings.EaseOut
                    0f at 3400
                },
            )
        } else {
            world.snapTo(0f)
        }
    }
    return world
}

@Composable
internal fun WrapUpCoverBackdrop(modifier: Modifier = Modifier) {
    val world = rememberCoverIntroOffset(playIntro = true)
    val moonlight = Color(0xFFFFF3C4)
    Box(
        modifier = modifier.drawBehind {
            val top = (world.value - 1200f) * density
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black,
                    420f / 1980f to Color(0xFF01020A),
                    820f / 1980f to Color(0xFF03061A),
                    1200f / 1980f to Color(0xFF060A26),
                    1465.2f / 1980f to Color(0xFF0B1340),
                    1761.6f / 1980f to Color(0xFF14217A),
                    1f to Color(0xFF1C2F92),
                    startY = top,
                    endY = top + 1980.dp.toPx(),
                ),
            )
        },
    ) {
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).padding(bottom = 86.dp)) {
            Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationY = (world.value - 1200f) * density }) {
                Canvas(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 30.dp, y = 60.dp).size(180.dp),
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to moonlight.copy(alpha = 0.16f),
                            0.65f to Color.Transparent,
                            center = center,
                            radius = size.minDimension / 2f,
                        ),
                    )
                }
                Image(
                    painter = painterResource(R.drawable.ic_wrapup_moon),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-46).dp, y = 120.dp).size(44.dp),
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpCoverPreview() = WrapUpPagePreview(WrapUpPage.COVER)
