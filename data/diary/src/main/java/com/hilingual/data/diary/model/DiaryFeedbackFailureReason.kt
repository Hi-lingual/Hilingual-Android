package com.hilingual.data.diary.model

enum class DiaryFeedbackFailureReason(val code: Int) {
    TEXT_TOO_LONG(50012),
    SPECIAL_CHARACTER(50013),
    ;

    companion object {
        internal fun fromCode(code: Int): DiaryFeedbackFailureReason? = entries.find { it.code == code }
    }
}
