package com.hilingual.core.network.util

import kotlinx.serialization.json.Json

internal val networkJson = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
}
