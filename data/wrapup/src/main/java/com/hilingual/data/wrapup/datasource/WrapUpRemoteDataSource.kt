package com.hilingual.data.wrapup.datasource

import com.hilingual.core.network.model.BaseResponse
import com.hilingual.data.wrapup.dto.response.WrapUpResponseDto

interface WrapUpRemoteDataSource {
    suspend fun getWrapUp(): BaseResponse<WrapUpResponseDto>
}
