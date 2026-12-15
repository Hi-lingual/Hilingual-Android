package com.hilingual.data.diary.model

sealed interface DiaryFeedbackCreateResult {
    data class Success(val data: DiaryFeedbackCreateModel) : DiaryFeedbackCreateResult

    data class Failure(val reason: DiaryFeedbackFailureReason) : DiaryFeedbackCreateResult
}
