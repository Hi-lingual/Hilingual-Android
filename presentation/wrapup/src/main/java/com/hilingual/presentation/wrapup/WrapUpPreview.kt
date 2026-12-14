package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpPreview() = WrapUpPagePreview(WrapUpPage.COVER)

@Preview(name = "P3 Numbers", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpNumbersPreview() = WrapUpPagePreview(WrapUpPage.NUMBERS)

@Preview(name = "LEVEL", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpLevelPreview() = WrapUpPagePreview(WrapUpPage.LEVEL)

@Preview(name = "TIME", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpTimePreview() = WrapUpPagePreview(WrapUpPage.TIME)

@Preview(name = "DIARY", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpDiaryPreview() = WrapUpPagePreview(WrapUpPage.DIARY)

@Preview(name = "SingleDiary", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpSingleDiaryPreview() = WrapUpPagePreview(
    page = WrapUpPage.DIARY,
    data = WrapUpUiModel.Fake.copy(firstDiary = WrapUpUiModel.Fake.longestDiary),
)

@Preview(name = "TIME_CAPSULE", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpTimeCapsulePreview() = WrapUpPagePreview(WrapUpPage.TIME_CAPSULE)

@Preview(name = "ENDING", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpEndingPreview() = WrapUpPagePreview(WrapUpPage.ENDING)

@Preview(name = "EmptyLevel", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpEmptyLevelPreview() = WrapUpPagePreview(WrapUpPage.LEVEL, WrapUpUiModel.FakeEmpty)

@Preview(name = "EmptyEnding", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpEmptyEndingPreview() = WrapUpPagePreview(WrapUpPage.ENDING, WrapUpUiModel.FakeEmpty)

@Preview(name = "SealedCapsule", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpSealedCapsulePreview() = WrapUpPagePreview(WrapUpPage.TIME_CAPSULE, WrapUpUiModel.FakeSealed)

@Composable
private fun WrapUpPagePreview(page: WrapUpPage, data: WrapUpUiModel = WrapUpUiModel.Fake) {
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
