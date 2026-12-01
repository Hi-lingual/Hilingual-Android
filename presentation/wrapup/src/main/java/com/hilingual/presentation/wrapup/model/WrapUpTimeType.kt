package com.hilingual.presentation.wrapup.model

internal enum class WrapUpTimeType(val title: String, val description: String) {
    EARLY_BIRD("Early Bird", "하루를 시작하며 영어로 생각을 정리했어요."),
    DAYDREAMER("Daydreamer", "바쁜 하루 틈틈이 기록을 남겼어요."),
    GOLDEN_HOUR("Golden Hour", "하루를 마무리하며 오늘을 돌아봤어요."),
    NIGHT_OWL("Night Owl", "깊은 밤, 가장 솔직한 이야기를 썼어요."),
    ;

    companion object {
        fun fromHour(hour: Int): WrapUpTimeType = when (hour) {
            in 5..10 -> EARLY_BIRD
            in 11..17 -> DAYDREAMER
            in 18..21 -> GOLDEN_HOUR
            else -> NIGHT_OWL
        }
    }
}
