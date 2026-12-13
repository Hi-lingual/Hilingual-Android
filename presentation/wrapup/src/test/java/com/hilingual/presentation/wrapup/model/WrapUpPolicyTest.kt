package com.hilingual.presentation.wrapup.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WrapUpPolicyTest {
    @Test
    fun `서버의 일기 유형 이름을 화면 유형으로 변환한다`() {
        WrapUpLevel.entries.forEach { type ->
            assertEquals(type, WrapUpLevel.valueOf(type.name))
        }
    }

    @Test
    fun `서버의 시간 유형 이름을 화면 유형으로 변환한다`() {
        WrapUpTimeType.entries.forEach { type ->
            assertEquals(type, WrapUpTimeType.valueOf(type.name))
        }
    }
}
