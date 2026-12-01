package com.hilingual.presentation.wrapup.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WrapUpPolicyTest {
    @Test
    fun `유형 경계에서 정확한 카드를 선택한다`() {
        val cases = mapOf(
            0 to WrapUpLevel.FRESH_START,
            3 to WrapUpLevel.FRESH_START,
            4 to WrapUpLevel.JUST_VIBING,
            10 to WrapUpLevel.JUST_VIBING,
            11 to WrapUpLevel.ON_A_ROLL,
            50 to WrapUpLevel.ON_A_ROLL,
            51 to WrapUpLevel.LOCKED_IN,
            99 to WrapUpLevel.LOCKED_IN,
            100 to WrapUpLevel.BUILT_DIFFERENT,
        )
        cases.forEach { (entries, expected) -> assertEquals(expected, WrapUpLevel.fromEntries(entries)) }
    }

    @Test
    fun `시간 유형은 자정과 각 구간 경계를 처리한다`() {
        val cases = mapOf(
            0 to WrapUpTimeType.NIGHT_OWL,
            4 to WrapUpTimeType.NIGHT_OWL,
            5 to WrapUpTimeType.EARLY_BIRD,
            10 to WrapUpTimeType.EARLY_BIRD,
            11 to WrapUpTimeType.DAYDREAMER,
            17 to WrapUpTimeType.DAYDREAMER,
            18 to WrapUpTimeType.GOLDEN_HOUR,
            21 to WrapUpTimeType.GOLDEN_HOUR,
            22 to WrapUpTimeType.NIGHT_OWL,
            23 to WrapUpTimeType.NIGHT_OWL,
        )
        cases.forEach { (hour, expected) -> assertEquals(expected, WrapUpTimeType.fromHour(hour)) }
    }
}
