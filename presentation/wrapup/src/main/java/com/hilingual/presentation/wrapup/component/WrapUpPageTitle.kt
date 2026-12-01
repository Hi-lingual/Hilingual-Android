package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpLabel13

@Composable
internal fun WrapUpPageTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    subtitle: String? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        label?.let { Text(text = it, style = HilingualTheme.typography.wrapUpLabel13) }
        Text(text = title, style = HilingualTheme.typography.wrapUpDisplayEn40, textAlign = TextAlign.Center)
        subtitle?.let { Text(text = it, style = HilingualTheme.typography.wrapUpBody15, textAlign = TextAlign.Center) }
    }
}
