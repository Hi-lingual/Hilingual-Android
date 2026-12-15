package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpCardGradient
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.core.designsystem.theme.wrapUpTagCard
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.component.WrapUpSingleLineText
import com.hilingual.presentation.wrapup.model.WrapUpDiaryType
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.rememberWrapUpOscillation
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
internal fun WrapUpLevelPage(data: WrapUpUiModel, modifier: Modifier = Modifier) {
    val colors = HilingualTheme.colors
    val imageProgress = rememberWrapUpProgress(1900, 100, LinearEasing)
    val reveal = rememberWrapUpProgress(650, 1100, CubicBezierEasing(0.6f, 0f, 0.2f, 1f))
    val you = rememberWrapUpProgress(400, 1600, WrapUpEasings.Ease)
    val title = rememberWrapUpProgress(500, 1750, LinearEasing)
    val line = rememberWrapUpProgress(500, 2150, CubicBezierEasing(0.4f, 0f, 0.2f, 1f))
    val floating = rememberWrapUpOscillation(1200, 2200)
    val question = rememberWrapUpProgress(600, 2200, LinearEasing)
    val glow = rememberWrapUpProgress(1100, 150, LinearEasing)
    val rays = rememberWrapUpProgress(640, 300, LinearEasing)
    val subtitle = rememberWrapUpProgress(400, 1950, WrapUpEasings.Ease)
    val description = rememberWrapUpProgress(400, 2300, WrapUpEasings.Ease)
    val tag = rememberWrapUpProgress(350, 2450, WrapUpEasings.Ease)
    val brush = if (data.diaryType ==
        WrapUpDiaryType.BUILT_DIFFERENT
    ) {
        colors.wrapUpCardGradient
    } else {
        SolidColor(colors.hilingualBlue)
    }
    val cardModifier = modifier.widthIn(max = 420.dp)
    Column(
        modifier = cardModifier.drawBehind {
            val radius = 640.dp.toPx() * reveal.value
            val path = Path().apply {
                addOval(Rect(center = Offset(size.width / 2, size.height * (273f / 526f)), radius = radius))
            }
            val corners = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        Rect(Offset.Zero, size),
                        androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
                    ),
                )
            }
            clipPath(corners) { clipPath(path) { drawRect(brush = brush) } }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WrapUpSingleLineText(
                text = "You are...",
                style = HilingualTheme.typography.wrapUpLabel13,
                modifier = Modifier.graphicsLayer {
                    alpha = you.value
                    translationY = 12.dp.toPx() * (1f - you.value)
                },
            )
            WrapUpSingleLineText(
                text = data.diaryType.title,
                style = HilingualTheme.typography.wrapUpDisplayEn40,
                modifier = Modifier.padding(top = 8.dp).graphicsLayer {
                    alpha = wrapUpKeyframe(
                        title.value,
                        0f to 0f,
                        0.6f to 1f,
                        1f to 1f,
                        easing = { CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f) },
                    )
                    scaleX = wrapUpKeyframe(
                        title.value,
                        0f to 0.6f,
                        0.6f to 1.07f,
                        1f to 1f,
                        easing = { CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f) },
                    )
                    scaleY = scaleX
                },
            )
            Text(
                text = data.diaryType.subtitle,
                style = HilingualTheme.typography.wrapUpBody15,
                modifier = Modifier.padding(top = 12.dp).graphicsLayer {
                    alpha = subtitle.value
                    translationY = 12.dp.toPx() * (1f - subtitle.value)
                },
            )
            val image = when (data.diaryType) {
                WrapUpDiaryType.UNKNOWN,
                WrapUpDiaryType.FRESH_START,
                WrapUpDiaryType.JUST_VIBING,
                -> R.drawable.img_wrapup_card_1

                WrapUpDiaryType.ON_A_ROLL -> R.drawable.img_wrapup_card_2

                WrapUpDiaryType.LOCKED_IN -> R.drawable.img_wrapup_card_3

                WrapUpDiaryType.BUILT_DIFFERENT -> R.drawable.img_wrapup_card_4
            }
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val g = glow.value
                    val glowAlpha =
                        wrapUpKeyframe(g, 0f to 0f, 0.4f to 0.55f, 1f to 0f, easing = { WrapUpEasings.EaseOut })
                    val glowScale =
                        wrapUpKeyframe(g, 0f to 0.3f, 0.4f to 1f, 1f to 1.25f, easing = { WrapUpEasings.EaseOut })
                    val radius = 130.dp.toPx() * glowScale
                    if (glowAlpha > 0f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                0f to Color.White.copy(alpha = 0.9f),
                                0.45f to colors.wrapUpMist.copy(alpha = 0.35f),
                                0.7f to Color.Transparent,
                                center = center,
                                radius = radius,
                            ),
                            radius = radius,
                            alpha = glowAlpha,
                        )
                    }
                    repeat(8) { index ->
                        val t = ((rays.value * 640f - if (index % 2 == 0) 0f else 40f) / 600f).coerceIn(0f, 1f)
                        val eased = CubicBezierEasing(0f, 0f, 0.58f, 1f).transform(t)
                        val alpha =
                            wrapUpKeyframe(t, 0f to 0f, 0.3f to 1f, 1f to 0f, easing = { WrapUpEasings.EaseOut })
                        val angle = index * PI.toFloat() / 4f - PI.toFloat() / 2
                        val direction = Offset(cos(angle), sin(angle))
                        val distance = (110f + 95f * eased).dp.toPx()
                        val length = (8.8f + 13.2f * eased).dp.toPx()
                        drawLine(
                            color = when (index % 3) {
                                0 -> colors.white
                                1 -> colors.hilingualOrange
                                else -> colors.wrapUpMist
                            },
                            start = center + direction * (distance - length / 2),
                            end = center + direction * (distance + length / 2),
                            strokeWidth = 6.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            alpha = alpha,
                        )
                    }
                }
                Image(
                    painter = painterResource(image),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        val value = imageProgress.value
                        val scale = wrapUpKeyframe(
                            value,
                            0f to 0f,
                            0.2f to 1.5f,
                            0.28f to 1.36f,
                            0.35f to 1.42f,
                            0.6f to 1.42f,
                            0.86f to 0.94f,
                            1f to 1f,
                            easing = { start ->
                                when (start) {
                                    0f -> CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
                                    0.2f, 0.28f -> WrapUpEasings.EaseInOut
                                    0.6f -> CubicBezierEasing(0.5f, 0f, 0.2f, 1f)
                                    0.86f -> WrapUpEasings.EaseOut
                                    else -> LinearEasing
                                }
                            },
                        )
                        scaleX = scale
                        scaleY = scale
                        rotationZ =
                            wrapUpKeyframe(
                                value,
                                0f to 0f,
                                0.35f to 0f,
                                0.44f to -4f,
                                0.52f to 4f,
                                0.6f to 0f,
                                1f to 0f,
                            )
                        translationY = wrapUpKeyframe(
                            value,
                            0f to -6f,
                            0.6f to -6f,
                            0.86f to 0f,
                            1f to 0f,
                            easing = { CubicBezierEasing(0.5f, 0f, 0.2f, 1f) },
                        ).dp.toPx() - 4.dp.toPx() * floating.value
                    }.drawWithContent {
                        if (image != R.drawable.img_wrapup_card_1) {
                            drawContent()
                        } else {
                            val fit = min(size.width / 303f, size.height / 264f)
                            val left = (size.width - 303f * fit) / 2 + 215f * fit
                            val top = (size.height - 264f * fit) / 2 + 27f * fit
                            val right = left + 16f * fit
                            val bottom = top + 28f * fit
                            clipRect(left, top, right, bottom, ClipOp.Difference) { this@drawWithContent.drawContent() }
                            val q = question.value
                            val dy = wrapUpKeyframe(
                                q,
                                0f to 0f,
                                0.3f to -6f,
                                0.6f to 0f,
                                0.8f to -2f,
                                1f to 0f,
                                easing = { WrapUpEasings.EaseOut },
                            )
                            val angle = wrapUpKeyframe(
                                q,
                                0f to 0f,
                                0.3f to -10f,
                                0.6f to 6f,
                                0.8f to 0f,
                                1f to 0f,
                                easing = { WrapUpEasings.EaseOut },
                            )
                            withTransform({
                                translate(top = dy * fit)
                                rotate(angle, Offset((left + right) / 2, bottom))
                            }) {
                                clipRect(left, top, right, bottom) { this@drawWithContent.drawContent() }
                            }
                        }
                    },
                )
            }
            Canvas(
                modifier = Modifier.fillMaxWidth().height(1.dp).graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    scaleX = line.value
                },
            ) {
                val centerY = size.height / 2f
                drawLine(
                    color = colors.white.copy(alpha = 0.4f),
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
                )
            }
            Text(
                text = data.diaryType.description.replace("%s", data.nickname),
                style = HilingualTheme.typography.wrapUpBody15,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp).graphicsLayer {
                    alpha = description.value
                    translationY = 12.dp.toPx() * (1f - description.value)
                },
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().drawWithContent {
                val unit = size.width / 328f
                val circle = Path().apply {
                    addOval(Rect(Offset(size.width / 2, -211f * unit), 640f * unit * reveal.value))
                }
                clipPath(circle) { this@drawWithContent.drawContent() }
            }.clip(
                RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            ).background(colors.wrapUpTagCard).padding(vertical = 12.dp),
        ) {
            Text(
                text = "#Hilingual",
                color = colors.wrapUpMist,
                style = HilingualTheme.typography.wrapUpCaption12,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = tag.value
                    translationY = 12.dp.toPx() * (1f - tag.value)
                },
            )
        }
    }
}

@Preview(name = "LEVEL", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpLevelPreview() = WrapUpPagePreview(WrapUpPage.LEVEL)

@Preview(name = "EmptyLevel", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpEmptyLevelPreview() = WrapUpPagePreview(WrapUpPage.LEVEL, WrapUpUiModel.FakeEmpty)
