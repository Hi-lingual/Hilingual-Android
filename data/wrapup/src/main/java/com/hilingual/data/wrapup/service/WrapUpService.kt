package com.hilingual.data.wrapup.service

import com.hilingual.core.network.model.BaseResponse
import com.hilingual.data.wrapup.dto.request.TimeCapsuleRequestDto
import com.hilingual.data.wrapup.dto.response.WrapUpResponseDto
import com.hilingual.data.wrapup.model.WRAP_UP_YEAR
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface WrapUpService {
    @GET("/api/v1/wrap-up/$WRAP_UP_YEAR")
    suspend fun getWrapUp(): BaseResponse<WrapUpResponseDto>

    @POST("/api/v1/wrap-up/$WRAP_UP_YEAR/time-capsule")
    suspend fun postTimeCapsule(
        @Body request: TimeCapsuleRequestDto,
    ): BaseResponse<Unit>
}
