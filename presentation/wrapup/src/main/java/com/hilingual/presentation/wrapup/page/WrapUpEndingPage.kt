package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpDisplayKo28
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.rememberWrapUpOscillation
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe

@Composable
internal fun WrapUpEndingPage(year: Int, nickname: String, hasDiary: Boolean, modifier: Modifier = Modifier) {
    val fly = rememberWrapUpProgress(1800, 3600, LinearEasing)
    val copy = rememberWrapUpProgress(500, 5100, WrapUpEasings.EaseOut)
    val float = rememberWrapUpOscillation(2100)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(196.dp, 126.dp).graphicsLayer {
                    val easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)
                    val movement = easing.transform(fly.value)
                    alpha = wrapUpKeyframe(fly.value, 0f to 0f, 0.2f to 1f, 1f to 1f, easing = { easing })
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    translationX = (-250f * (1f - movement) + 6f * float.value) * density
                    translationY = (380f * (1f - movement) - 12f * float.value) * density
                    rotationZ = -14f * (1f - movement) - 3f + 5f * float.value
                },
            ) {
                Image(
                    painter = painterResource(R.drawable.img_wrapup_pencil_trail),
                    contentDescription = null,
                    modifier = Modifier.offset(x = (-106).dp, y = (-106).dp)
                        .wrapContentSize(Alignment.TopStart, unbounded = true)
                        .requiredSize(120.dp, 340.dp),
                )
                Image(
                    painter = painterResource(R.drawable.img_wrapup_linggu_penpen),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
        Text(
            text = if (hasDiary) "See You in ${year + 1}" else "아직 ${nickname}의\n이야기가 비어있어요!",
            style = if (hasDiary) {
                HilingualTheme.typography.wrapUpDisplayEn40
            } else {
                HilingualTheme.typography.wrapUpDisplayKo28
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp).graphicsLayer {
                alpha = copy.value
                translationY =
                    10.dp.toPx() * (1f - copy.value)
            },
        )
        Text(
            text = if (hasDiary) {
                "연말결산은 어떠셨나요?\n더 나은 하이링구얼을 위해 의견을 들려주세요"
            } else {
                "첫 일기를 쓰면 내년 결산에\n${nickname}님의 기록이 담겨요!"
            },
            style = HilingualTheme.typography.wrapUpBody15,
            color = HilingualTheme.colors.wrapUpMist,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp).graphicsLayer {
                alpha = copy.value
                translationY =
                    10.dp.toPx() * (1f - copy.value)
            },
        )
    }
}

@Preview(name = "ENDING", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpEndingPreview() = WrapUpPagePreview(WrapUpPage.ENDING)

@Preview(name = "EmptyEnding", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpEmptyEndingPreview() = WrapUpPagePreview(WrapUpPage.ENDING, WrapUpUiModel.FakeEmpty)
