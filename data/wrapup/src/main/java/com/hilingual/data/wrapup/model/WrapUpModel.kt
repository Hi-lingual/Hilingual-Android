package com.hilingual.data.wrapup.model

import java.time.LocalDateTime
import java.time.LocalTime

data class WrapUpModel(
    val year: Int,
    val nickname: String,
    val diaryType: WrapUpDiaryType,
    val numbers: WrapUpNumbersModel,
    val writingTime: WrapUpWritingTimeModel?,
    val firstDiary: WrapUpDiaryModel?,
    val longestDiary: WrapUpDiaryModel?,
    val timeCapsule: WrapUpTimeCapsuleModel,
)

enum class WrapUpDiaryType {
    FRESH_START,
    JUST_VIBING,
    ON_A_ROLL,
    LOCKED_IN,
    BUILT_DIFFERENT,
}

data class WrapUpNumbersModel(
    val entries: Long,
    val letters: Long,
    val longestStreak: Int,
    val vocab: Long,
)

data class WrapUpWritingTimeModel(
    val timeType: WrapUpTimeType,
    val averageTime: LocalTime,
    val latestDiary: WrapUpDiaryModel,
    val savedTime: LocalTime,
)

enum class WrapUpTimeType {
    EARLY_BIRD,
    DAYDREAMER,
    GOLDEN_HOUR,
    NIGHT_OWL,
}

data class WrapUpTimeCapsuleModel(
    val isSealed: Boolean,
    val sealedAt: LocalDateTime?,
)
