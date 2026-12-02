package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.component.WrapUpDiaryCard
import com.hilingual.presentation.wrapup.component.WrapUpDiaryDetail
import com.hilingual.presentation.wrapup.component.wrapUpSpeechTail
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun WrapUpDiaryPage(
    data: WrapUpUiModel,
    onDiaryClick: (WrapUpDiaryUiModel) -> Unit,
    modifier: Modifier = Modifier,
    selectedDiaryId: Long? = null,
    onCloseDiary: () -> Unit = {},
) {
    val enabled = LocalWrapUpMotionEnabled.current
    val tip = remember { Animatable(if (selectedDiaryId == null) 1f else 0f) }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val textStyle = HilingualTheme.typography.bodyR15
    var activeId by remember { mutableStateOf(selectedDiaryId) }
    LaunchedEffect(selectedDiaryId, enabled) {
        if (selectedDiaryId != null) activeId = selectedDiaryId
        tip.animateTo(
            if (selectedDiaryId ==
                null
            ) {
                1f
            } else {
                0f
            },
            tween(
                if (enabled) {
                    if (selectedDiaryId ==
                        null
                    ) {
                        250
                    } else {
                        150
                    }
                } else {
                    0
                },
                if (enabled && selectedDiaryId == null) 350 else 0,
            ),
        )
    }
    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(density) { (maxWidth - 32.dp).roundToPx() }.coerceAtLeast(1)
        val availableHeight = maxHeight
        Text(
            text = "카드를 클릭하면 그날의 일기를 읽을 수 있어요!",
            style = HilingualTheme.typography.wrapUpBody15,
            color = HilingualTheme.colors.wrapUpNightBase,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 32.dp).graphicsLayer {
                alpha = tip.value
                translationY = -6.dp.toPx() * (1f - tip.value)
            }.wrapUpSpeechTail(HilingualTheme.colors.white)
                .background(HilingualTheme.colors.white, RoundedCornerShape(20.dp)).padding(12.dp),
        )
        listOfNotNull(data.firstDiary, data.longestDiary).distinctBy { it.id }.forEachIndexed { index, diary ->
            val isSelected = selectedDiaryId == diary.id
            val isActive = activeId == diary.id
            val position = remember(diary.id, index) { Animatable(0f) }
            val expansion = remember(diary.id, index) { Animatable(0f) }
            val content = remember(diary.id, index) { Animatable(0f) }
            val other = remember(diary.id, index) { Animatable(1f) }
            val textHeight = with(density) {
                measurer.measure(
                    AnnotatedString(diary.originalText),
                    textStyle,
                    constraints = Constraints(maxWidth = widthPx),
                ).size.height.toDp()
            }
            val fullHeight = (textHeight + 104.dp + if (diary.imageUrl.isNullOrBlank()) 0.dp else 180.dp).coerceAtLeast(
                169.dp,
            )
            val isLong = fullHeight > availableHeight
            val expandedHeight = if (isLong) minOf(526.dp, availableHeight) else fullHeight
            val idleY = if (index == 0) 100.dp else 296.dp
            val targetY = if (isLong) 0.dp else (availableHeight - expandedHeight) / 2
            LaunchedEffect(selectedDiaryId, enabled) {
                val duration = if (enabled) 1 else 0
                if (isSelected) {
                    coroutineScope {
                        launch {
                            position.animateTo(
                                1f,
                                tween(
                                    (if (isLong) 350 else 450) * duration,
                                    easing = if (isLong) {
                                        CubicBezierEasing(
                                            0.3f,
                                            0.8f,
                                            0.3f,
                                            1f,
                                        )
                                    } else {
                                        CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.15f)
                                    },
                                ),
                            )
                        }
                        launch {
                            expansion.animateTo(
                                1f,
                                tween(
                                    (if (isLong) 500 else 450) * duration,
                                    if (isLong) {
                                        300 *
                                            duration
                                    } else {
                                        0
                                    },
                                ),
                            )
                        }
                        launch { content.animateTo(1f, tween(400 * duration, 300 * duration)) }
                        launch { other.snapTo(1f) }
                    }
                } else if (isActive) {
                    coroutineScope {
                        launch { content.animateTo(0f, tween(150 * duration)) }
                        launch { expansion.animateTo(0f, tween(300 * duration)) }
                        launch {
                            position.animateTo(
                                0f,
                                tween(400 * duration, 200 * duration, CubicBezierEasing(0.3f, 0.8f, 0.3f, 1f)),
                            )
                        }
                    }
                    activeId = null
                } else {
                    other.animateTo(if (selectedDiaryId == null) 1f else 0f, tween(200 * duration))
                }
            }
            val title = when {
                diary.id == data.firstDiary?.id && diary.id == data.longestDiary?.id -> {
                    "Your First & Longest Diary was..."
                }

                index == 0 -> "Your First Diary was..."

                else -> "Your Longest Diary was..."
            }
            val titleColor = if (index ==
                0
            ) {
                HilingualTheme.colors.hilingualBlue
            } else {
                HilingualTheme.colors.hilingualOrange
            }
            Box(
                modifier = Modifier.fillMaxWidth().offset(y = idleY + (targetY - idleY) * position.value)
                    .height(169.dp + (expandedHeight - 169.dp) * expansion.value)
                    .zIndex(if (isActive) 2f else 1f)
                    .graphicsLayer {
                        val remaining = 1f - position.value
                        rotationZ = (if (index == 0) -2f else 2f) * remaining
                        alpha = if (isActive) 1f else other.value
                        translationY = (if (index == 0) -24f else 24f) * (1f - other.value) * density.density
                        scaleX = 0.96f + 0.04f * other.value
                        scaleY = scaleX
                        shadowElevation = 14.dp.toPx() * position.value
                        shape = RoundedCornerShape(8.dp)
                    },
            ) {
                if (content.value < 1f) {
                    WrapUpDiaryCard(
                        diary = diary,
                        title = title,
                        titleColor = titleColor,
                        onClick = { if (activeId == null) onDiaryClick(diary) },
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - content.value },
                    )
                }
                if (content.value > 0f) {
                    WrapUpDiaryDetail(
                        diary = diary,
                        title = title,
                        titleColor = titleColor,
                        onClose = onCloseDiary,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            alpha = content.value
                            translationY = -8.dp.toPx() * (1f - content.value)
                        },
                    )
                }
            }
        }
    }
}
