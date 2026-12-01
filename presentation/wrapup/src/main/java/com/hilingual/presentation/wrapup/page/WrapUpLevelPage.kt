package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.core.designsystem.theme.wrapUpCardGradient
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.core.designsystem.theme.wrapUpTagCard
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.model.WrapUpLevel
import com.hilingual.presentation.wrapup.model.WrapUpUiModel

@Composable
internal fun WrapUpLevelPage(data: WrapUpUiModel, modifier: Modifier = Modifier) {
    val colors = HilingualTheme.colors
    val cardModifier = modifier.widthIn(max = 420.dp).clip(RoundedCornerShape(16.dp))
    Column(
        modifier = if (data.level == WrapUpLevel.BUILT_DIFFERENT) {
            cardModifier.background(colors.wrapUpCardGradient)
        } else {
            cardModifier.background(colors.hilingualBlue)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text(text = "You are...", style = HilingualTheme.typography.wrapUpLabel13)
            Text(text = data.level.title, style = HilingualTheme.typography.wrapUpDisplayEn40)
            Text(text = data.level.subtitle, style = HilingualTheme.typography.wrapUpBody15)
            val image = when (data.level) {
                WrapUpLevel.FRESH_START, WrapUpLevel.JUST_VIBING -> R.drawable.img_wrapup_card_1
                WrapUpLevel.ON_A_ROLL -> R.drawable.img_wrapup_card_2
                WrapUpLevel.LOCKED_IN -> R.drawable.img_wrapup_card_3
                WrapUpLevel.BUILT_DIFFERENT -> R.drawable.img_wrapup_card_4
            }
            Image(
                painter = painterResource(image),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp),
            )
            Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                drawLine(
                    color = colors.white.copy(alpha = 0.4f),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
                )
            }
            Text(
                text = data.level.description.replace("%s", data.nickname),
                style = HilingualTheme.typography.wrapUpBody15,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
        Text(
            text = "#Hilingual",
            color = colors.wrapUpMist,
            style = HilingualTheme.typography.wrapUpCaption12,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().background(colors.wrapUpTagCard).padding(vertical = 12.dp),
        )
    }
}
