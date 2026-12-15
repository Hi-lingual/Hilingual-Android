package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.component.WrapUpDiaryCard
import com.hilingual.presentation.wrapup.component.WrapUpDiaryDetail
import com.hilingual.presentation.wrapup.component.wrapUpSpeechBubble
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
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
                WrapUpEasings.Ease,
            ),
        )
    }
    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(density) { (maxWidth - 32.dp).roundToPx() }.coerceAtLeast(1)
        val availableHeight = maxHeight
        val diaries = listOfNotNull(data.firstDiary, data.longestDiary).distinctBy { it.id }
        val previewHeight = 169.dp
        val centeredCardTop = ((availableHeight - previewHeight) / 2).coerceAtLeast(0.dp)
        val tipTop = if (diaries.size == 1) (centeredCardTop - 62.dp).coerceAtLeast(0.dp) else 32.dp
        Text(
            text = "카드를 클릭하면 그날의 일기를 읽을 수 있어요!",
            style = HilingualTheme.typography.wrapUpBody15,
            color = HilingualTheme.colors.wrapUpNightBase,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = tipTop).graphicsLayer {
                alpha = tip.value
                translationY = -6.dp.toPx() * (1f - tip.value)
            }.wrapUpSpeechBubble(HilingualTheme.colors.white)
                .height(38.dp).wrapContentHeight(Alignment.CenterVertically).padding(horizontal = 16.dp),
        )
        diaries.forEachIndexed { index, diary ->
            val isSelected = selectedDiaryId == diary.id
            val isActive = activeId == diary.id
            val position = remember(diary.id, index) { Animatable(0f) }
            val expansion = remember(diary.id, index) { Animatable(0f) }
            val content = remember(diary.id, index) { Animatable(0f) }
            val other = remember(diary.id, index) { Animatable(1f) }
            val otherPosition = remember(diary.id, index) { Animatable(1f) }
            val shadow = remember(diary.id, index) { Animatable(0f) }
            val textHeight = with(density) {
                measurer.measure(
                    AnnotatedString(diary.originalText),
                    textStyle,
                    constraints = Constraints(maxWidth = widthPx),
                ).size.height.toDp()
            }
            val fullHeight = (textHeight + 104.dp + if (diary.imageUrl.isNullOrBlank()) 0.dp else 180.dp).coerceAtLeast(
                previewHeight,
            )
            val isLong = fullHeight > availableHeight
            val expandedHeight = if (isLong) minOf(526.dp, availableHeight) else fullHeight
            val idleY = when {
                diaries.size == 1 -> centeredCardTop
                index == 0 -> 100.dp
                else -> 296.dp
            }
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
                                    CubicBezierEasing(0.3f, 0.8f, 0.3f, 1f),
                                ),
                            )
                        }
                        launch {
                            if (isLong) {
                                content.animateTo(1f, tween(400 * duration, 300 * duration, WrapUpEasings.Ease))
                            } else {
                                content.snapTo(1f)
                            }
                        }
                        launch { shadow.animateTo(1f, tween(300 * duration, easing = WrapUpEasings.Ease)) }
                        launch { other.snapTo(1f) }
                    }
                } else if (isActive) {
                    coroutineScope {
                        launch { content.snapTo(0f) }
                        launch { shadow.animateTo(0f, tween(300 * duration, easing = WrapUpEasings.Ease)) }
                        launch {
                            expansion.animateTo(
                                0f,
                                tween(300 * duration, easing = CubicBezierEasing(0.3f, 0.8f, 0.3f, 1f)),
                            )
                        }
                        launch {
                            position.animateTo(
                                0f,
                                tween(
                                    400 * duration,
                                    if (isLong) 200 * duration else 0,
                                    CubicBezierEasing(0.3f, 0.8f, 0.3f, 1f),
                                ),
                            )
                        }
                    }
                    activeId = null
                } else {
                    val restoring = selectedDiaryId == null
                    val restoreDelay = if (restoring && index == 1) 200 * duration else 0
                    coroutineScope {
                        launch {
                            other.animateTo(
                                if (restoring) 1f else 0f,
                                tween((if (restoring) 300 else 200) * duration, restoreDelay, WrapUpEasings.Ease),
                            )
                        }
                        launch {
                            otherPosition.animateTo(
                                if (restoring) 1f else 0f,
                                tween((if (restoring) 400 else 300) * duration, restoreDelay, WrapUpEasings.Ease),
                            )
                        }
                    }
                }
            }
            val isLongestDiary = diary.id != data.firstDiary?.id && diary.id == data.longestDiary?.id
            val idleRotation = if (isLongestDiary) 2f else -2f
            val title = if (isLongestDiary) "Your Longest Diary was.." else "Your First Diary was..."
            val titleColor = if (isLongestDiary) {
                HilingualTheme.colors.hilingualOrange
            } else {
                HilingualTheme.colors.hilingualBlue
            }
            Box(
                modifier = Modifier.fillMaxWidth().offset(y = idleY + (targetY - idleY) * position.value)
                    .height(previewHeight + (expandedHeight - previewHeight) * expansion.value)
                    .zIndex(if (isActive) 2f else 1f)
                    .graphicsLayer {
                        val remaining = 1f - position.value
                        rotationZ = idleRotation * remaining
                        alpha = if (isActive) 1f else other.value
                        translationY = (if (index == 0) -24f else 24f) * (1f - otherPosition.value) * density.density
                        scaleX = 0.96f + 0.04f * otherPosition.value
                        scaleY = scaleX
                        shadowElevation = 14.dp.toPx() * shadow.value
                        shape = RoundedCornerShape(8.dp)
                    },
            ) {
                if (isActive && isSelected) {
                    WrapUpDiaryDetail(
                        diary = diary,
                        title = title,
                        titleColor = titleColor,
                        onClose = onCloseDiary,
                        contentAlpha = { content.value },
                        contentTranslationY = { -8f * (1f - content.value) },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    WrapUpDiaryCard(
                        diary = diary,
                        title = title,
                        titleColor = titleColor,
                        onClick = { onDiaryClick(diary) },
                        modifier = Modifier.fillMaxSize(),
                        isClickable = activeId == null && selectedDiaryId == null,
                    )
                }
            }
        }
    }
}

@Preview(name = "DIARY", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpDiaryPreview() = WrapUpPagePreview(WrapUpPage.DIARY)

@Preview(name = "SingleDiary", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpSingleDiaryPreview() = WrapUpPagePreview(
    page = WrapUpPage.DIARY,
    data = WrapUpUiModel.Fake.copy(firstDiary = WrapUpUiModel.Fake.longestDiary),
)

@Preview(name = "FirstDiaryOnly", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpFirstDiaryOnlyPreview() = WrapUpPagePreview(
    page = WrapUpPage.DIARY,
    data = WrapUpUiModel.Fake.copy(longestDiary = null),
)
