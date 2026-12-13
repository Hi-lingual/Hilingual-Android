package com.hilingual.data.wrapup.datasourceimpl

import com.hilingual.core.network.model.BaseResponse
import com.hilingual.data.wrapup.datasource.WrapUpRemoteDataSource
import com.hilingual.data.wrapup.dto.request.TimeCapsuleRequestDto
import com.hilingual.data.wrapup.dto.response.WrapUpResponseDto
import com.hilingual.data.wrapup.service.WrapUpService
import javax.inject.Inject

internal class WrapUpRemoteDataSourceImpl @Inject constructor(
    private val service: WrapUpService,
) : WrapUpRemoteDataSource {
    override suspend fun getWrapUp(): BaseResponse<WrapUpResponseDto> = service.getWrapUp()

    override suspend fun postTimeCapsule(request: TimeCapsuleRequestDto): BaseResponse<Unit> =
        service.postTimeCapsule(request)
}
