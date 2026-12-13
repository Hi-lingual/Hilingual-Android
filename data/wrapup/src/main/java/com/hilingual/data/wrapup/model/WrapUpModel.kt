package com.hilingual.data.wrapup.model

import java.time.LocalDate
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
) {
    companion object {
        val Fake: WrapUpModel = fake()

        val FakeEmpty: WrapUpModel = Fake.copy(
            diaryType = WrapUpDiaryType.FRESH_START,
            numbers = WrapUpNumbersModel(entries = 0, letters = 0, longestStreak = 0, vocab = 0),
            writingTime = null,
            firstDiary = null,
            longestDiary = null,
        )

        val FakeSealed: WrapUpModel = Fake.copy(
            timeCapsule = WrapUpTimeCapsuleModel(isSealed = true, sealedAt = LocalDateTime.of(2026, 12, 20, 21, 30)),
        )

        fun fake(year: Int = 2026): WrapUpModel {
            val firstDiary = WrapUpDiaryModel(
                id = 1L,
                date = LocalDate.of(year, 8, 21),
                originalText = "Today I started writing my diary in English. " +
                    "I was a little nervous, but I wanted to remember this day. " +
                    "Small steps count, and I am proud of taking my first step.",
                imageUrl = null,
            )
            val longestDiary = firstDiary.copy(
                id = 2L,
                date = LocalDate.of(year, 11, 21),
                originalText = List(8) {
                    "Today I looked back on the moments that made this year special. " +
                        "Writing helped me notice the small things and express myself with confidence."
                }.joinToString("\n\n"),
            )
            return WrapUpModel(
                year = year,
                nickname = "하링이",
                diaryType = WrapUpDiaryType.ON_A_ROLL,
                numbers = WrapUpNumbersModel(entries = 36, letters = 3600, longestStreak = 12, vocab = 36),
                writingTime = WrapUpWritingTimeModel(
                    timeType = WrapUpTimeType.EARLY_BIRD,
                    averageTime = LocalTime.of(8, 24),
                    latestDiary = longestDiary.copy(savedTime = LocalTime.of(2, 17)),
                ),
                firstDiary = firstDiary,
                longestDiary = longestDiary,
                timeCapsule = WrapUpTimeCapsuleModel(isSealed = false, sealedAt = null),
            )
        }
    }
}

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
