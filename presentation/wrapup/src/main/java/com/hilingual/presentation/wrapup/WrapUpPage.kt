package com.hilingual.presentation.wrapup

internal enum class WrapUpPage {
    COVER,
    LEVEL,
    NUMBERS,
    TIME,
    DIARY,
    TIME_CAPSULE,
    ENDING,
    ;

    companion object {
        fun storyPages(entries: Int): List<WrapUpPage> = if (entries == 0) {
            listOf(LEVEL, TIME_CAPSULE, ENDING)
        } else {
            listOf(LEVEL, NUMBERS, TIME, DIARY, TIME_CAPSULE, ENDING)
        }
    }
}
