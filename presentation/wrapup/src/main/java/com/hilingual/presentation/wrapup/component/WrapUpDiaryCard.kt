package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.component.image.NetworkImage
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDiaryLabel14
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun WrapUpDiaryCard(
    diary: WrapUpDiaryUiModel,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = HilingualTheme.colors.hilingualBlue,
    isClickable: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth().height(169.dp).clip(RoundedCornerShape(8.dp))
            .background(HilingualTheme.colors.white)
            .then(if (isClickable) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        WrapUpSingleLineText(
            text = title,
            color = HilingualTheme.colors.white,
            style = HilingualTheme.typography.wrapUpDiaryLabel14,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth().background(titleColor).padding(horizontal = 16.dp, vertical = 12.dp),
        )
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 13.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = diary.date.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN)),
                style = HilingualTheme.typography.headSB16,
                color = HilingualTheme.colors.black,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = diary.originalText,
                    style = HilingualTheme.typography.bodyR15,
                    color = HilingualTheme.colors.black,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                )
                diary.imageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl ->
                    NetworkImage(
                        imageUrl = imageUrl,
                        contentDescription = "일기 사진",
                        contentScale = ContentScale.Crop,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(74.dp),
                    )
                }
            }
        }
    }
}
