package com.hilingual.presentation.wrapup

import androidx.lifecycle.SavedStateHandle
import com.hilingual.core.common.util.UiState
import com.hilingual.data.config.model.AppVersionInfo
import com.hilingual.data.config.model.WrapUpConfigModel
import com.hilingual.data.config.repository.ConfigRepository
import com.hilingual.data.wrapup.model.WrapUpDiaryType
import com.hilingual.data.wrapup.model.WrapUpModel
import com.hilingual.data.wrapup.model.WrapUpNumbersModel
import com.hilingual.data.wrapup.model.WrapUpTimeCapsuleModel
import com.hilingual.data.wrapup.repository.WrapUpRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WrapUpViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `봉인 요청 중 중복 클릭과 입력 변경을 막는다`() = runTest(dispatcher) {
        val repository = FakeWrapUpRepository()
        val viewModel = WrapUpViewModel(repository, SavedStateHandle(), FakeConfigRepository())
        runCurrent()
        assertTrue(viewModel.updateCapsuleText("Remember this year"))
        viewModel.sealTimeCapsule()
        viewModel.sealTimeCapsule()
        runCurrent()
        assertEquals(1, repository.sealCalls)
        assertTrue(viewModel.capsuleState.value.isSaving)
        assertFalse(viewModel.updateCapsuleText("Changed while saving"))
        repository.sealResult.complete(Result.success(Unit))
        advanceUntilIdle()
        assertTrue((viewModel.uiState.value as UiState.Success).data.timeCapsule.isSealed)
        viewModel.sealTimeCapsule()
        runCurrent()
        assertEquals(1, repository.sealCalls)
    }

    @Test
    fun `봉인 실패 시 입력을 유지하고 다시 저장할 수 있다`() = runTest(dispatcher) {
        val repository = FakeWrapUpRepository()
        val viewModel = WrapUpViewModel(repository, SavedStateHandle(), FakeConfigRepository())
        runCurrent()
        viewModel.updateCapsuleText("Keep my draft")
        viewModel.sealTimeCapsule()
        runCurrent()
        repository.sealResult.complete(Result.failure(IllegalStateException("Network failure")))
        advanceUntilIdle()
        assertEquals("Keep my draft", viewModel.capsuleState.value.text)
        assertFalse(viewModel.capsuleState.value.isSaving)
        repository.sealResult = CompletableDeferred(Result.success(Unit))
        viewModel.sealTimeCapsule()
        advanceUntilIdle()
        assertEquals(2, repository.sealCalls)
        assertTrue((viewModel.uiState.value as UiState.Success).data.timeCapsule.isSealed)
    }

    @Test
    fun `300자 경계와 공백 입력을 검증한다`() = runTest(dispatcher) {
        val repository = FakeWrapUpRepository()
        val viewModel = WrapUpViewModel(repository, SavedStateHandle(), FakeConfigRepository())
        runCurrent()
        assertTrue(viewModel.updateCapsuleText("a".repeat(300)))
        assertFalse(viewModel.updateCapsuleText("a".repeat(301)))
        assertEquals(300, viewModel.capsuleState.value.text.length)
        viewModel.updateCapsuleText("   ")
        viewModel.sealTimeCapsule()
        runCurrent()
        assertEquals(0, repository.sealCalls)
        assertFalse(viewModel.capsuleState.value.canSeal)
    }

    @Test
    fun `빈 기록 사용자는 통계와 일기 페이지를 건너뛴다`() {
        assertEquals(
            listOf(WrapUpPage.LEVEL, WrapUpPage.TIME_CAPSULE, WrapUpPage.ENDING),
            WrapUpPage.storyPages(0L),
        )
        val state = WrapUpState(page = WrapUpPage.LEVEL)
        state.movePrevious(0L)
        assertEquals(WrapUpPage.LEVEL, state.page)
    }
}

private class FakeConfigRepository : ConfigRepository {
    override suspend fun getAppVersionInfo(): Result<AppVersionInfo> = Result.failure(UnsupportedOperationException())
    override fun observeWrapUpConfig() = flowOf(WrapUpConfigModel(isEnabled = true))
}

private class FakeWrapUpRepository : WrapUpRepository {
    var sealCalls = 0
    var sealResult = CompletableDeferred<Result<Unit>>()

    override suspend fun getWrapUp(year: Int): Result<WrapUpModel> = Result.success(
        WrapUpModel(
            year = year,
            nickname = "테스트",
            diaryType = WrapUpDiaryType.ON_A_ROLL,
            numbers = WrapUpNumbersModel(entries = 36, letters = 3600, longestStreak = 12, vocab = 36),
            writingTime = null,
            firstDiary = null,
            longestDiary = null,
            timeCapsule = WrapUpTimeCapsuleModel(isSealed = false, sealedAt = null),
        ),
    )

    override suspend fun sealTimeCapsule(year: Int, content: String): Result<Unit> {
        sealCalls++
        return sealResult.await()
    }
}
