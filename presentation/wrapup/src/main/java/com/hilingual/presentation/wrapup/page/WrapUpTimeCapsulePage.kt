package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpDisplayKo28
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.core.designsystem.theme.wrapUpNightCard
import com.hilingual.presentation.wrapup.R

@Composable
internal fun WrapUpTimeCapsulePage(year: Int, isSealed: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (isSealed) {
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(R.drawable.img_wrapup_mailbox),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().weight(3f),
            )
            Text(
                text = "${year}년 타임캡슐이\n보관되었어요",
                style = HilingualTheme.typography.wrapUpDisplayKo28,
                textAlign = TextAlign.Center,
            )
            Text(text = "${year + 1}년 연말결산에서 만나요!", style = HilingualTheme.typography.wrapUpBody15)
            Spacer(Modifier.weight(1f))
        } else {
            Text(text = "TIME CAPSULE", style = HilingualTheme.typography.wrapUpDisplayEn40)
            Image(
                painter = painterResource(R.drawable.img_wrapup_timecapsule),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
            Text(
                text = "${year}년의 나를\n기록해 주세요",
                style = HilingualTheme.typography.wrapUpDisplayKo28,
                textAlign = TextAlign.Center,
            )
            Text(text = "${year + 1}년 연말결산 때 보내드릴게요!", style = HilingualTheme.typography.wrapUpBody15)
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    .background(HilingualTheme.colors.wrapUpNightCard, RoundedCornerShape(8.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "ⓘ 타임캡슐 유의사항", style = HilingualTheme.typography.bodySB14)
                Text(
                    text = "· 최대 300자까지 작성 가능해요\n· 한 번만 작성 가능해요\n· 저장 후에는 수정하거나 삭제할 수 없어요",
                    style = HilingualTheme.typography.wrapUpCaption12,
                    color = HilingualTheme.colors.wrapUpMist,
                )
            }
        }
    }
}
