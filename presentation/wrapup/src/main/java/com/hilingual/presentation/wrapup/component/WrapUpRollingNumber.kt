package com.hilingual.presentation.wrapup.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn50
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpDigitSteps
import kotlin.math.floor
import kotlin.math.min

@Composable
internal fun WrapUpRollingNumber(value: String, color: Color, modifier: Modifier = Modifier, delayMillis: Int = 1100) {
    val measurer = rememberTextMeasurer()
    val style = HilingualTheme.typography.wrapUpDisplayEn50.copy(color = color)
    val glyphs = remember(measurer, style, value) {
        ("0123456789" + value).toSet().associateWith { character ->
            measurer.measure(character.toString(), style, softWrap = false, maxLines = 1)
        }
    }
    val digitWidth = (0..9).maxOf { glyphs.getValue(it.digitToChar()).size.width }.toFloat()
    val density = LocalDensity.current
    val lineHeight = with(density) { style.lineHeight.toPx() }
    BoxWithConstraints(modifier = modifier.clearAndSetSemantics { contentDescription = value }) {
        val totalWidth = value.sumOf { character ->
            (if (character.isDigit()) digitWidth else glyphs.getValue(character).size.width.toFloat()).toDouble()
        }.toFloat()
        val numberScale = with(density) {
            minOf(1f, maxHeight.toPx() / lineHeight, maxWidth.toPx() / totalWidth)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            value.forEachIndexed { index, character ->
                val width = if (character.isDigit()) digitWidth else glyphs.getValue(character).size.width.toFloat()
                val digitIndex = value.take(index).count { it.isDigit() }
                val progress = if (character.isDigit()) {
                    rememberWrapUpProgress(950 + digitIndex * 170, delayMillis, CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f))
                } else {
                    null
                }
                Canvas(
                    modifier = Modifier.size(
                        with(density) { (width * numberScale).toDp() },
                        with(density) { (lineHeight * numberScale).toDp() },
                    ).clipToBounds(),
                ) {
                    // Measure the actual font instead of clipping every digit to a fixed 26sp by 51sp box.
                    val fit = min(size.width / width, size.height / lineHeight)
                    scale(fit, pivot = Offset.Zero) {
                        if (character.isDigit()) {
                            val position = wrapUpDigitSteps(value, index) * requireNotNull(progress).value
                            val current = floor(position).toInt()
                            val fraction = position - current
                            repeat(2) { row ->
                                val text = glyphs.getValue(((current + row) % 10).digitToChar())
                                drawText(
                                    text,
                                    topLeft = Offset(
                                        (width - text.size.width) / 2f,
                                        (row - fraction) * lineHeight + (lineHeight - text.size.height) / 2f,
                                    ),
                                )
                            }
                        } else {
                            val text = glyphs.getValue(character)
                            drawText(text, topLeft = Offset(0f, (lineHeight - text.size.height) / 2f))
                        }
                    }
                }
            }
        }
    }
}
