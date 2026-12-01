package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress

@Composable
internal fun WrapUpPageTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    subtitle: String? = null,
) {
    val labelProgress = rememberWrapUpProgress(550)
    val subtitleProgress = rememberWrapUpProgress(340, 780)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        label?.let {
            Text(
                text = it,
                style = HilingualTheme.typography.wrapUpLabel13,
                modifier = Modifier.graphicsLayer {
                    alpha = labelProgress.value
                    scaleX = 0.7f + labelProgress.value * 0.3f
                    scaleY = scaleX
                },
            )
        }
        val words = title.split(" ", limit = 2)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            words.forEachIndexed { index, word ->
                val progress = rememberWrapUpProgress(if (index == 0) 333 else 500, if (index == 0) 167 else 333)
                Text(
                    text = word,
                    style = HilingualTheme.typography.wrapUpDisplayEn40,
                    modifier = Modifier.graphicsLayer {
                        alpha = progress.value
                        val peak = if (progress.value <= 0.6f) {
                            0.3f + progress.value / 0.6f * 0.87f
                        } else {
                            1.17f - (progress.value - 0.6f) / 0.4f * 0.17f
                        }
                        scaleX = peak
                        scaleY = peak
                    },
                )
            }
        }
        subtitle?.let {
            Text(
                text = it,
                style = HilingualTheme.typography.wrapUpBody15,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = subtitleProgress.value },
            )
        }
    }
}
