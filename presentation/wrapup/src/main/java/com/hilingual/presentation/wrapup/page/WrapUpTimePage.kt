package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.presentation.wrapup.component.WrapUpDiaryCard
import com.hilingual.presentation.wrapup.component.WrapUpHistogram
import com.hilingual.presentation.wrapup.component.WrapUpPageTitle
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun WrapUpTimePage(
    data: WrapUpUiModel,
    onDiaryClick: (WrapUpDiaryUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        WrapUpPageTitle(label = "You are an", title = data.timeType.title, subtitle = data.timeType.description)
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            WrapUpHistogram(counts = data.hourlyCounts, modifier = Modifier.size(290.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "평균 작성 시간", style = HilingualTheme.typography.wrapUpCaption12)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(data.averageTime.hour, data.averageTime.minute).forEachIndexed { index, value ->
                        if (index == 1) Text(text = ":", style = HilingualTheme.typography.wrapUpDisplayEn40)
                        Text(
                            text = String.format(Locale.US, "%02d", value),
                            style = HilingualTheme.typography.wrapUpDisplayEn40,
                            color = HilingualTheme.colors.hilingualOrange,
                            modifier = Modifier.background(HilingualTheme.colors.white, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
        data.latestDiary?.let { diary ->
            WrapUpDiaryCard(
                diary = diary,
                title = "Up Late Writing... at ${data.averageTime.format(
                    DateTimeFormatter.ofPattern("h:mm a", Locale.US),
                )}",
                onClick = { onDiaryClick(diary) },
            )
        }
    }
}
