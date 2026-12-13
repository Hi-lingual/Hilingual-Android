package com.hilingual.data.wrapup.repositoryimpl

import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.wrapup.datasource.WrapUpRemoteDataSource
import com.hilingual.data.wrapup.dto.request.TimeCapsuleRequestDto
import com.hilingual.data.wrapup.dto.response.toModel
import com.hilingual.data.wrapup.model.WrapUpModel
import com.hilingual.data.wrapup.repository.WrapUpRepository
import javax.inject.Inject

internal class WrapUpRepositoryImpl @Inject constructor(
    private val remoteDataSource: WrapUpRemoteDataSource,
) : WrapUpRepository {
    override suspend fun getWrapUp(year: Int): Result<WrapUpModel> = suspendRunCatching {
        require(year == WRAP_UP_YEAR)
        remoteDataSource.getWrapUp().data!!.toModel(year)
    }

    override suspend fun sealTimeCapsule(year: Int, content: String): Result<Unit> = suspendRunCatching {
        require(year == WRAP_UP_YEAR)
        remoteDataSource.postTimeCapsule(TimeCapsuleRequestDto(content))
    }
}

private const val WRAP_UP_YEAR = 2026
