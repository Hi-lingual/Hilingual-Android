package com.hilingual.presentation.wrapup

import com.hilingual.presentation.wrapup.model.WrapUpUiModel

internal enum class WrapUpPage(val eventPage: String) {
    COVER("P0"),
    LEVEL("P1"),
    NUMBERS("P2"),
    TIME("P3"),
    DIARY("P4"),
    TIME_CAPSULE("P5"),
    ENDING("P6"),
    ;

    companion object {
        fun storyPages(data: WrapUpUiModel): List<WrapUpPage> = buildList {
            add(LEVEL)
            if (data.numbers.entries > 0) add(NUMBERS)
            if (data.writingTime != null) add(TIME)
            if (data.firstDiary != null || data.longestDiary != null) add(DIARY)
            add(TIME_CAPSULE)
            add(ENDING)
        }
    }
}
