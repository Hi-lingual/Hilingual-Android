package com.hilingual.presentation.wrapup.model

import androidx.compose.runtime.Immutable
import com.hilingual.data.wrapup.model.WrapUpModel
import java.time.LocalDateTime
import java.time.LocalTime
import com.hilingual.data.wrapup.model.WrapUpDiaryType as DataWrapUpDiaryType
import com.hilingual.data.wrapup.model.WrapUpTimeType as DataWrapUpTimeType

@Immutable
internal data class WrapUpUiModel(
    val year: Int,
    val nickname: String,
    val diaryType: WrapUpDiaryType,
    val numbers: WrapUpNumbersUiModel,
    val writingTime: WrapUpWritingTimeUiModel?,
    val firstDiary: WrapUpDiaryUiModel?,
    val longestDiary: WrapUpDiaryUiModel?,
    val timeCapsule: WrapUpTimeCapsuleUiModel,
) {
    companion object {
        val Fake: WrapUpUiModel = createWrapUpSampleData()
        val FakeEmpty: WrapUpUiModel = Fake.copy(
            diaryType = WrapUpDiaryType.FRESH_START,
            numbers = WrapUpNumbersUiModel(entries = 0, letters = 0, longestStreak = 0, vocab = 0),
            writingTime = null,
            firstDiary = null,
            longestDiary = null,
        )
        val FakeSealed: WrapUpUiModel = Fake.copy(
            timeCapsule = WrapUpTimeCapsuleUiModel(isSealed = true, sealedAt = LocalDateTime.of(2026, 12, 20, 21, 30)),
        )
    }
}

@Immutable
internal data class WrapUpNumbersUiModel(
    val entries: Long,
    val letters: Long,
    val longestStreak: Int,
    val vocab: Long,
)

@Immutable
internal data class WrapUpWritingTimeUiModel(
    val timeType: WrapUpTimeType,
    val averageTime: LocalTime,
    val latestDiary: WrapUpDiaryUiModel,
    val savedTime: LocalTime,
)

@Immutable
internal data class WrapUpTimeCapsuleUiModel(
    val isSealed: Boolean,
    val sealedAt: LocalDateTime?,
)

internal fun WrapUpModel.toUiModel() = WrapUpUiModel(
    year = year,
    nickname = nickname,
    diaryType = diaryType.toUiModel(),
    numbers = WrapUpNumbersUiModel(
        entries = numbers.entries,
        letters = numbers.letters,
        longestStreak = numbers.longestStreak,
        vocab = numbers.vocab,
    ),
    writingTime = writingTime?.let {
        WrapUpWritingTimeUiModel(
            timeType = it.timeType.toUiModel(),
            averageTime = it.averageTime,
            latestDiary = it.latestDiary.toUiModel(),
            savedTime = it.savedTime,
        )
    },
    firstDiary = firstDiary?.toUiModel(),
    longestDiary = longestDiary?.toUiModel(),
    timeCapsule = WrapUpTimeCapsuleUiModel(
        isSealed = timeCapsule.isSealed,
        sealedAt = timeCapsule.sealedAt,
    ),
)

private fun DataWrapUpDiaryType.toUiModel(): WrapUpDiaryType = when (this) {
    DataWrapUpDiaryType.UNKNOWN -> WrapUpDiaryType.UNKNOWN
    DataWrapUpDiaryType.FRESH_START -> WrapUpDiaryType.FRESH_START
    DataWrapUpDiaryType.JUST_VIBING -> WrapUpDiaryType.JUST_VIBING
    DataWrapUpDiaryType.ON_A_ROLL -> WrapUpDiaryType.ON_A_ROLL
    DataWrapUpDiaryType.LOCKED_IN -> WrapUpDiaryType.LOCKED_IN
    DataWrapUpDiaryType.BUILT_DIFFERENT -> WrapUpDiaryType.BUILT_DIFFERENT
}

private fun DataWrapUpTimeType.toUiModel(): WrapUpTimeType = when (this) {
    DataWrapUpTimeType.EARLY_BIRD -> WrapUpTimeType.EARLY_BIRD
    DataWrapUpTimeType.DAYDREAMER -> WrapUpTimeType.DAYDREAMER
    DataWrapUpTimeType.GOLDEN_HOUR -> WrapUpTimeType.GOLDEN_HOUR
    DataWrapUpTimeType.NIGHT_OWL -> WrapUpTimeType.NIGHT_OWL
}
