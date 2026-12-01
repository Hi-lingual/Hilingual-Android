package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.wrapup.model.WrapUpUiModel

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpPreview() {
    HilingualTheme {
        WrapUpScreen(
            data = WrapUpUiModel.Fake,
            capsule = TimeCapsuleUiState(),
            state = rememberWrapUpState(),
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
