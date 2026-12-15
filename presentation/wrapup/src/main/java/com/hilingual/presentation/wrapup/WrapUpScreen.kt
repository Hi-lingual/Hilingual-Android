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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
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
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import com.hilingual.presentation.wrapup.model.WrapUpTimeType
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.WrapUpEndingBackdrop
import com.hilingual.presentation.wrapup.motion.WrapUpSnowLayer
import com.hilingual.presentation.wrapup.motion.rememberWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.page.WrapUpCoverBackdrop
import com.hilingual.presentation.wrapup.page.WrapUpCoverPage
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
    pages: List<WrapUpPage> = WrapUpPage.storyPages(data),
    exportContent: @Composable () -> Unit = {},
) {
    val selectedDiary = listOfNotNull(data.firstDiary, data.longestDiary, data.writingTime?.latestDiary)
        .firstOrNull { it.id == state.selectedDiaryId }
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
    LaunchedEffect(data.timeCapsule.isSealed) {
        if (data.timeCapsule.isSealed) state.isWritingCapsule = false
    }
    val motionEnabled = LocalWrapUpMotionEnabled.current && rememberWrapUpMotionEnabled()
    CompositionLocalProvider(
        LocalContentColor provides HilingualTheme.colors.white,
        LocalWrapUpMotionEnabled provides motionEnabled,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            exportContent()
            WrapUpBackdrop(data = data, page = state.page)
            WrapUpStoryLayout(
                data = data,
                capsule = capsule,
                state = state,
                pages = pages,
                selectedDiary = selectedDiary,
                onBack = onBack,
                onClose = onClose,
                onTextChanged = onTextChanged,
                onSaveImage = onSaveImage,
                onShareImage = onShareImage,
                onWriteDiary = onWriteDiary,
                onOpenSurvey = onOpenSurvey,
            )
            if (state.page == WrapUpPage.COVER) {
                WrapUpSnowLayer(modifier = Modifier.fillMaxSize())
            }
        }
        WrapUpExitDialog(state = state, isSaving = capsule.isSaving, onDiscardCapsule = onDiscardCapsule)
        WrapUpSealDialog(state = state, year = data.year, onSealCapsule = onSealCapsule)
    }
}

@Composable
private fun WrapUpBackdrop(data: WrapUpUiModel, page: WrapUpPage) {
    Box(modifier = Modifier.fillMaxSize().background(wrapUpBackground(data, page)))
    if (page == WrapUpPage.COVER) {
        WrapUpCoverBackdrop(modifier = Modifier.fillMaxSize())
    }
    if (page == WrapUpPage.ENDING) {
        WrapUpEndingBackdrop(data.year, data.timeCapsule.isSealed, modifier = Modifier.fillMaxSize())
    }
    if (page != WrapUpPage.COVER) {
        WrapUpSnowLayer(modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun WrapUpStoryLayout(
    data: WrapUpUiModel,
    capsule: TimeCapsuleUiState,
    state: WrapUpState,
    pages: List<WrapUpPage>,
    selectedDiary: WrapUpDiaryUiModel?,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onTextChanged: (String) -> Unit,
    onSaveImage: () -> Unit,
    onShareImage: () -> Unit,
    onWriteDiary: () -> Unit,
    onOpenSurvey: () -> Unit,
) {
    val isStoryInteractive = state.page != WrapUpPage.COVER &&
        !state.isWritingCapsule &&
        !state.isSealingAnimationPlaying &&
        selectedDiary == null
    val diaryBackgroundModifier = if (state.page == WrapUpPage.DIARY && selectedDiary != null) {
        Modifier.noRippleClickable { state.selectedDiaryId = null }
    } else {
        Modifier
    }
    val systemBars = WindowInsets.systemBars
    val storyInsets = if (state.page == WrapUpPage.COVER) {
        systemBars.union(WindowInsets(bottom = 42.dp))
    } else {
        systemBars
    }
    Column(
        modifier = Modifier.fillMaxSize().statusBarColor(HilingualTheme.colors.wrapUpNightBase)
            .windowInsetsPadding(storyInsets)
            .then(if (state.isWritingCapsule) Modifier.imePadding() else Modifier)
            .then(diaryBackgroundModifier)
            .wrapUpStoryGestures(
                page = state.page,
                pages = pages,
                enabled = isStoryInteractive,
                onPrevious = { state.movePrevious(pages) },
                onNext = { state.moveNext(pages, onClose) },
            ),
    ) {
        WrapUpHeader(
            onClose = onBack,
            currentPage = pages.indexOf(state.page).takeIf { it >= 0 },
            pageCount = pages.size,
        )
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = if (state.page == WrapUpPage.COVER) 0.dp else 8.dp),
        ) {
            WrapUpStoryBody(data = data, capsule = capsule, state = state, onTextChanged = onTextChanged)
            if (state.page != WrapUpPage.DIARY) {
                WrapUpDiaryOverlay(data = data, state = state, selectedDiary = selectedDiary)
            }
        }
        if (selectedDiary != null && state.page == WrapUpPage.DIARY) {
            Spacer(Modifier.height(86.dp))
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
                onClose = onClose,
            )
        }
    }
}

private fun Modifier.wrapUpStoryGestures(
    page: WrapUpPage,
    pages: List<WrapUpPage>,
    enabled: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
): Modifier {
    if (!enabled) return this
    return pointerInput(page, pages) {
        detectTapGestures { position ->
            if (position.x < size.width / 2f) onPrevious() else onNext()
        }
    }.pointerInput(page, pages) {
        var distance = 0f
        detectHorizontalDragGestures(
            onDragStart = { distance = 0f },
            onHorizontalDrag = { change, amount ->
                change.consume()
                distance += amount
            },
            onDragEnd = {
                if (abs(distance) <= 48.dp.toPx()) return@detectHorizontalDragGestures
                if (distance < 0) onNext() else onPrevious()
            },
        )
    }
}

@Composable
private fun WrapUpStoryBody(
    data: WrapUpUiModel,
    capsule: TimeCapsuleUiState,
    state: WrapUpState,
    onTextChanged: (String) -> Unit,
) {
    when {
        state.page == WrapUpPage.DIARY -> WrapUpDiaryPage(
            data = data,
            onDiaryClick = { state.selectedDiaryId = it.id },
            selectedDiaryId = state.selectedDiaryId,
            onCloseDiary = { state.selectedDiaryId = null },
            modifier = Modifier.fillMaxSize(),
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

@Composable
private fun WrapUpDiaryOverlay(data: WrapUpUiModel, state: WrapUpState, selectedDiary: WrapUpDiaryUiModel?) {
    val motionEnabled = LocalWrapUpMotionEnabled.current
    AnimatedContent(
        targetState = selectedDiary,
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
    ) { detail ->
        if (detail == null) return@AnimatedContent
        WrapUpExpandedDiary(data = data, state = state, diary = detail)
    }
}

@Composable
private fun WrapUpExpandedDiary(data: WrapUpUiModel, state: WrapUpState, diary: WrapUpDiaryUiModel) {
    val title = when {
        state.page == WrapUpPage.TIME -> "Up Late Writing..."
        diary.id == data.firstDiary?.id -> "Your First Diary was..."
        else -> "Your Longest Diary was..."
    }
    val titleColor = if (diary.id == data.longestDiary?.id && diary.id != data.firstDiary?.id) {
        HilingualTheme.colors.hilingualOrange
    } else {
        HilingualTheme.colors.hilingualBlue
    }
    Box(
        modifier = Modifier.fillMaxSize().noRippleClickable { state.selectedDiaryId = null }.padding(top = 8.dp),
    ) {
        WrapUpDiaryDetail(
            diary = diary,
            onClose = { state.selectedDiaryId = null },
            title = title,
            titleColor = titleColor,
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(526.dp),
        )
    }
}

@Composable
private fun WrapUpExitDialog(state: WrapUpState, isSaving: Boolean, onDiscardCapsule: () -> Unit) {
    if (!state.isExitDialogVisible) return
    TwoButtonDialog(
        title = "지금 나가면 작성한 내용이 삭제돼요.",
        description = "정말 나가시겠어요?",
        cancelText = "아니요",
        confirmText = "나가기",
        onNegative = { state.isExitDialogVisible = false },
        onPositive = {
            if (!isSaving) {
                state.isExitDialogVisible = false
                state.isWritingCapsule = false
                onDiscardCapsule()
            }
        },
        onDismiss = { state.isExitDialogVisible = false },
    )
}

@Composable
private fun WrapUpSealDialog(state: WrapUpState, year: Int, onSealCapsule: () -> Unit) {
    if (!state.isSealDialogVisible) return
    TwoButtonDialog(
        title = "타임캡슐을 보관할까요?",
        description = "저장 후에는 수정하거나 삭제할 수 없어요.\n" +
            "${year + 1}년 연말결산에서 다시 만나요!",
        cancelText = "아니요",
        confirmText = "보관하기",
        onNegative = { state.isSealDialogVisible = false },
        onPositive = {
            state.isSealDialogVisible = false
            onSealCapsule()
        },
        onDismiss = { state.isSealDialogVisible = false },
    )
}

@Composable
internal fun WrapUpPageContent(data: WrapUpUiModel, state: WrapUpState, modifier: Modifier = Modifier) {
    when (state.page) {
        WrapUpPage.COVER -> WrapUpCoverPage(modifier)

        WrapUpPage.LEVEL -> Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
            WrapUpLevelPage(data, Modifier.fillMaxWidth().aspectRatio(328f / 526f))
        }

        WrapUpPage.NUMBERS -> WrapUpNumbersPage(data, modifier)

        WrapUpPage.TIME -> data.writingTime?.let { writingTime ->
            WrapUpTimePage(
                writingTime = writingTime,
                onDiaryClick = { state.selectedDiaryId = it.id },
                modifier = modifier,
                isDiaryExpanded = state.selectedDiaryId != null,
            )
        }

        WrapUpPage.DIARY -> WrapUpDiaryPage(data, { state.selectedDiaryId = it.id }, modifier)

        WrapUpPage.TIME_CAPSULE -> {
            if (state.isSealingAnimationPlaying) {
                WrapUpSealingScene(data.year, { state.isSealingAnimationPlaying = false }, modifier)
            } else {
                WrapUpTimeCapsulePage(data.year, data.timeCapsule.isSealed, modifier)
            }
        }

        WrapUpPage.ENDING -> WrapUpEndingPage(data.year, data.nickname, data.numbers.entries > 0, modifier)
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
) {
    val coverCta = if (state.page == WrapUpPage.COVER) {
        key(WrapUpPage.COVER) {
            rememberWrapUpProgress(450, 4650, WrapUpEasings.EaseOut)
        }
    } else {
        null
    }
    val endingCta = if (state.page == WrapUpPage.ENDING) {
        key(WrapUpPage.ENDING) {
            rememberWrapUpProgress(500, 5500, WrapUpEasings.EaseOut)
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
                    text = if (data.numbers.entries > 0) "설문 참여하기" else "첫 일기 쓰러가기",
                    onClick = if (data.numbers.entries > 0) onOpenSurvey else onWriteDiary,
                    outlined = true,
                    enabled = endingCta?.value == 1f,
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
                if (!data.timeCapsule.isSealed) {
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
    return when (data.writingTime?.timeType) {
        WrapUpTimeType.EARLY_BIRD -> HilingualTheme.colors.wrapUpEarlyBird
        WrapUpTimeType.DAYDREAMER -> HilingualTheme.colors.wrapUpDaydreamer
        WrapUpTimeType.GOLDEN_HOUR -> HilingualTheme.colors.wrapUpGoldenHour
        WrapUpTimeType.NIGHT_OWL -> HilingualTheme.colors.wrapUpSky
        null -> HilingualTheme.colors.wrapUpSky
    }
}

@Composable
internal fun WrapUpPagePreview(page: WrapUpPage, data: WrapUpUiModel = WrapUpUiModel.Fake) {
    HilingualTheme {
        CompositionLocalProvider(LocalWrapUpMotionEnabled provides false) {
            WrapUpScreen(
                data = data,
                capsule = TimeCapsuleUiState(),
                state = WrapUpState(page = page),
                onClose = {},
                onTextChanged = {},
                onDiscardCapsule = {},
                onSealCapsule = {},
                onSaveImage = {},
                onShareImage = {},
                onWriteDiary = {},
                onOpenSurvey = {},
            )
        }
    }
}
