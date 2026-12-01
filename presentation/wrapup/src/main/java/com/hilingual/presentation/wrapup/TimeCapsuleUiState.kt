package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Immutable

@Immutable
internal data class TimeCapsuleUiState(val text: String = "", val isSaving: Boolean = false) {
    val canSeal: Boolean get() = text.isNotBlank() && text.length <= 300 && !isSaving
}
