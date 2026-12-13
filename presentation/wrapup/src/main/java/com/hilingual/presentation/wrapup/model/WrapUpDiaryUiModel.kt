package com.hilingual.presentation.wrapup.model

import androidx.compose.runtime.Immutable
import com.hilingual.data.wrapup.model.WrapUpDiaryModel
import java.time.LocalDate
import java.time.LocalTime

@Immutable
internal data class WrapUpDiaryUiModel(
    val id: Long,
    val date: LocalDate,
    val originalText: String,
    val imageUrl: String?,
    val savedTime: LocalTime?,
)

internal fun WrapUpDiaryModel.toUiModel() = WrapUpDiaryUiModel(id, date, originalText, imageUrl, savedTime)
