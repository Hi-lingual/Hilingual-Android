package com.hilingual.presentation.wrapup.model

internal enum class WrapUpDiaryType(val title: String, val subtitle: String, val description: String) {
    UNKNOWN("Your Wrap Up", "나의 영어 기록", "올해 남긴 영어 일기를 돌아봐요."),
    FRESH_START("Fresh Start", "이제 막 시작한 기록러", "첫 페이지를 넘겼어요!"),
    JUST_VIBING("Just Vibing", "내 속도로 천천히", "쓰고 싶은 날, 부담 없이 꺼내 쓰는 타입이에요"),
    ON_A_ROLL("On a Roll", "흐름을 탄 기록러", "영어 일기가 일상에 자리 잡기 시작했어요"),
    LOCKED_IN("Locked In", "몰입한 기록러", "한번 시작하면 멈추지 않는 꾸준함을 가졌어요"),
    BUILT_DIFFERENT("Built Different", "차원이 다른 기록러", "올해 하이링구얼을 가장 꽉 채워 쓴 사람 중 하나예요"),
}
