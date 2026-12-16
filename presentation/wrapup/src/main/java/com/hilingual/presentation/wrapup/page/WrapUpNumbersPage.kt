package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpDusk
import com.hilingual.core.designsystem.theme.wrapUpLamp
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.core.designsystem.theme.wrapUpNightCard
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.component.WrapUpPageTitle
import com.hilingual.presentation.wrapup.component.WrapUpRollingNumber
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe
import java.util.Locale

@Composable
internal fun WrapUpNumbersPage(data: WrapUpUiModel, modifier: Modifier = Modifier) {
    val colors = HilingualTheme.colors
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        WrapUpPageTitle(
            label = "Your",
            numbersMotion = true,
            title = if (data.numbers.entries < 10) "Small Steps Count" else "${data.year} in Numbers",
            subtitle = if (data.numbers.entries < 10) {
                "${data.nickname}의 시작을 축하합니다!"
            } else {
                "한 해 동안 하이링구얼에 이만큼 쌓았어요!"
            },
        )
        Spacer(Modifier.height(40.dp))
        Column(
            modifier = Modifier.weight(1f, fill = false).heightIn(max = 344.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberCard(
                    "You wrote",
                    data.numbers.entries.toString(),
                    "Entries",
                    colors.wrapUpLamp,
                    Modifier.weight(1f),
                )
                NumberCard(
                    "You wrote",
                    formatThousands(data.numbers.letters),
                    "Letters",
                    colors.wrapUpMist,
                    Modifier.weight(1f),
                )
            }
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberCard(
                    "Your longest streaks",
                    data.numbers.longestStreak.toString(),
                    "Days",
                    colors.hilingualOrange,
                    Modifier.weight(1f),
                )
                NumberCard(
                    "You've learned",
                    formatThousands(data.numbers.vocab),
                    "Vocab",
                    colors.white,
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NumberCard(label: String, value: String, unit: String, color: Color, modifier: Modifier = Modifier) {
    val delay = when (unit) {
        "Entries" -> 1150
        "Letters" -> 1270
        "Days" -> 1390
        else -> 1510
    }
    val progress = rememberWrapUpProgress(550, delay)
    val lastDigitIndex = (value.count { it.isDigit() } - 1).coerceAtLeast(0)
    val bump = rememberWrapUpProgress(350, delay + 200 + 950 + lastDigitIndex * 170 - 50, LinearEasing)
    Column(
        modifier = modifier.graphicsLayer {
            alpha = progress.value
            translationY = 26.dp.toPx() * (1f - progress.value)
            scaleX = 0.96f + progress.value * 0.04f
            scaleY = scaleX
        }.background(HilingualTheme.colors.wrapUpNightCard, RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Text(text = label, color = HilingualTheme.colors.wrapUpDusk, style = HilingualTheme.typography.wrapUpCaption12)
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 4.dp),
            contentAlignment = Alignment.BottomEnd,
        ) {
            WrapUpRollingNumber(
                value = value,
                color = color,
                delayMillis = delay + 200,
                modifier = Modifier.graphicsLayer {
                    transformOrigin = TransformOrigin(1f, 0.6f)
                    scaleX = wrapUpKeyframe(
                        bump.value,
                        0f to 1f,
                        0.4f to 1.12f,
                        1f to 1f,
                        easing = { WrapUpEasings.EaseOut },
                    )
                    scaleY = scaleX
                },
            )
        }
        Text(
            text = unit,
            color = HilingualTheme.colors.white,
            style = HilingualTheme.typography.wrapUpCaption12,
            modifier = Modifier.align(Alignment.End).padding(top = 4.dp),
        )
    }
}

private fun formatThousands(value: Long): String {
    if (value < 1_000) return value.toString()
    val thousands = String.format(Locale.US, "%.1f", value / 1_000.0).removeSuffix(".0")
    return "${thousands}K"
}

@Preview(name = "P3 Numbers", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpNumbersPreview() = WrapUpPagePreview(WrapUpPage.NUMBERS)
