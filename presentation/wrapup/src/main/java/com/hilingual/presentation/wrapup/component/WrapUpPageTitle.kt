package com.hilingual.presentation.wrapup.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn40
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe

@Composable
internal fun WrapUpPageTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    subtitle: String? = null,
    numbersMotion: Boolean = false,
) {
    val labelProgress = rememberWrapUpProgress(
        550,
        easing = if (numbersMotion) LinearEasing else CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f),
    )
    val subtitleProgress = rememberWrapUpProgress(340, 780, LinearEasing)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        label?.let {
            WrapUpSingleLineText(
                text = it,
                style = HilingualTheme.typography.wrapUpLabel13,
                modifier = Modifier.graphicsLayer {
                    alpha = if (numbersMotion) {
                        wrapUpKeyframe(
                            labelProgress.value,
                            0f to 0f,
                            0.8f to 1f,
                            1f to 1f,
                            easing = { WrapUpEasings.Ease },
                        )
                    } else {
                        labelProgress.value
                    }
                    val scaleProgress = if (numbersMotion) {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        WrapUpEasings.Ease.transform(labelProgress.value)
                    } else {
                        labelProgress.value
                    }
                    scaleX = 0.7f + scaleProgress * 0.3f
                    scaleY = scaleX
                },
            )
        }
        val words = title.split(" ", limit = 2)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            words.forEachIndexed { index, word ->
                val progress = rememberWrapUpProgress(
                    if (index ==
                        0
                    ) {
                        333
                    } else {
                        500
                    },
                    if (index == 0) 167 else 333,
                    LinearEasing,
                )
                WrapUpSingleLineText(
                    text = word,
                    style = HilingualTheme.typography.wrapUpDisplayEn40,
                    modifier = Modifier.graphicsLayer {
                        val t = progress.value
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        alpha = if (index == 0) {
                            wrapUpKeyframe(
                                t,
                                0f to 0f,
                                0.1f to 0.72f,
                                0.2f to 0.84f,
                                0.3f to 0.91f,
                                0.4f to 0.97f,
                                0.5f to 1f,
                                1f to 1f,
                            )
                        } else {
                            wrapUpKeyframe(
                                t, 0f to 0f, 0.067f to 0.15f, 0.133f to 0.35f, 0.2f to 0.5f, 0.267f to 0.58f,
                                0.333f to 0.82f, 0.4f to 0.85f, 0.467f to 0.95f, 0.533f to 1f, 1f to 1f,
                            )
                        }
                        val peak = if (index == 0) {
                            wrapUpKeyframe(
                                t, 0f to 0.88f, 0.1f to 0.94f, 0.2f to 1.02f, 0.3f to 1.1f, 0.4f to 1.15f,
                                0.5f to 1.16f, 0.6f to 1.12f, 0.7f to 1.07f, 0.8f to 1.03f, 0.9f to 1.02f, 1f to 1f,
                            )
                        } else {
                            wrapUpKeyframe(
                                t, 0f to 0.3f, 0.067f to 0.4f, 0.133f to 0.56f, 0.2f to 0.69f,
                                0.267f to 0.81f, 0.333f to 0.93f, 0.4f to 1.02f, 0.467f to 1.09f, 0.533f to 1.15f,
                                0.6f to 1.17f, 0.667f to 1.13f, 0.733f to 1.07f, 0.8f to 1.05f, 0.867f to 1.02f,
                                0.933f to 1.01f, 1f to 1f,
                            )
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
                modifier = Modifier.padding(top = 4.dp).graphicsLayer { alpha = subtitleProgress.value },
            )
        }
    }
}
