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
