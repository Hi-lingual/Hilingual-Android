package com.hilingual.data.config.model

import java.time.Instant
import java.time.OffsetDateTime

data class WrapUpConfigModel(
    val isEnabled: Boolean = false,
    val startAt: Instant? = null,
    val endAt: Instant? = null,
) {
    fun isVisibleAt(now: Instant): Boolean = isEnabled &&
        startAt != null &&
        endAt != null &&
        now >= startAt &&
        now <= endAt

    internal fun nextVisibilityChangeAfter(now: Instant): Instant? {
        if (!isEnabled || startAt == null || endAt == null || startAt > endAt) return null
        return when {
            now < startAt -> startAt
            now <= endAt -> endAt.plusMillis(1)
            else -> null
        }
    }
}

internal fun String.toWrapUpInstantOrNull(): Instant? =
    takeIf { it.isNotBlank() }?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
