package com.hilingual.data.wrapup.model

import java.time.LocalDate
import java.time.LocalTime

data class WrapUpModel(
    val year: Int,
    val nickname: String,
    val flow: String,
    val entries: Int,
    val letters: Int,
    val longestStreak: Int,
    val vocab: Int,
    val topPercent: Int?,
    val hourlyCounts: List<Int>,
    val averageTime: LocalTime,
    val latestTime: LocalTime,
    val latestDiary: WrapUpDiaryModel?,
    val firstDiary: WrapUpDiaryModel?,
    val longestDiary: WrapUpDiaryModel?,
    val isTimeCapsuleSealed: Boolean,
) {
    companion object {
        val Fake: WrapUpModel = fake()

        val FakeEmpty: WrapUpModel = Fake.copy(
            entries = 0,
            letters = 0,
            longestStreak = 0,
            vocab = 0,
            topPercent = null,
            hourlyCounts = List(24) { 0 },
            averageTime = LocalTime.MIDNIGHT,
            latestTime = LocalTime.MIDNIGHT,
            latestDiary = null,
            firstDiary = null,
            longestDiary = null,
        )
        val FakeSealed: WrapUpModel = Fake.copy(isTimeCapsuleSealed = true)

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
                flow = "A",
                entries = 36,
                letters = 3600,
                longestStreak = 12,
                vocab = 36,
                topPercent = 20,
                hourlyCounts = listOf(0, 0, 1, 0, 0, 0, 1, 2, 7, 2, 0, 0, 1, 0, 0, 0, 1, 0, 1, 2, 5, 4, 5, 4),
                averageTime = LocalTime.of(8, 24),
                latestTime = LocalTime.of(2, 17),
                latestDiary = longestDiary,
                firstDiary = firstDiary,
                longestDiary = longestDiary,
                isTimeCapsuleSealed = false,
            )
        }
    }
}
