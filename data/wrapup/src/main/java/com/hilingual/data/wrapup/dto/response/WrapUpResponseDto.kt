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
import timber.log.Timber

@Serializable
data class WrapUpResponseDto(
    @SerialName("nickname") val nickname: String,
    @SerialName("diaryType") val diaryType: String,
    @SerialName("numbers") val numbers: WrapUpNumbersDto,
    @SerialName("writingTime") val writingTime: WrapUpWritingTimeDto?,
    @SerialName("firstDiary") val firstDiary: WrapUpDiaryDto?,
    @SerialName("longestDiary") val longestDiary: WrapUpDiaryDto?,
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
    @SerialName("latestDiary") val latestDiary: WrapUpLatestDiaryDto,
)

@Serializable
data class WrapUpDiaryDto(
    @SerialName("diaryId") val diaryId: Long,
    @SerialName("writtenDate") val writtenDate: String,
    @SerialName("originalText") val originalText: String,
    @SerialName("imageUrl") val imageUrl: String?,
)

@Serializable
data class WrapUpLatestDiaryDto(
    @SerialName("diaryId") val diaryId: Long,
    @SerialName("writtenDate") val writtenDate: String,
    @SerialName("originalText") val originalText: String,
    @SerialName("imageUrl") val imageUrl: String?,
    @SerialName("savedTime") val savedTime: String,
)

@Serializable
data class WrapUpTimeCapsuleDto(
    @SerialName("isSealed") val isSealed: Boolean,
    @SerialName("sealedAt") val sealedAt: String?,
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
    firstDiary = firstDiary?.toModel("firstDiary"),
    longestDiary = longestDiary?.toModel("longestDiary"),
    timeCapsule = WrapUpTimeCapsuleModel(
        isSealed = timeCapsule.isSealed,
        sealedAt = timeCapsule.sealedAt?.let {
            parseWrapUpField("timeCapsule.sealedAt") { LocalDateTime.parse(it) }
        },
    ),
)

private fun WrapUpWritingTimeDto.toModel(): WrapUpWritingTimeModel? {
    val type = WrapUpTimeType.entries.firstOrNull { it.name == timeType } ?: run {
        Timber.w("Invalid wrap-up field: writingTime.timeType")
        return null
    }
    val average = parseWrapUpField("writingTime.averageTime") { LocalTime.parse(averageTime) } ?: return null
    val savedTime = parseWrapUpField("writingTime.latestDiary.savedTime") { LocalTime.parse(latestDiary.savedTime) }
        ?: return null
    val date = parseWrapUpField("writingTime.latestDiary.writtenDate") { LocalDate.parse(latestDiary.writtenDate) }
        ?: return null
    val diary = WrapUpDiaryModel(
        id = latestDiary.diaryId,
        date = date,
        originalText = latestDiary.originalText,
        imageUrl = latestDiary.imageUrl,
    )
    return WrapUpWritingTimeModel(timeType = type, averageTime = average, latestDiary = diary, savedTime = savedTime)
}

private fun WrapUpDiaryDto.toModel(field: String): WrapUpDiaryModel? {
    val date = parseWrapUpField("$field.writtenDate") { LocalDate.parse(writtenDate) } ?: return null
    return WrapUpDiaryModel(id = diaryId, date = date, originalText = originalText, imageUrl = imageUrl)
}

private inline fun <T> parseWrapUpField(field: String, parse: () -> T): T? = try {
    parse()
} catch (_: DateTimeParseException) {
    Timber.w("Invalid wrap-up field: %s", field)
    null
}
