package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hilingual.core.common.extension.noRippleClickable
import com.hilingual.core.designsystem.R
import com.hilingual.core.designsystem.component.image.ErrorImageSize
import com.hilingual.core.designsystem.component.image.NetworkImage
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDiaryLabel14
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
    contentAlpha: () -> Float = { 1f },
    contentTranslationY: () -> Float = { 0f },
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
            WrapUpSingleLineText(
                text = title,
                style = HilingualTheme.typography.wrapUpDiaryLabel14,
                color = HilingualTheme.colors.white,
            )
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_close_24),
                    contentDescription = "일기 전문 닫기",
                    tint = HilingualTheme.colors.white,
                )
            }
        }
        Text(
            text = diary.date.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN)),
            color = HilingualTheme.colors.black,
            style = HilingualTheme.typography.bodySB14,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        )
        val scroll = rememberScrollState()
        val scrollColor = HilingualTheme.colors.gray400
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 16.dp, end = 6.dp, bottom = 16.dp)
                .graphicsLayer {
                    alpha = contentAlpha()
                    translationY = contentTranslationY() * density
                }
                .drawWithContent {
                    drawContent()
                    if (scroll.maxValue > 0) {
                        val total = size.height + scroll.maxValue
                        val thumb = (size.height * size.height / total).coerceAtLeast(24.dp.toPx())
                        val top = (size.height - thumb) * scroll.value / scroll.maxValue
                        drawRoundRect(
                            scrollColor,
                            Offset(size.width - 4.dp.toPx(), top),
                            Size(4.dp.toPx(), thumb),
                            CornerRadius(2.dp.toPx()),
                        )
                    }
                },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(end = 10.dp).verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                diary.imageUrl?.takeIf { it.isNotBlank() }?.let {
                    NetworkImage(
                        imageUrl = it,
                        contentDescription = "일기 사진",
                        contentScale = ContentScale.Crop,
                        shape = RoundedCornerShape(8.dp),
                        errorImageSize = ErrorImageSize.LARGE,
                        modifier = Modifier.fillMaxWidth().height(172.dp),
                    )
                }
                Text(
                    text = diary.originalText,
                    style = HilingualTheme.typography.bodyR15,
                    color = HilingualTheme.colors.black,
                )
            }
        }
    }
}
