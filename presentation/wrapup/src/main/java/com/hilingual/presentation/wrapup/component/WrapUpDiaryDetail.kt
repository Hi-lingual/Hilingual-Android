package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hilingual.core.common.extension.noRippleClickable
import com.hilingual.core.designsystem.R
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun WrapUpDiaryDetail(
    diary: WrapUpDiaryUiModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Your Diary",
    titleColor: Color = HilingualTheme.colors.hilingualBlue,
) {
    Column(
        modifier = modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
            .background(HilingualTheme.colors.white).noRippleClickable {},
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(titleColor).padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = HilingualTheme.typography.wrapUpLabel13, color = HilingualTheme.colors.white)
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_close_24),
                    contentDescription = "일기 전문 닫기",
                    tint = HilingualTheme.colors.white,
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = diary.date.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN)),
                color = HilingualTheme.colors.black,
                style = HilingualTheme.typography.bodySB14,
            )
            diary.imageUrl?.takeIf { it.isNotBlank() }?.let {
                AsyncImage(model = it, contentDescription = "일기 사진", modifier = Modifier.fillMaxWidth())
            }
            Text(
                text = diary.originalText,
                style = HilingualTheme.typography.bodyR15,
                color = HilingualTheme.colors.black,
            )
        }
    }
}
