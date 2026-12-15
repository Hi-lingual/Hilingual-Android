package com.hilingual.presentation.wrapup

internal sealed interface WrapUpSideEffect {
    data object CapsuleSealed : WrapUpSideEffect
    data object ShowSealFailure : WrapUpSideEffect
    data object CapsuleInputRejected : WrapUpSideEffect
}
