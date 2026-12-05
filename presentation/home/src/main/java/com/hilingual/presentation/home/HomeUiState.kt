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
package com.hilingual.presentation.home

import androidx.compose.runtime.Immutable
import com.hilingual.data.calendar.model.CalendarStatus
import com.hilingual.presentation.home.model.DateUiModel
import com.hilingual.presentation.home.model.DiaryThumbnailUiModel
import com.hilingual.presentation.home.model.TodayTopicUiModel
import com.hilingual.presentation.home.model.UserProfileUiModel
import com.hilingual.presentation.home.type.DiaryCardState
import java.time.LocalDate
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class HomeUiState(
    val header: HomeHeaderUiState = HomeHeaderUiState(),
    val calendar: HomeCalendarUiState = HomeCalendarUiState(),
    val diaryContent: HomeDiaryUiState = HomeDiaryUiState(),
) {
    companion object {
        val Fake = HomeUiState(
            header = HomeHeaderUiState(
                userProfile = UserProfileUiModel(
                    nickname = "포도",
                    profileImg = "",
                    totalDiaries = 12,
                    streak = 5,
                    isNewAlarm = true,
                ),
            ),
            calendar = HomeCalendarUiState(
                selectedDate = LocalDate.now(),
                dates = persistentListOf(
                    DateUiModel(date = LocalDate.of(2025, 9, 1)),
                    DateUiModel(date = LocalDate.of(2025, 9, 5)),
                    DateUiModel(date = LocalDate.of(2025, 9, 12)),
                    DateUiModel(date = LocalDate.of(2025, 9, 23)),
                ),
            ),
            diaryContent = HomeDiaryUiState(
                diaryThumbnail = DiaryThumbnailUiModel(
                    diaryId = 1L,
                    imageUrl = null,
                    originalText = "오늘 날씨가 정말 좋았다. 그래서 산책을 나갔다.",
                    isPublished = false,
                ),
                todayTopic = TodayTopicUiModel(
                    topicKo = "가장 좋아하는 계절은 무엇인가요?",
                    topicEn = "What is your favorite season?",
                    remainingTime = -1,
                ),
                cardState = DiaryCardState.WRITABLE,
            ),
        )
    }
}

@Immutable
data class HomeHeaderUiState(
    val userProfile: UserProfileUiModel = UserProfileUiModel(),
)

@Immutable
data class HomeCalendarUiState(
    val dates: ImmutableList<DateUiModel> = persistentListOf(),
    val selectedDate: LocalDate = LocalDate.now(),
) {
    fun selectDate(date: LocalDate): HomeCalendarUiState = copy(selectedDate = date)
}

@Immutable
data class HomeDiaryUiState(
    val isDiaryTempExist: Boolean = false,
    val diaryThumbnail: DiaryThumbnailUiModel? = null,
    val todayTopic: TodayTopicUiModel? = null,
    val cardState: DiaryCardState = DiaryCardState.WRITABLE,
) {
    fun update(
        selectedDate: LocalDate,
        today: LocalDate,
        dates: List<DateUiModel>,
        recoveryTickets: Int,
        fetchedThumbnail: DiaryThumbnailUiModel? = null,
        fetchedTopic: TodayTopicUiModel? = null,
        isTempExist: Boolean = this.isDiaryTempExist,
    ): HomeDiaryUiState {
        // Use Rich Model Logic
        val selectedDateModel = DateUiModel(selectedDate)

        val matchedDate = dates.find { it.date == selectedDate }
        if (matchedDate != null) {
            return if (matchedDate.status == CalendarStatus.UNLOCKED) {
                copy(
                    cardState = DiaryCardState.UNLOCKED,
                    diaryThumbnail = null,
                    todayTopic = fetchedTopic,
                    isDiaryTempExist = isTempExist,
                )
            } else {
                copy(
                    cardState = DiaryCardState.WRITTEN,
                    diaryThumbnail = fetchedThumbnail,
                    todayTopic = null,
                    isDiaryTempExist = isTempExist,
                )
            }
        }

        if (selectedDateModel.isFuture(today)) {
            return copy(
                cardState = DiaryCardState.FUTURE,
                diaryThumbnail = null,
                todayTopic = null,
                isDiaryTempExist = isTempExist,
            )
        }

        // remainingTime == -1: 서버가 내려주는 "삭제한 날짜" 표식
        val isDeletedDate = fetchedTopic?.remainingTime == -1
        if (selectedDateModel.isWritable(today) && !isDeletedDate) {
            return copy(
                cardState = DiaryCardState.WRITABLE,
                diaryThumbnail = null,
                todayTopic = fetchedTopic,
                isDiaryTempExist = isTempExist,
            )
        }

        // 과거 날짜 + 삭제한 오늘/어제 → 기록 살리기
        return copy(
            cardState = if (recoveryTickets > 0) {
                DiaryCardState.RECOVERABLE
            } else {
                DiaryCardState.RECOVERY_EXHAUSTED
            },
            diaryThumbnail = null,
            todayTopic = null,
            isDiaryTempExist = isTempExist,
        )
    }
}
