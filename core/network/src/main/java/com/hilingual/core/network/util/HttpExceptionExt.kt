package com.hilingual.core.network.util

import com.hilingual.core.network.model.BaseResponse
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import retrofit2.HttpException

fun HttpException.toBaseResponseOrNull(): BaseResponse<JsonElement>? = try {
    response()?.errorBody()?.use { body ->
        networkJson.decodeFromString<BaseResponse<JsonElement>>(body.string())
    }
} catch (_: IOException) {
    null
} catch (_: SerializationException) {
    null
}
