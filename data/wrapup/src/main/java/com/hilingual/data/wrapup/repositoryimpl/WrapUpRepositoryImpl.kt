package com.hilingual.data.wrapup.repositoryimpl

import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.wrapup.datasource.WrapUpRemoteDataSource
import com.hilingual.data.wrapup.dto.request.TimeCapsuleRequestDto
import com.hilingual.data.wrapup.dto.response.toModel
import com.hilingual.data.wrapup.model.WRAP_UP_YEAR
import com.hilingual.data.wrapup.model.WrapUpModel
import com.hilingual.data.wrapup.repository.WrapUpRepository
import javax.inject.Inject

internal class WrapUpRepositoryImpl @Inject constructor(
    private val remoteDataSource: WrapUpRemoteDataSource,
) : WrapUpRepository {
    override suspend fun getWrapUp(): Result<WrapUpModel> = suspendRunCatching {
        val response = remoteDataSource.getWrapUp()
        checkNotNull(response.data) { "Wrap-up response is missing data (code: ${response.code})" }
            .toModel(WRAP_UP_YEAR)
    }

    override suspend fun sealTimeCapsule(content: String): Result<Unit> = suspendRunCatching {
        remoteDataSource.postTimeCapsule(TimeCapsuleRequestDto(content))
    }
}
