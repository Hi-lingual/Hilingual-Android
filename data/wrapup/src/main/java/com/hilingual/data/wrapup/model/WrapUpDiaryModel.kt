package com.hilingual.data.wrapup.model

import java.time.LocalDate
import java.time.LocalTime

data class WrapUpDiaryModel(
    val id: Long,
    val date: LocalDate,
    val originalText: String,
    val imageUrl: String?,
    val savedTime: LocalTime? = null,
)
