package com.hilingual.presentation.wrapup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.hilingual.core.common.extension.noRippleClickable
import com.hilingual.core.common.extension.statusBarColor
import com.hilingual.core.designsystem.component.dialog.TwoButtonDialog
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDaydreamer
import com.hilingual.core.designsystem.theme.wrapUpDusk
import com.hilingual.core.designsystem.theme.wrapUpEarlyBird
import com.hilingual.core.designsystem.theme.wrapUpGoldenHour
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.core.designsystem.theme.wrapUpNightCard
import com.hilingual.core.designsystem.theme.wrapUpSky
import com.hilingual.presentation.wrapup.component.WrapUpButton
import com.hilingual.presentation.wrapup.component.WrapUpDiaryDetail
import com.hilingual.presentation.wrapup.component.WrapUpDownloadButton
import com.hilingual.presentation.wrapup.component.WrapUpHeader
import com.hilingual.presentation.wrapup.model.WrapUpTimeType
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.WrapUpEndingBackdrop
import com.hilingual.presentation.wrapup.motion.WrapUpSnowLayer
import com.hilingual.presentation.wrapup.motion.WrapUpStars
import com.hilingual.presentation.wrapup.motion.rememberWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.page.WrapUpCoverPage
import com.hilingual.presentation.wrapup.page.WrapUpCoverScene
import com.hilingual.presentation.wrapup.page.WrapUpDiaryPage
import com.hilingual.presentation.wrapup.page.WrapUpEndingPage
import com.hilingual.presentation.wrapup.page.WrapUpLevelPage
import com.hilingual.presentation.wrapup.page.WrapUpNumbersPage
import com.hilingual.presentation.wrapup.page.WrapUpSealingScene
import com.hilingual.presentation.wrapup.page.WrapUpTimeCapsulePage
import com.hilingual.presentation.wrapup.page.WrapUpTimeCapsuleWritePage
import com.hilingual.presentation.wrapup.page.WrapUpTimePage
import kotlin.math.abs

@Composable
internal fun WrapUpScreen(
    data: WrapUpUiModel,
    capsule: TimeCapsuleUiState,
    state: WrapUpState,
    onClose: () -> Unit,
    onTextChanged: (String) -> Unit,
    onDiscardCapsule: () -> Unit,
    onSealCapsule: () -> Unit,
    onSaveImage: () -> Unit,
    onShareImage: () -> Unit,
    onWriteDiary: () -> Unit,
    onOpenSurvey: () -> Unit,
    modifier: Modifier = Modifier,
    exportContent: @Composable () -> Unit = {},
    isSurveyAvailable: Boolean = true,
) {
    val pages = WrapUpPage.storyPages(data.entries)
    val selectedDiary = listOfNotNull(data.firstDiary, data.longestDiary, data.latestDiary)
        .firstOrNull { it.id == state.selectedDiaryId }
    val isStoryInteractive =
        state.page != WrapUpPage.COVER &&
            !state.isWritingCapsule &&
            !state.isSealingAnimationPlaying &&
            selectedDiary == null
    val onPrevious = { state.movePrevious(data.entries) }
    val onNext = { state.moveNext(data.entries, onClose) }
    val onBack: () -> Unit = {
        when {
            capsule.isSaving -> Unit

            state.isWritingCapsule && capsule.text.isNotEmpty() -> state.isExitDialogVisible = true

            state.isWritingCapsule -> {
                state.isWritingCapsule = false
                onDiscardCapsule()
            }

            state.selectedDiaryId != null -> state.selectedDiaryId = null

            else -> onClose()
        }
    }
    BackHandler(onBack = onBack)
    LaunchedEffect(data.isTimeCapsuleSealed) {
        if (data.isTimeCapsuleSealed) state.isWritingCapsule = false
    }
    val motionEnabled = LocalWrapUpMotionEnabled.current && rememberWrapUpMotionEnabled()
    CompositionLocalProvider(
        LocalContentColor provides HilingualTheme.colors.white,
        LocalWrapUpMotionEnabled provides motionEnabled,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            exportContent()
            Box(modifier = Modifier.fillMaxSize().background(wrapUpBackground(data, state.page)))
            if (state.page == WrapUpPage.COVER) {
                Box(
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(
                        WindowInsets.systemBars,
                    ).padding(bottom = 86.dp),
                ) {
                    WrapUpCoverScene(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(380.dp))
                }
            }
            if (state.page == WrapUpPage.ENDING) {
                WrapUpEndingBackdrop(data.year, data.isTimeCapsuleSealed, modifier = Modifier.fillMaxSize())
            }
            WrapUpStars(modifier = Modifier.fillMaxSize())
            WrapUpSnowLayer(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier.fillMaxSize().statusBarColor(HilingualTheme.colors.wrapUpNightBase)
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .then(if (state.isWritingCapsule) Modifier.imePadding() else Modifier)
                    .then(
                        if (isStoryInteractive) {
                            Modifier.pointerInput(state.page) {
                                detectTapGestures { position ->
                                    if (position.x < size.width / 2f) onPrevious() else onNext()
                                }
                            }.pointerInput(state.page) {
                                var distance = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { distance = 0f },
                                    onHorizontalDrag = { change, amount ->
                                        change.consume()
                                        distance += amount
                                    },
                                    onDragEnd = {
                                        if (abs(distance) > 48.dp.toPx()) {
                                            if (distance < 0) onNext() else onPrevious()
                                        }
                                    },
                                )
                            }
                        } else {
                            Modifier
                        },
                    ),
            ) {
                WrapUpHeader(
                    onClose = onBack,
                    currentPage = pages.indexOf(state.page).takeIf { it >= 0 },
                    pageCount = pages.size,
                )
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f)
                        .then(
                            if (selectedDiary !=
                                null
                            ) {
                                Modifier.noRippleClickable { state.selectedDiaryId = null }
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (state.page == WrapUpPage.DIARY) {
                        WrapUpDiaryPage(
                            data = data,
                            onDiaryClick = { state.selectedDiaryId = it.id },
                            selectedDiaryId = state.selectedDiaryId,
                            onCloseDiary = { state.selectedDiaryId = null },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        AnimatedContent(
                            targetState = state.selectedDiaryId,
                            transitionSpec = {
                                val duration = if (motionEnabled) 400 else 0
                                (
                                    fadeIn(tween(duration, if (motionEnabled) 150 else 0)) +
                                        scaleIn(tween(duration), initialScale = 0.94f)
                                    ) togetherWith
                                    (fadeOut(tween(duration / 2)) + scaleOut(tween(duration), targetScale = 0.96f))
                            },
                            modifier = Modifier.fillMaxSize(),
                            label = "wrapup_diary_expansion",
                        ) { diaryId ->
                            val detail = listOfNotNull(data.firstDiary, data.longestDiary, data.latestDiary)
                                .firstOrNull { it.id == diaryId }
                            when {
                                detail != null -> WrapUpDiaryDetail(
                                    diary = detail,
                                    onClose = { state.selectedDiaryId = null },
                                    title = when {
                                        state.page == WrapUpPage.TIME -> "Up Late Writing..."
                                        detail.id == data.firstDiary?.id -> "Your First Diary was..."
                                        else -> "Your Longest Diary was..."
                                    },
                                    titleColor = if (detail.id == data.longestDiary?.id &&
                                        detail.id != data.firstDiary?.id
                                    ) {
                                        HilingualTheme.colors.hilingualOrange
                                    } else {
                                        HilingualTheme.colors.hilingualBlue
                                    },
                                )

                                state.isWritingCapsule -> WrapUpTimeCapsuleWritePage(
                                    year = data.year,
                                    nickname = data.nickname,
                                    text = capsule.text,
                                    count = capsule.text.length,
                                    onTextChanged = onTextChanged,
                                    modifier = Modifier.fillMaxSize(),
                                )

                                else -> WrapUpPageContent(data = data, state = state, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
                if (selectedDiary != null && state.page == WrapUpPage.DIARY) {
                    androidx.compose.foundation.layout.Spacer(Modifier.height(86.dp))
                }
                if (selectedDiary == null) {
                    WrapUpFooter(
                        data = data,
                        capsule = capsule,
                        state = state,
                        onSaveImage = onSaveImage,
                        onShareImage = onShareImage,
                        onWriteDiary = onWriteDiary,
                        onOpenSurvey = onOpenSurvey,
                        isSurveyAvailable = isSurveyAvailable,
                        onClose = onClose,
                    )
                }
            }
        }
        if (state.isExitDialogVisible) {
            TwoButtonDialog(
                title = "지금 나가면 작성한 내용이 삭제돼요.",
                description = "정말 나가시겠어요?",
                cancelText = "아니요",
                confirmText = "나가기",
                onNegative = { state.isExitDialogVisible = false },
                onPositive = {
                    if (!capsule.isSaving) {
                        state.isExitDialogVisible = false
                        state.isWritingCapsule = false
                        onDiscardCapsule()
                    }
                },
                onDismiss = { state.isExitDialogVisible = false },
            )
        }
        if (state.isSealDialogVisible) {
            TwoButtonDialog(
                title = "타임캡슐을 봉인할까요?",
                description = "저장 후에는 수정하거나 삭제할 수 없어요.",
                content = { Text(text = "${data.year + 1}년 연말결산에서 다시 만나요!") },
                cancelText = "아니요",
                confirmText = "봉인하기",
                onNegative = { state.isSealDialogVisible = false },
                onPositive = {
                    state.isSealDialogVisible = false
                    onSealCapsule()
                },
                onDismiss = { state.isSealDialogVisible = false },
            )
        }
    }
}

@Composable
internal fun WrapUpPageContent(data: WrapUpUiModel, state: WrapUpState, modifier: Modifier = Modifier) {
    when (state.page) {
        WrapUpPage.COVER -> WrapUpCoverPage(modifier)

        WrapUpPage.LEVEL -> Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
            WrapUpLevelPage(data, Modifier.fillMaxWidth().aspectRatio(328f / 526f))
        }

        WrapUpPage.NUMBERS -> WrapUpNumbersPage(data, modifier)

        WrapUpPage.TIME -> WrapUpTimePage(data, { state.selectedDiaryId = it.id }, modifier)

        WrapUpPage.DIARY -> WrapUpDiaryPage(data, { state.selectedDiaryId = it.id }, modifier)

        WrapUpPage.TIME_CAPSULE -> {
            if (state.isSealingAnimationPlaying) {
                WrapUpSealingScene(data.year, { state.isSealingAnimationPlaying = false }, modifier)
            } else {
                WrapUpTimeCapsulePage(data.year, data.isTimeCapsuleSealed, modifier)
            }
        }

        WrapUpPage.ENDING -> WrapUpEndingPage(data.year, data.nickname, data.entries > 0, modifier)
    }
}

@Composable
private fun WrapUpFooter(
    data: WrapUpUiModel,
    capsule: TimeCapsuleUiState,
    state: WrapUpState,
    onSaveImage: () -> Unit,
    onShareImage: () -> Unit,
    onWriteDiary: () -> Unit,
    onOpenSurvey: () -> Unit,
    onClose: () -> Unit,
    isSurveyAvailable: Boolean,
) {
    val coverCta = if (state.page == WrapUpPage.COVER) {
        key(WrapUpPage.COVER) {
            rememberWrapUpProgress(450, 4650)
        }
    } else {
        null
    }
    val endingCta = if (state.page == WrapUpPage.ENDING) {
        key(WrapUpPage.ENDING) {
            rememberWrapUpProgress(500, 5500)
        }
    } else {
        null
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp).graphicsLayer {
            val entrance = endingCta ?: coverCta
            if (entrance != null) {
                alpha = entrance.value
                translationY = 10.dp.toPx() * (1f - entrance.value)
            }
        },
    ) {
        when {
            state.isWritingCapsule -> WrapUpButton(
                text = if (capsule.isSaving) "보관 중..." else "타임캡슐 보관하기",
                onClick = { state.isSealDialogVisible = true },
                enabled = capsule.canSeal,
            )

            state.page == WrapUpPage.COVER -> WrapUpButton(
                text = "시작하기",
                onClick = { state.page = WrapUpPage.LEVEL },
                enabled = coverCta?.value == 1f,
                containerColor = HilingualTheme.colors.wrapUpNightCard,
                contentColor = HilingualTheme.colors.white,
            )

            state.page == WrapUpPage.ENDING -> {
                WrapUpButton(
                    text = if (data.entries > 0) "설문 참여하기" else "첫 일기 쓰러가기",
                    onClick = if (data.entries > 0) onOpenSurvey else onWriteDiary,
                    outlined = true,
                    enabled = (data.entries == 0 || isSurveyAvailable) && endingCta?.value == 1f,
                )
                TextButton(
                    onClick = onClose,
                    enabled = endingCta?.value == 1f,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(text = "닫기", color = HilingualTheme.colors.wrapUpDusk)
                }
            }

            state.page == WrapUpPage.TIME_CAPSULE -> {
                if (!data.isTimeCapsuleSealed) {
                    WrapUpButton(text = "타임캡슐 쓰러가기", onClick = { state.isWritingCapsule = true })
                }
            }

            else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WrapUpDownloadButton(onClick = onSaveImage)
                WrapUpButton(text = "공유하기", onClick = onShareImage, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun wrapUpBackground(data: WrapUpUiModel, page: WrapUpPage): Brush {
    if (page == WrapUpPage.COVER || page == WrapUpPage.ENDING) return HilingualTheme.colors.wrapUpSky
    if (page != WrapUpPage.TIME) return Brush.verticalGradient(List(2) { HilingualTheme.colors.wrapUpNightBase })
    return when (data.timeType) {
        WrapUpTimeType.EARLY_BIRD -> HilingualTheme.colors.wrapUpEarlyBird
        WrapUpTimeType.DAYDREAMER -> HilingualTheme.colors.wrapUpDaydreamer
        WrapUpTimeType.GOLDEN_HOUR -> HilingualTheme.colors.wrapUpGoldenHour
        WrapUpTimeType.NIGHT_OWL -> HilingualTheme.colors.wrapUpSky
    }
}
