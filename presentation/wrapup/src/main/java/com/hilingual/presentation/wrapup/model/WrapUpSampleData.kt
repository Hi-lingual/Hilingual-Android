package com.hilingual.presentation.wrapup.model

import java.time.LocalDate
import java.time.LocalTime

internal fun createWrapUpSampleData(): WrapUpUiModel {
    val firstDiary = WrapUpDiaryUiModel(
        id = 1L,
        date = LocalDate.of(2026, 8, 21),
        originalText = "Today I started writing my diary in English. " +
            "I was a little nervous, but I wanted to remember this day. " +
            "Small steps count, and I am proud of taking my first step.",
        imageUrl = null,
        savedTime = null,
    )
    val longestDiary = firstDiary.copy(
        id = 2L,
        date = LocalDate.of(2026, 11, 21),
        originalText = List(8) {
            "Today I looked back on the moments that made this year special. " +
                "Writing helped me notice the small things and express myself with confidence."
        }.joinToString("\n\n"),
    )
    return WrapUpUiModel(
        year = 2026,
        nickname = "하링이",
        diaryType = WrapUpLevel.ON_A_ROLL,
        numbers = WrapUpNumbersUiModel(entries = 36, letters = 3600, longestStreak = 12, vocab = 36),
        writingTime = WrapUpWritingTimeUiModel(
            timeType = WrapUpTimeType.EARLY_BIRD,
            averageTime = LocalTime.of(8, 24),
            latestDiary = longestDiary.copy(savedTime = LocalTime.of(2, 17)),
        ),
        firstDiary = firstDiary,
        longestDiary = longestDiary,
        timeCapsule = WrapUpTimeCapsuleUiModel(isSealed = false, sealedAt = null),
    )
}
