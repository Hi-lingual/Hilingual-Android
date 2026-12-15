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
package com.hilingual.data.diary.repositoryimpl

import android.content.Context
import android.net.Uri
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.core.common.util.toIsoDate
import com.hilingual.core.network.model.BaseResponse
import com.hilingual.data.diary.datasource.DiaryRemoteDataSource
import com.hilingual.data.diary.dto.response.DiaryFeedbackCreateResponseDto
import com.hilingual.data.diary.model.BookmarkResult
import com.hilingual.data.diary.model.DiaryContentModel
import com.hilingual.data.diary.model.DiaryFeedbackCreateResult
import com.hilingual.data.diary.model.DiaryFeedbackCreateStatus
import com.hilingual.data.diary.model.DiaryFeedbackModel
import com.hilingual.data.diary.model.DiaryRecommendExpressionModel
import com.hilingual.data.diary.model.PhraseBookmarkModel
import com.hilingual.data.diary.model.toDto
import com.hilingual.data.diary.model.toModel
import com.hilingual.data.diary.repository.DiaryRepository
import com.hilingual.data.diary.worker.AdWatchSyncWorker
import com.hilingual.data.presigned.repository.FileUploaderRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import timber.log.Timber

internal class DiaryRepositoryImpl @Inject constructor(
    private val diaryRemoteDataSource: DiaryRemoteDataSource,
    private val fileUploaderRepository: FileUploaderRepository,
    private val json: Json,
    @ApplicationContext private val context: Context,
) : DiaryRepository {
    override suspend fun getDiaryContent(diaryId: Long): Result<DiaryContentModel> =
        suspendRunCatching {
            diaryRemoteDataSource.getDiaryContent(diaryId).data!!.toModel()
        }

    override suspend fun getDiaryFeedbacks(diaryId: Long): Result<List<DiaryFeedbackModel>> =
        suspendRunCatching {
            diaryRemoteDataSource.getDiaryFeedbacks(diaryId).data!!.feedbackList.map { it.toModel() }
        }

    override suspend fun getDiaryRecommendExpressions(diaryId: Long): Result<List<DiaryRecommendExpressionModel>> =
        suspendRunCatching {
            diaryRemoteDataSource.getDiaryRecommendExpressions(diaryId).data!!.phraseList.map { it.toModel() }
        }

    override suspend fun patchPhraseBookmark(
        phraseId: Long,
        bookmarkModel: PhraseBookmarkModel,
    ): Result<BookmarkResult> =
        suspendRunCatching {
            val response = diaryRemoteDataSource.patchPhraseBookmark(
                phraseId = phraseId,
                bookmarkRequestDto = bookmarkModel.toDto(),
            )

            BookmarkResult.getOrError(response.code)
        }

    override suspend fun postDiaryFeedbackCreate(
        originalText: String,
        date: LocalDate,
        imageFileUri: Uri?,
    ): Result<DiaryFeedbackCreateResult> = suspendRunCatching {
        val fileKey = if (imageFileUri != null) {
            fileUploaderRepository.uploadFile(
                uri = imageFileUri,
                purpose = "DIARY_IMAGE",
            ).getOrThrow()
        } else {
            null
        }

        requestFeedback {
            diaryRemoteDataSource.postDiaryFeedbackCreate(
                originalText = originalText,
                date = date.toIsoDate(),
                fileKey = fileKey,
            )
        }
    }

    override suspend fun postDiaryRecoveryCreate(
        originalText: String,
        date: LocalDate,
        imageFileUri: Uri?,
    ): Result<DiaryFeedbackCreateResult> = suspendRunCatching {
        val fileKey = if (imageFileUri != null) {
            fileUploaderRepository.uploadFile(
                uri = imageFileUri,
                purpose = "DIARY_IMAGE",
            ).getOrThrow()
        } else {
            null
        }

        requestFeedback {
            diaryRemoteDataSource.postDiaryRecoveryCreate(
                originalText = originalText,
                date = date.toIsoDate(),
                fileKey = fileKey,
            )
        }
    }

    private suspend fun requestFeedback(
        request: suspend () -> BaseResponse<DiaryFeedbackCreateResponseDto>,
    ): DiaryFeedbackCreateResult = try {
        request().toFeedbackCreateResult()
    } catch (exception: HttpException) {
        if (exception.code() !in 500..599) throw exception

        val status = runCatching {
            exception.response()?.errorBody()?.use { body ->
                val response = json.decodeFromString<BaseResponse<Unit>>(body.string())
                DiaryFeedbackCreateStatus.getOrError(response.code)
            }
        }.getOrNull()

        when (status) {
            DiaryFeedbackCreateStatus.TEXT_TOO_LONG,
            DiaryFeedbackCreateStatus.SPECIAL_CHARACTER,
            -> DiaryFeedbackCreateResult.Failure(status)

            else -> throw exception
        }
    }

    private fun BaseResponse<DiaryFeedbackCreateResponseDto>.toFeedbackCreateResult(): DiaryFeedbackCreateResult =
        when (val status = DiaryFeedbackCreateStatus.getOrError(code)) {
            DiaryFeedbackCreateStatus.SUCCESS -> {
                val feedback = checkNotNull(data) { "Diary feedback response is missing data" }
                DiaryFeedbackCreateResult.Success(feedback.toModel())
            }

            DiaryFeedbackCreateStatus.TEXT_TOO_LONG,
            DiaryFeedbackCreateStatus.SPECIAL_CHARACTER,
            -> DiaryFeedbackCreateResult.Failure(status)

            DiaryFeedbackCreateStatus.UNKNOWN -> error("Unexpected diary feedback response code: $code")
        }

    override suspend fun patchDiaryPublish(diaryId: Long): Result<Unit> =
        suspendRunCatching {
            diaryRemoteDataSource.patchDiaryPublish(diaryId)
        }

    override suspend fun patchDiaryUnpublish(diaryId: Long): Result<Unit> =
        suspendRunCatching {
            diaryRemoteDataSource.patchDiaryUnpublish(diaryId)
        }

    override suspend fun deleteDiary(diaryId: Long): Result<Unit> =
        suspendRunCatching {
            diaryRemoteDataSource.deleteDiary(diaryId)
        }

    override suspend fun patchAdWatch(diaryId: Long): Result<Unit> =
        suspendRunCatching {
            diaryRemoteDataSource.patchAdWatch(diaryId)
        }

    override fun scheduleAdWatchSync(diaryId: Long) {
        val workRequest = OneTimeWorkRequestBuilder<AdWatchSyncWorker>()
            .setInputData(workDataOf(AdWatchSyncWorker.KEY_DIARY_ID to diaryId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "ad_watch_sync_$diaryId",
            ExistingWorkPolicy.KEEP,
            workRequest,
        )
        Timber.tag("AdWatchSync").d("WorkManager 재시도 등록: diaryId=$diaryId")
    }
}
