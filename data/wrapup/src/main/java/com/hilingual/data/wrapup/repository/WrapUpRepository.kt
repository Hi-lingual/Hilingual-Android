package com.hilingual.data.wrapup.repository

import com.hilingual.data.wrapup.model.WrapUpModel

interface WrapUpRepository {
    suspend fun getWrapUp(year: Int): Result<WrapUpModel>

    suspend fun sealTimeCapsule(year: Int, content: String): Result<Unit>
}
