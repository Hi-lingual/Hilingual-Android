package com.hilingual.data.wrapup.repository

import com.hilingual.data.wrapup.model.WrapUpModel

interface WrapUpRepository {
    suspend fun getWrapUp(): Result<WrapUpModel>

    suspend fun sealTimeCapsule(content: String): Result<Unit>
}
