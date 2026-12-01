package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.component.WrapUpDiaryCard
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import com.hilingual.presentation.wrapup.model.WrapUpUiModel

@Composable
internal fun WrapUpDiaryPage(
    data: WrapUpUiModel,
    onDiaryClick: (WrapUpDiaryUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = "카드를 클릭하면 그날의 일기를 읽을 수 있어요!",
            style = HilingualTheme.typography.wrapUpCaption12,
            color = HilingualTheme.colors.wrapUpNightBase,
            modifier = Modifier.background(HilingualTheme.colors.white, RoundedCornerShape(20.dp)).padding(12.dp),
        )
        data.firstDiary?.let { diary ->
            WrapUpDiaryCard(
                diary = diary,
                title = "Your First Diary was...",
                onClick = { onDiaryClick(diary) },
                modifier = Modifier.fillMaxWidth().graphicsLayer { rotationZ = -2f },
            )
        }
        data.longestDiary?.let { diary ->
            WrapUpDiaryCard(
                diary = diary,
                title = if (diary.id ==
                    data.firstDiary?.id
                ) {
                    "Your First & Longest Diary was..."
                } else {
                    "Your Longest Diary was..."
                },
                titleColor = HilingualTheme.colors.hilingualOrange,
                onClick = { onDiaryClick(diary) },
                modifier = Modifier.fillMaxWidth().graphicsLayer { rotationZ = 2f },
            )
        }
    }
}
