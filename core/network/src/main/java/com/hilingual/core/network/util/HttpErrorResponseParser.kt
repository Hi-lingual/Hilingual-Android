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
package com.hilingual.core.network.util

import com.hilingual.core.network.model.BaseResponse
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.HttpException

class HttpErrorResponseParser @Inject constructor(
    private val json: Json,
) {
    suspend fun <T> recoverServerError(
        request: suspend () -> T,
        recover: (BaseResponse<JsonElement>) -> T?,
    ): T = try {
        request()
    } catch (exception: HttpException) {
        if (exception.code() !in 500..599) throw exception

        exception.toBaseResponseOrNull()?.let(recover) ?: throw exception
    }

    private fun HttpException.toBaseResponseOrNull(): BaseResponse<JsonElement>? = try {
        response()?.errorBody()?.use { body ->
            json.decodeFromString<BaseResponse<JsonElement>>(body.string())
        }
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }
}
