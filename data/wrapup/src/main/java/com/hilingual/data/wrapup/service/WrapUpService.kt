package com.hilingual.data.wrapup.service

import com.hilingual.core.network.model.BaseResponse
import com.hilingual.data.wrapup.dto.response.WrapUpResponseDto
import retrofit2.http.GET

interface WrapUpService {
    @GET("/api/v1/wrap-up/2026")
    suspend fun getWrapUp(): BaseResponse<WrapUpResponseDto>
}
