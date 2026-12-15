/*
 * Copyright 2025 The Hilingual Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hilingual.presentation.diarywrite

internal sealed interface DiaryFeedbackUiState {
    data object Empty : DiaryFeedbackUiState
    data object Loading : DiaryFeedbackUiState
    data class Success(val diaryId: Long) : DiaryFeedbackUiState
    data class Failure(val reason: DiaryFeedbackFailureType) : DiaryFeedbackUiState
}

internal enum class DiaryFeedbackFailureType(val description: String) {
    TEXT_TOO_LONG("문장 길이를 줄여서 다시 시도해 주세요."),
    SPECIAL_CHARACTER("특수문자를 삭제한 후 다시 시도해 주세요."),
    RETRY_REQUEST("오류가 반복될 경우 고객센터로 문의해 주세요."),
}
