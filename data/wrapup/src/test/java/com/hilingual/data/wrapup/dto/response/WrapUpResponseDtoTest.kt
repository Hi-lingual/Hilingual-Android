package com.hilingual.data.wrapup.dto.response

import com.hilingual.data.wrapup.model.WrapUpDiaryType
import com.hilingual.data.wrapup.model.WrapUpTimeType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WrapUpResponseDtoTest {
    @Test
    fun `조회 응답을 서버 모델 구조로 변환한다`() {
        val model = responseDto().toModel(year = 2026)

        assertEquals(2026, model.year)
        assertEquals(WrapUpDiaryType.ON_A_ROLL, model.diaryType)
        assertEquals(42L, model.numbers.entries)
        assertEquals(18_234L, model.numbers.letters)
        assertEquals(WrapUpTimeType.NIGHT_OWL, model.writingTime?.timeType)
        assertEquals(LocalTime.of(22, 10), model.writingTime?.averageTime)
        assertEquals(LocalTime.of(3, 42), model.writingTime?.latestDiary?.savedTime)
        assertEquals(LocalDate.of(2026, 1, 2), model.firstDiary?.date)
        assertEquals(LocalDateTime.of(2026, 12, 20, 21, 30), model.timeCapsule.sealedAt)
    }

    @Test
    fun `일기가 없으면 작성 시간과 대표 일기가 null이다`() {
        val dto = responseDto().copy(
            diaryType = "FRESH_START",
            numbers = WrapUpNumbersDto(entries = 0, letters = 0, longestStreak = 0, vocab = 0),
            writingTime = null,
            firstDiary = null,
            longestDiary = null,
            timeCapsule = WrapUpTimeCapsuleDto(isSealed = false, sealedAt = null),
        )

        val model = dto.toModel(year = 2026)

        assertNull(model.writingTime)
        assertNull(model.firstDiary)
        assertNull(model.longestDiary)
        assertNull(model.timeCapsule.sealedAt)
    }

    private fun responseDto() = WrapUpResponseDto(
        nickname = "하이링",
        diaryType = "ON_A_ROLL",
        numbers = WrapUpNumbersDto(entries = 42, letters = 18_234, longestStreak = 12, vocab = 57),
        writingTime = WrapUpWritingTimeDto(
            timeType = "NIGHT_OWL",
            averageTime = "22:10",
            latestDiary = WrapUpDiaryDto(
                diaryId = 1234,
                writtenDate = "2026-08-14",
                originalText = "Today I ...",
                imageUrl = "https://example.com/image.png",
                savedTime = "03:42",
            ),
        ),
        firstDiary = WrapUpDiaryDto(1001, "2026-01-02", "First", null),
        longestDiary = WrapUpDiaryDto(1102, "2026-05-20", "Longest", null),
        timeCapsule = WrapUpTimeCapsuleDto(isSealed = true, sealedAt = "2026-12-20T21:30:00"),
    )
}
