package com.hilingual.presentation.wrapup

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
        fun storyPages(entries: Long): List<WrapUpPage> = if (entries == 0L) {
            listOf(LEVEL, TIME_CAPSULE, ENDING)
        } else {
            listOf(LEVEL, NUMBERS, TIME, DIARY, TIME_CAPSULE, ENDING)
        }
    }
}
