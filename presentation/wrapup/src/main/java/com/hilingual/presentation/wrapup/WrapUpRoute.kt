package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hilingual.core.common.analytics.Page
import com.hilingual.core.common.analytics.TriggerType
import com.hilingual.core.common.extension.collectSideEffect
import com.hilingual.core.common.extension.launchCustomTabs
import com.hilingual.core.common.model.HilingualMessage
import com.hilingual.core.common.provider.LocalTracker
import com.hilingual.core.common.trigger.LocalMessageController
import com.hilingual.core.common.util.RetryOnReconnect
import com.hilingual.core.common.util.UiState
import com.hilingual.core.designsystem.component.indicator.HilingualLoadingIndicator
import com.hilingual.core.designsystem.component.view.HilingualLoadErrorView
import com.hilingual.core.designsystem.component.view.LoadErrorViewAction
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.core.ui.util.rememberImageExporter

@Composable
internal fun WrapUpRoute(
    onClose: () -> Unit,
    onWriteDiary: () -> Unit,
    viewModel: WrapUpViewModel = hiltViewModel(),
) {
    var isClosing by remember { mutableStateOf(false) }
    val close: () -> Unit = {
        if (!isClosing) {
            isClosing = true
            onClose()
        }
    }
    val tracker = LocalTracker.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RetryOnReconnect(
        isLoading = uiState is UiState.Loading,
        shouldRetry = uiState is UiState.Failure,
        onRetry = viewModel::retryLoad,
    )
    val config by viewModel.config.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val surveyUri = WRAP_UP_SURVEY_URL.toUri()
    val isWrapUpVisible = config?.isVisibleAt()
    LaunchedEffect(isWrapUpVisible) {
        if (isWrapUpVisible == false) close()
    }
    val capsule by viewModel.capsuleState.collectAsStateWithLifecycle()
    val state = rememberWrapUpState()
    val imageExporter = rememberImageExporter()
    val messageController = LocalMessageController.current
    val haptic = LocalHapticFeedback.current
    viewModel.sideEffect.collectSideEffect { effect ->
        when (effect) {
            WrapUpSideEffect.CapsuleSealed -> {
                state.isWritingCapsule = false
                state.isSealingAnimationPlaying = true
            }

            WrapUpSideEffect.ShowSealFailure -> messageController(
                HilingualMessage.Toast("보관하지 못했어요. 다시 시도해주세요."),
            )

            WrapUpSideEffect.CapsuleInputRejected -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    when (val result = uiState) {
        is UiState.Success -> {
            val pages = WrapUpPage.storyPages(result.data)
            val page = state.page
            if (page != WrapUpPage.COVER && page !in pages) {
                LaunchedEffect(page, pages) {
                    state.selectedDiaryId = null
                    state.page = pages.firstOrNull { it.ordinal > page.ordinal } ?: pages.last()
                }
                HilingualLoadingIndicator(backgroundColor = HilingualTheme.colors.wrapUpNightBase)
                return
            }
            val properties = mapOf(
                "page" to state.page.eventPage,
                "flow" to if (result.data.numbers.entries == 0L) "empty" else "default",
            )
            LaunchedEffect(state.page, isWrapUpVisible) {
                if (isWrapUpVisible == true) {
                    tracker.logPageAction(TriggerType.VIEW, Page.WRAPUP, "page", properties)
                }
            }
            val fileName = "hilingual_wrapup_${result.data.year}_${state.page.name.lowercase()}"
            WrapUpScreen(
                data = result.data,
                capsule = capsule,
                state = state,
                pages = pages,
                onClose = close,
                onTextChanged = viewModel::updateCapsuleText,
                onDiscardCapsule = {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    viewModel.discardCapsule()
                },
                onSealCapsule = {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    viewModel.sealTimeCapsule()
                },
                onSaveImage = {
                    tracker.logPageAction(TriggerType.CLICK, Page.WRAPUP, "save", properties)
                    imageExporter.saveToGallery(
                        fileName = fileName,
                        onSuccess = { messageController(HilingualMessage.Toast("연말결산이 이미지로 저장되었어요.")) },
                        onFailure = { messageController(HilingualMessage.Toast("이미지를 저장하지 못했어요. 다시 시도해주세요.")) },
                    )
                },
                onShareImage = {
                    tracker.logPageAction(TriggerType.CLICK, Page.WRAPUP, "share", properties)
                    imageExporter.share(
                        fileName = fileName,
                        onFailure = { messageController(HilingualMessage.Toast("이미지를 공유하지 못했어요. 다시 시도해주세요.")) },
                    )
                },
                onWriteDiary = {
                    if (!isClosing) {
                        isClosing = true
                        tracker.logPageAction(
                            trigger = TriggerType.CLICK,
                            page = Page.WRAPUP,
                            action = "diary_write",
                            properties = properties + ("open_time" to System.currentTimeMillis()),
                        )
                        onWriteDiary()
                    }
                },
                onOpenSurvey = { context.launchCustomTabs(surveyUri.toString()) },
                exportContent = {
                    WrapUpExportLayout(data = result.data, page = state.page, modifier = imageExporter.recordModifier)
                },
            )
        }

        is UiState.Failure -> HilingualLoadErrorView(
            action = LoadErrorViewAction.Retry(onRetryClick = viewModel::retryLoad, onBackClick = close),
        )

        else -> HilingualLoadingIndicator(backgroundColor = HilingualTheme.colors.wrapUpNightBase)
    }
}

private const val WRAP_UP_SURVEY_URL = "https://forms.gle/wxovvJJxKpojVuM89"
