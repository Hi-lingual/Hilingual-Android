package com.hilingual.presentation.wrapup.model

import androidx.compose.runtime.Immutable
import com.hilingual.data.wrapup.model.WrapUpModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Immutable
internal data class WrapUpUiModel(
    val year: Int,
    val nickname: String,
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
    val level: WrapUpLevel get() = WrapUpLevel.fromEntries(entries)
    val timeType: WrapUpTimeType get() = WrapUpTimeType.fromHour(averageTime.hour)
}

internal fun WrapUpModel.toUiModel() = WrapUpUiModel(
    year = year,
    nickname = nickname,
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
