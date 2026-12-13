package com.hilingual.presentation.wrapup.motion

import androidx.compose.animation.core.LinearEasing
import org.junit.Assert.assertEquals
import org.junit.Test

class WrapUpMotionSpecTest {
    @Test
    fun `기본 키프레임은 기존 선형 보간과 경계값을 유지한다`() {
        val frames = arrayOf(0f to 0f, 0.5f to 10f, 1f to 0f)
        assertEquals(5f, wrapUpKeyframe(0.25f, *frames), 0.001f)
        assertEquals(0f, wrapUpKeyframe(-1f, *frames), 0.001f)
        assertEquals(0f, wrapUpKeyframe(2f, *frames), 0.001f)
    }

    @Test
    fun `CSS 이징은 전체 진행률이 아닌 각 키프레임 구간에 적용한다`() {
        val value = wrapUpKeyframe(
            0.25f,
            0f to 0f,
            0.5f to 10f,
            1f to 0f,
            easing = { WrapUpEasings.EaseOut },
        )
        assertEquals(6.846f, value, 0.02f)
    }

    @Test
    fun `키프레임마다 다른 이징을 선택할 수 있다`() {
        val value = wrapUpKeyframe(
            0.75f,
            0f to 0f,
            0.5f to 10f,
            1f to 0f,
            easing = { start -> if (start == 0f) WrapUpEasings.EaseOut else LinearEasing },
        )
        assertEquals(5f, value, 0.001f)
    }

    @Test
    fun `P3 숫자는 자리마다 회전수를 늘리고 한 자리는 한 바퀴 회전한다`() {
        assertEquals(listOf(3, 16, 20, 30), "3600".indices.map { wrapUpDigitSteps("3600", it) })
        assertEquals(11, wrapUpDigitSteps("1", 0))
        assertEquals(12, wrapUpDigitSteps("2", 0))
    }

    @Test
    fun `P3 소수점과 단위는 숫자 회전수에 포함하지 않는다`() {
        assertEquals(1, wrapUpDigitSteps("1.2K", 0))
        assertEquals(12, wrapUpDigitSteps("1.2K", 2))
    }

    @Test
    fun `P6 봉투는 스펙의 부유와 포물선 정점을 지난다`() {
        assertEquals(3.5f, wrapUpEnvelopeArc(314.15f), 0.001f)
        assertEquals(-3.5f, wrapUpEnvelopeArc(942.45f), 0.001f)
        assertEquals(-34f, wrapUpEnvelopeArc(1725.08f), 0.001f)
        assertEquals(0f, wrapUpEnvelopeArc(3050f), 0.001f)
    }

    @Test
    fun `P6 봉인 흔들림은 스펙의 샘플을 지나고 원위치에서 끝난다`() {
        val sample = wrapUpSealShake(0.0333f)
        assertEquals(2.39f, sample.x, 0.001f)
        assertEquals(0.91f, sample.y, 0.001f)
        assertEquals(0f, wrapUpSealShake(1f).x, 0.001f)
        assertEquals(0f, wrapUpSealShake(1f).y, 0.001f)
    }
}
