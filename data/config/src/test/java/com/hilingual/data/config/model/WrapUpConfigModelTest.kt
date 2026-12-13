package com.hilingual.data.config.model

import java.time.Instant
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WrapUpConfigModelTest {
    private val config = WrapUpConfigModel(
        isEnabled = true,
        startAt = "2026-12-15T00:00:00+09:00",
        endAt = "2027-01-15T23:59:59+09:00",
    )

    @Test
    fun `시작과 종료 시각을 포함해 배너를 노출한다`() {
        assertTrue(config.isVisibleAt(Instant.parse("2026-12-14T15:00:00Z")))
        assertTrue(config.isVisibleAt(Instant.parse("2027-01-15T14:59:59Z")))
    }

    @Test
    fun `기간 밖이거나 긴급 비활성 상태면 배너를 숨긴다`() {
        assertFalse(config.isVisibleAt(Instant.parse("2026-12-14T14:59:59Z")))
        assertFalse(config.copy(isEnabled = false).isVisibleAt(Instant.parse("2026-12-31T00:00:00Z")))
    }

    @Test
    fun `기간 값이 비어 있거나 잘못되면 배너를 숨긴다`() {
        assertFalse(WrapUpConfigModel(isEnabled = true).isVisibleAt())
        assertFalse(config.copy(startAt = "invalid").isVisibleAt())
    }
}
