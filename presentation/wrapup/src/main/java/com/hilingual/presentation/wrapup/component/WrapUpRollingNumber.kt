package com.hilingual.presentation.wrapup.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.sp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn50
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress

@Composable
internal fun WrapUpRollingNumber(value: String, color: Color, modifier: Modifier = Modifier, delayMillis: Int = 1100) {
    val lineHeight = with(LocalDensity.current) { 51.sp.toDp() }
    val digitWidth = with(LocalDensity.current) { 26.sp.toDp() }
    Row(modifier = modifier.clearAndSetSemantics { contentDescription = value }) {
        value.forEachIndexed { index, character ->
            if (character.isDigit()) {
                val target = 20 + character.digitToInt()
                val progress =
                    rememberWrapUpProgress(950 + index * 170, delayMillis, CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f))
                Box(modifier = Modifier.height(lineHeight).width(digitWidth).clipToBounds()) {
                    Column(
                        // The reel must keep its full height inside the clipped single-line viewport.
                        modifier = Modifier.wrapContentHeight(Alignment.Top, unbounded = true).graphicsLayer {
                            translationY =
                                -target * lineHeight.toPx() * progress.value
                        },
                    ) {
                        repeat(target + 1) { digit ->
                            Text(
                                text = (digit % 10).toString(),
                                color = color,
                                style = HilingualTheme.typography.wrapUpDisplayEn50,
                                modifier = Modifier.height(lineHeight),
                            )
                        }
                    }
                }
            } else {
                Text(text = character.toString(), color = color, style = HilingualTheme.typography.wrapUpDisplayEn50)
            }
        }
    }
}
