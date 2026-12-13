package com.hilingual.data.wrapup.service

import com.hilingual.core.network.model.BaseResponse
import com.hilingual.data.wrapup.dto.request.TimeCapsuleRequestDto
import com.hilingual.data.wrapup.dto.response.WrapUpResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface WrapUpService {
    @GET("/api/v1/wrap-up/2026")
    suspend fun getWrapUp(): BaseResponse<WrapUpResponseDto>

    @POST("/api/v1/wrap-up/2026/time-capsule")
    suspend fun postTimeCapsule(
        @Body request: TimeCapsuleRequestDto,
    ): BaseResponse<Unit>
}
