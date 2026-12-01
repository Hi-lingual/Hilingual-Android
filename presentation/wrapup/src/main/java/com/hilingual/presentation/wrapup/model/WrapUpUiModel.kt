package com.hilingual.presentation.wrapup.model

import androidx.compose.runtime.Immutable
import com.hilingual.data.wrapup.model.WrapUpModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Immutable
internal data class WrapUpUiModel(
    val year: Int,
    val nickname: String,
    val flow: String,
    val entries: Int,
    val letters: Int,
    val longestStreak: Int,
    val vocab: Int,
    val topPercent: Int?,
    val hourlyCounts: ImmutableList<Int>,
    val averageTime: java.time.LocalTime,
    val latestTime: java.time.LocalTime,
    val latestDiary: WrapUpDiaryUiModel?,
    val firstDiary: WrapUpDiaryUiModel?,
    val longestDiary: WrapUpDiaryUiModel?,
    val isTimeCapsuleSealed: Boolean,
) {
    companion object {
        val Fake = WrapUpUiModel(
            year = 2026,
            nickname = "하링이",
            flow = "A",
            entries = 36,
            letters = 3600,
            longestStreak = 12,
            vocab = 36,
            topPercent = 20,
            hourlyCounts = kotlinx.collections.immutable.persistentListOf(
                4, 2, 1, 0, 0, 1, 2, 5, 8, 4, 1, 0, 2, 1, 0, 2, 3, 1, 2, 5, 9, 7, 6, 4,
            ),
            averageTime = java.time.LocalTime.of(8, 24),
            latestTime = java.time.LocalTime.of(2, 17),
            latestDiary = WrapUpDiaryUiModel(
                2L,
                java.time.LocalDate.of(2026, 11, 21),
                "Today I remembered the small moments.",
                null,
            ),
            firstDiary = WrapUpDiaryUiModel(
                1L,
                java.time.LocalDate.of(2026, 8, 21),
                "Today I started writing my diary in English.",
                null,
            ),
            longestDiary = WrapUpDiaryUiModel(
                2L,
                java.time.LocalDate.of(2026, 11, 21),
                "Today I looked back on the moments that made this year special. ".repeat(12),
                null,
            ),
            isTimeCapsuleSealed = false,
        )
    }

    val level: WrapUpLevel get() = WrapUpLevel.fromEntries(entries)
    val timeType: WrapUpTimeType get() = WrapUpTimeType.fromHour(averageTime.hour)
}

internal fun WrapUpModel.toUiModel() = WrapUpUiModel(
    year = year,
    nickname = nickname,
    flow = flow,
    entries = entries,
    letters = letters,
    longestStreak = longestStreak,
    vocab = vocab,
    topPercent = topPercent,
    hourlyCounts = hourlyCounts.toImmutableList(),
    averageTime = averageTime,
    latestTime = latestTime,
    latestDiary = latestDiary?.toUiModel(),
    firstDiary = firstDiary?.toUiModel(),
    longestDiary = longestDiary?.toUiModel(),
    isTimeCapsuleSealed = isTimeCapsuleSealed,
)
