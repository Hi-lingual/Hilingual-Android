package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Bullet
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hilingual.core.designsystem.R
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpDisplayKo28
import com.hilingual.core.designsystem.theme.wrapUpNightCard
import com.hilingual.presentation.wrapup.TIME_CAPSULE_MAX_LENGTH
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.component.WrapUpSingleLineText
import com.hilingual.presentation.wrapup.component.WrapUpTimeCapsuleArtwork
import com.hilingual.presentation.wrapup.model.WrapUpUiModel

@Composable
internal fun WrapUpTimeCapsulePage(year: Int, isSealed: Boolean, modifier: Modifier = Modifier) {
    if (isSealed) {
        WrapUpSealedCapsuleScene(year = year, modifier = modifier.clipToBounds())
        return
    }
    BoxWithConstraints(modifier = modifier) {
        val spacing = ((maxHeight - 450.dp) / 3).coerceIn(12.dp, 28.dp)
        val noticeWidth = (maxWidth + 15.dp).coerceAtMost(343.dp)
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            WrapUpSingleLineText(text = "TIME CAPSULE", style = HilingualTheme.typography.wrapUpDisplayEn40)
            WrapUpTimeCapsuleArtwork(modifier = Modifier.fillMaxWidth().height(180.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "${year}년의 나를\n기록해 주세요",
                    style = HilingualTheme.typography.wrapUpDisplayKo28,
                    textAlign = TextAlign.Center,
                )
                Text(text = "${year + 1}년 연말결산 때 보내드릴게요!", style = HilingualTheme.typography.wrapUpBody15)
            }
            WrapUpCapsuleNotice(
                modifier = Modifier.wrapContentWidth(align = Alignment.CenterHorizontally, unbounded = true)
                    .width(noticeWidth),
            )
        }
    }
}

@Composable
private fun WrapUpCapsuleNotice(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(HilingualTheme.colors.wrapUpNightCard, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_info_24),
                contentDescription = null,
                tint = HilingualTheme.colors.white,
                modifier = Modifier.size(24.dp),
            )
            Text(text = "타임캡슐 유의사항", style = HilingualTheme.typography.bodySB14)
        }
        Text(
            text = buildAnnotatedString {
                val bullet = Bullet.Default.copy(width = 2.sp, height = 2.sp, padding = 8.sp)
                listOf(
                    "최대 ${TIME_CAPSULE_MAX_LENGTH}자까지 작성 가능해요",
                    "한 번만 작성 가능해요",
                    "저장 후에는 수정하거나 삭제할 수 없어요",
                ).forEach { text ->
                    if (length > 0) append('\n')
                    val start = length
                    append(text)
                    addBullet(bullet, start, length)
                }
            },
            style = HilingualTheme.typography.wrapUpCaption12.copy(textIndent = TextIndent(18.sp, 18.sp)),
            color = HilingualTheme.colors.gray200,
        )
    }
}

@Preview(name = "TIME_CAPSULE", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpTimeCapsulePreview() = WrapUpPagePreview(WrapUpPage.TIME_CAPSULE)

@Preview(name = "SealedCapsule", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpSealedCapsulePreview() = WrapUpPagePreview(WrapUpPage.TIME_CAPSULE, WrapUpUiModel.FakeSealed)
