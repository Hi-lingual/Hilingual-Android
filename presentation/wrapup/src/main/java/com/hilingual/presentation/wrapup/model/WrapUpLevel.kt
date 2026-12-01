package com.hilingual.presentation.wrapup.model

internal enum class WrapUpLevel(val title: String, val subtitle: String, val description: String) {
    FRESH_START("Fresh Start", "이제 막 시작한 기록러", "첫 페이지가 %s님을 기다리고 있어요!"),
    JUST_VIBING("Just Vibing", "내 속도로 천천히", "쓰고 싶은 날, 부담 없이 꺼내 쓰는 타입이에요"),
    ON_A_ROLL("On a Roll", "흐름을 탄 기록러", "영어 일기가 일상에 자리 잡기 시작했어요"),
    LOCKED_IN("Locked In", "몰입한 기록러", "한번 시작하면 멈추지 않는 꾸준함을 가졌어요"),
    BUILT_DIFFERENT("Built Different", "차원이 다른 기록러", "올해 하이링구얼을 가장 꽉 채워 쓴 사람 중 하나예요"),
    ;

    companion object {
        fun fromEntries(entries: Int): WrapUpLevel = when {
            entries <= 3 -> FRESH_START
            entries <= 10 -> JUST_VIBING
            entries <= 50 -> ON_A_ROLL
            entries <= 99 -> LOCKED_IN
            else -> BUILT_DIFFERENT
        }
    }
}
