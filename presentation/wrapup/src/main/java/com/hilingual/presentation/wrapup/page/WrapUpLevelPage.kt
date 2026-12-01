package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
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
import com.hilingual.presentation.wrapup.model.WrapUpLevel
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe

@Composable
internal fun WrapUpLevelPage(data: WrapUpUiModel, modifier: Modifier = Modifier) {
    val colors = HilingualTheme.colors
    val imageProgress = rememberWrapUpProgress(1900, 100, LinearEasing)
    val reveal = rememberWrapUpProgress(650, 1100)
    val title = rememberWrapUpProgress(500, 1750)
    val subtitle = rememberWrapUpProgress(400, 1950)
    val description = rememberWrapUpProgress(400, 2300)
    val tag = rememberWrapUpProgress(350, 2450)
    val brush = if (data.level ==
        WrapUpLevel.BUILT_DIFFERENT
    ) {
        colors.wrapUpCardGradient
    } else {
        SolidColor(colors.hilingualBlue)
    }
    val cardModifier = modifier.widthIn(max = 420.dp).clip(RoundedCornerShape(16.dp))
    Column(
        modifier = cardModifier.drawBehind {
            val radius = 640.dp.toPx() * reveal.value
            val path = Path().apply {
                addOval(Rect(center = Offset(size.width / 2, size.height * 0.55f), radius = radius))
            }
            clipPath(path) { drawRect(brush = brush) }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "You are...",
                style = HilingualTheme.typography.wrapUpLabel13,
                modifier = Modifier.graphicsLayer { alpha = title.value },
            )
            Text(
                text = data.level.title,
                style = HilingualTheme.typography.wrapUpDisplayEn40,
                modifier = Modifier.padding(top = 8.dp).graphicsLayer {
                    alpha = title.value
                    scaleX = 0.6f + title.value * 0.4f
                    scaleY = scaleX
                },
            )
            Text(
                text = data.level.subtitle,
                style = HilingualTheme.typography.wrapUpBody15,
                modifier = Modifier.padding(top = 12.dp).graphicsLayer { alpha = subtitle.value },
            )
            val image = when (data.level) {
                WrapUpLevel.FRESH_START, WrapUpLevel.JUST_VIBING -> R.drawable.img_wrapup_card_1
                WrapUpLevel.ON_A_ROLL -> R.drawable.img_wrapup_card_2
                WrapUpLevel.LOCKED_IN -> R.drawable.img_wrapup_card_3
                WrapUpLevel.BUILT_DIFFERENT -> R.drawable.img_wrapup_card_4
            }
            Image(
                painter = painterResource(image),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().weight(1f).graphicsLayer {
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
                    )
                    scaleX = scale
                    scaleY = scale
                    rotationZ =
                        wrapUpKeyframe(value, 0f to 0f, 0.35f to 0f, 0.44f to -4f, 0.52f to 4f, 0.6f to 0f, 1f to 0f)
                    translationY = -6.dp.toPx() * (1f - ((value - 0.6f) / 0.26f).coerceIn(0f, 1f))
                },
            )
            Canvas(
                modifier = Modifier.fillMaxWidth().height(1.dp).graphicsLayer {
                    alpha = description.value
                    scaleX =
                        description.value
                },
            ) {
                drawLine(
                    color = colors.white.copy(alpha = 0.4f),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
                )
            }
            Text(
                text = data.level.description.replace("%s", data.nickname),
                style = HilingualTheme.typography.wrapUpBody15,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp).graphicsLayer { alpha = description.value },
            )
        }
        Text(
            text = "#Hilingual",
            color = colors.wrapUpMist,
            style = HilingualTheme.typography.wrapUpCaption12,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().background(colors.wrapUpTagCard).padding(vertical = 12.dp)
                .graphicsLayer { alpha = tag.value },
        )
    }
}
