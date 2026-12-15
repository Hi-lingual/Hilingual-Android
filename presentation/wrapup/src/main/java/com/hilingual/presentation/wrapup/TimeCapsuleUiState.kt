package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Immutable

internal const val TIME_CAPSULE_MAX_LENGTH = 300

@Immutable
internal data class TimeCapsuleUiState(val text: String = "", val isSaving: Boolean = false) {
    val canSeal: Boolean get() = text.isNotBlank() && text.length <= TIME_CAPSULE_MAX_LENGTH && !isSaving
}

internal fun limitTimeCapsuleText(currentText: String, proposedText: String): String {
    if (proposedText.length <= TIME_CAPSULE_MAX_LENGTH) return proposedText

    val prefix = currentText.commonPrefixWith(proposedText)
    val maxSuffixLength = currentText.length - prefix.length
    val suffix = currentText.takeLast(maxSuffixLength).commonSuffixWith(proposedText.takeLast(maxSuffixLength))
    val end = TIME_CAPSULE_MAX_LENGTH - suffix.length
    val safeEnd = if (end > prefix.length && proposedText[end - 1].isHighSurrogate()) end - 1 else end
    return proposedText.take(safeEnd) + suffix
}
