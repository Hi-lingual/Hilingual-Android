package com.hilingual.data.wrapup.model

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
)
