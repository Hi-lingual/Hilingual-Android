package com.hilingual.data.wrapup.dto.response

import com.hilingual.data.wrapup.model.WrapUpDiaryModel
import com.hilingual.data.wrapup.model.WrapUpDiaryType
import com.hilingual.data.wrapup.model.WrapUpModel
import com.hilingual.data.wrapup.model.WrapUpNumbersModel
import com.hilingual.data.wrapup.model.WrapUpTimeCapsuleModel
import com.hilingual.data.wrapup.model.WrapUpTimeType
import com.hilingual.data.wrapup.model.WrapUpWritingTimeModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeParseException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WrapUpResponseDto(
    @SerialName("nickname") val nickname: String,
    @SerialName("diaryType") val diaryType: String,
    @SerialName("numbers") val numbers: WrapUpNumbersDto,
    @SerialName("writingTime") val writingTime: WrapUpWritingTimeDto? = null,
    @SerialName("firstDiary") val firstDiary: WrapUpDiaryDto? = null,
    @SerialName("longestDiary") val longestDiary: WrapUpDiaryDto? = null,
    @SerialName("timeCapsule") val timeCapsule: WrapUpTimeCapsuleDto,
)

@Serializable
data class WrapUpNumbersDto(
    @SerialName("entries") val entries: Long,
    @SerialName("letters") val letters: Long,
    @SerialName("longestStreak") val longestStreak: Int,
    @SerialName("vocab") val vocab: Long,
)

@Serializable
data class WrapUpWritingTimeDto(
    @SerialName("timeType") val timeType: String,
    @SerialName("averageTime") val averageTime: String,
    @SerialName("latestDiary") val latestDiary: WrapUpDiaryDto? = null,
)

@Serializable
data class WrapUpDiaryDto(
    @SerialName("diaryId") val diaryId: Long,
    @SerialName("writtenDate") val writtenDate: String,
    @SerialName("originalText") val originalText: String,
    @SerialName("imageUrl") val imageUrl: String?,
    @SerialName("savedTime") val savedTime: String? = null,
)

@Serializable
data class WrapUpTimeCapsuleDto(
    @SerialName("isSealed") val isSealed: Boolean,
    @SerialName("sealedAt") val sealedAt: String? = null,
)

fun WrapUpResponseDto.toModel(year: Int) = WrapUpModel(
    year = year,
    nickname = nickname,
    diaryType = WrapUpDiaryType.entries.firstOrNull { it.name == diaryType } ?: WrapUpDiaryType.UNKNOWN,
    numbers = WrapUpNumbersModel(
        entries = numbers.entries,
        letters = numbers.letters,
        longestStreak = numbers.longestStreak,
        vocab = numbers.vocab,
    ),
    writingTime = writingTime?.toModel(),
    firstDiary = firstDiary?.toModel(),
    longestDiary = longestDiary?.toModel(),
    timeCapsule = WrapUpTimeCapsuleModel(
        isSealed = timeCapsule.isSealed,
        sealedAt = timeCapsule.sealedAt?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() },
    ),
)

private fun WrapUpWritingTimeDto.toModel(): WrapUpWritingTimeModel? {
    val type = WrapUpTimeType.entries.firstOrNull { it.name == timeType } ?: return null
    val average = runCatching { LocalTime.parse(averageTime) }.getOrNull() ?: return null
    val latest = latestDiary ?: return null
    val savedTime = latest.savedTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: return null
    val diary = latest.toModel() ?: return null
    return WrapUpWritingTimeModel(timeType = type, averageTime = average, latestDiary = diary, savedTime = savedTime)
}

private fun WrapUpDiaryDto.toModel(): WrapUpDiaryModel? {
    val date = try {
        LocalDate.parse(writtenDate)
    } catch (_: DateTimeParseException) {
        return null
    }
    return WrapUpDiaryModel(id = diaryId, date = date, originalText = originalText, imageUrl = imageUrl)
}
