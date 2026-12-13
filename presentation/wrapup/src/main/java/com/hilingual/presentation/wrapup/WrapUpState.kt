package com.hilingual.presentation.wrapup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Stable
internal class WrapUpState(
    page: WrapUpPage = WrapUpPage.COVER,
    isWritingCapsule: Boolean = false,
    selectedDiaryId: Long? = null,
) {
    var page by mutableStateOf(page)
    var isWritingCapsule by mutableStateOf(isWritingCapsule)
    var selectedDiaryId by mutableStateOf(selectedDiaryId)
    var isSealingAnimationPlaying by mutableStateOf(false)
    var isExitDialogVisible by mutableStateOf(false)
    var isSealDialogVisible by mutableStateOf(false)

    fun movePrevious(entries: Long) {
        val pages = WrapUpPage.storyPages(entries)
        val index = pages.indexOf(page)
        if (index > 0) page = pages[index - 1]
    }

    fun moveNext(entries: Long, onClose: () -> Unit) {
        val pages = WrapUpPage.storyPages(entries)
        val index = pages.indexOf(page)
        if (index in 0 until pages.lastIndex) {
            page = pages[index + 1]
        } else if (index == pages.lastIndex) {
            onClose()
        }
    }

    companion object {
        val Saver = listSaver<WrapUpState, Any>(
            save = { listOf(it.page.name, it.isWritingCapsule, it.selectedDiaryId ?: -1L) },
            restore = {
                WrapUpState(
                    page = WrapUpPage.valueOf(it[0] as String),
                    isWritingCapsule = it[1] as Boolean,
                    selectedDiaryId = (it[2] as Long).takeIf { id -> id >= 0 },
                )
            },
        )
    }
}

@Composable
internal fun rememberWrapUpState(): WrapUpState = rememberSaveable(saver = WrapUpState.Saver) { WrapUpState() }
