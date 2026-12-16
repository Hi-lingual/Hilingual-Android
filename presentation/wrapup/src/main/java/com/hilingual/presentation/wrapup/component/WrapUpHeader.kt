package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.R
import com.hilingual.core.designsystem.theme.HilingualTheme

@Composable
internal fun WrapUpHeader(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    currentPage: Int? = null,
    pageCount: Int = 6,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        currentPage?.let { WrapUpProgressBar(currentPage = it, pageCount = pageCount) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.img_logo_small_gray),
                contentDescription = "하이링구얼",
                tint = HilingualTheme.colors.white,
                modifier = Modifier.size(width = 100.dp, height = 25.dp),
            )
            IconButton(onClick = onClose, modifier = Modifier.size(44.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_close_24),
                    contentDescription = "연말결산 닫기",
                    tint = HilingualTheme.colors.white,
                )
            }
        }
    }
}
