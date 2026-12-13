package com.hilingual.data.config.model

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

data class WrapUpConfigModel(
    val isEnabled: Boolean = false,
    val startAt: String = "",
    val endAt: String = "",
) {
    fun isVisibleAt(now: Instant = Instant.now()): Boolean {
        val start = startAt.toInstantOrNull() ?: return false
        val end = endAt.toInstantOrNull() ?: return false
        return isEnabled && now >= start && now <= end
    }
}

private fun String.toInstantOrNull(): Instant? =
    runCatching { Instant.parse(this) }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(this).toInstant() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(this).atZone(SEOUL_ZONE_ID).toInstant() }.getOrNull()

private val SEOUL_ZONE_ID = ZoneId.of("Asia/Seoul")
