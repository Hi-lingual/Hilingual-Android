package com.hilingual.presentation.wrapup

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@SdkSuppress(maxSdkVersion = 36)
class WrapUpScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun capturesEveryPageAndChecksStoryBoundaries() {
        val state = WrapUpState()
        val data = mutableStateOf(WrapUpUiModel.Fake)
        rule.setContent {
            HilingualTheme {
                CompositionLocalProvider(LocalWrapUpMotionEnabled provides false) {
                    WrapUpScreen(
                        data = data.value,
                        capsule = TimeCapsuleUiState(),
                        state = state,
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
        capture("cover")
        rule.onNodeWithText("시작하기").performClick()
        rule.onNodeWithText("On a Roll").assertIsDisplayed()
        rule.runOnIdle { state.movePrevious(data.value.entries) }
        rule.runOnIdle { assertEquals(WrapUpPage.LEVEL, state.page) }
        for (page in WrapUpPage.storyPages(data.value.entries)) {
            rule.runOnIdle { state.page = page }
            capture(page.name.lowercase())
        }
        rule.runOnIdle { state.page = WrapUpPage.TIME_CAPSULE }
        rule.onNodeWithText("타임캡슐 쓰러가기").performClick()
        rule.onNodeWithText("To. 2027 하링이").assertIsDisplayed()
        capture("capsule_write")
        rule.runOnIdle {
            state.isWritingCapsule = false
            data.value = data.value.copy(
                numbers = data.value.numbers.copy(entries = 0),
                writingTime = null,
                firstDiary = null,
                longestDiary = null,
            )
            state.page = WrapUpPage.ENDING
        }
        rule.onNodeWithText("첫 일기 쓰러가기").assertIsDisplayed()
        capture("empty_ending")
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        val directory = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "wrapup_screenshots")
        directory.mkdirs()
        File(directory, "$name.png").outputStream().use {
            rule.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
