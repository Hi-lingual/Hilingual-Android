package com.hilingual.data.diary.model

sealed interface DiaryFeedbackCreateResult {
    data class Success(val data: DiaryFeedbackCreateModel) : DiaryFeedbackCreateResult

    data class Failure(val status: DiaryFeedbackCreateStatus) : DiaryFeedbackCreateResult
}

enum class DiaryFeedbackCreateStatus(val code: Int) {
    UNKNOWN(-1),
    SUCCESS(20000),
    TEXT_TOO_LONG(50012),
    SPECIAL_CHARACTER(50013),
    ;

    companion object {
        fun getOrError(code: Int): DiaryFeedbackCreateStatus = entries.find { it.code == code } ?: UNKNOWN
    }
}
