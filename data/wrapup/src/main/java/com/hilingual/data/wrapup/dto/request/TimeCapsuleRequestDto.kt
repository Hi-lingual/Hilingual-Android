package com.hilingual.data.wrapup.dto.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TimeCapsuleRequestDto(
    @SerialName("content") val content: String,
)
