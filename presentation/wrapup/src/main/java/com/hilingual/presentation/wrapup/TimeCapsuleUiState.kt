package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Immutable

internal const val TIME_CAPSULE_MAX_LENGTH = 300

@Immutable
internal data class TimeCapsuleUiState(val text: String = "", val isSaving: Boolean = false) {
    val canSeal: Boolean get() = text.isNotBlank() && text.timeCapsuleLength <= TIME_CAPSULE_MAX_LENGTH && !isSaving
}

internal val String.timeCapsuleLength: Int get() = codePointCount(0, length)
