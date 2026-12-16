package com.hilingual.presentation.wrapup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hilingual.core.common.extension.onLogFailure
import com.hilingual.core.common.extension.stateInWhileSubscribed
import com.hilingual.core.common.extension.takeCodePoints
import com.hilingual.core.common.extension.updateSuccess
import com.hilingual.core.common.model.LoadErrorHandleAction
import com.hilingual.core.common.util.UiState
import com.hilingual.data.config.repository.ConfigRepository
import com.hilingual.data.wrapup.repository.WrapUpRepository
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class WrapUpViewModel @Inject constructor(
    private val repository: WrapUpRepository,
    private val savedStateHandle: SavedStateHandle,
    configRepository: ConfigRepository,
) : ViewModel() {
    val isWrapUpVisible = configRepository.observeWrapUpVisibility()
        .map<Boolean, Boolean?> { it }
        .stateInWhileSubscribed(scope = viewModelScope, initialValue = null)

    private val _uiState = MutableStateFlow<UiState<WrapUpUiModel>>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _capsuleState = MutableStateFlow(TimeCapsuleUiState(text = restoreCapsuleDraft()))
    val capsuleState = _capsuleState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<WrapUpSideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        retryLoad()
    }

    private fun restoreCapsuleDraft(): String {
        val saved = savedStateHandle.get<String>(CAPSULE_TEXT_KEY) ?: return ""
        val bounded = saved.takeCodePoints(TIME_CAPSULE_MAX_LENGTH)
        if (bounded != saved) savedStateHandle[CAPSULE_TEXT_KEY] = bounded
        return bounded
    }

    fun retryLoad() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getWrapUp()
                .onSuccess { _uiState.value = UiState.Success(it.toUiModel()) }
                .onLogFailure {
                    _uiState.value = UiState.Failure(LoadErrorHandleAction.Retry)
                }
        }
    }

    fun updateCapsuleText(text: String) {
        val current = _capsuleState.value
        if (current.isSaving || text.timeCapsuleLength > TIME_CAPSULE_MAX_LENGTH || text == current.text) return
        savedStateHandle[CAPSULE_TEXT_KEY] = text
        _capsuleState.update { it.copy(text = text) }
    }

    fun discardCapsule() {
        if (_capsuleState.value.isSaving) return
        savedStateHandle[CAPSULE_TEXT_KEY] = ""
        _capsuleState.value = TimeCapsuleUiState()
    }

    fun sealTimeCapsule() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        val capsule = _capsuleState.value
        if (!capsule.canSeal || data.timeCapsule.isSealed) return
        _capsuleState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.sealTimeCapsule(capsule.text)
                .onSuccess {
                    _uiState.updateSuccess {
                        it.copy(timeCapsule = it.timeCapsule.copy(isSealed = true))
                    }
                    savedStateHandle[CAPSULE_TEXT_KEY] = ""
                    _capsuleState.value = TimeCapsuleUiState()
                    _sideEffect.emit(WrapUpSideEffect.CapsuleSealed)
                }
                .onLogFailure {
                    _capsuleState.update { it.copy(isSaving = false) }
                    _sideEffect.emit(WrapUpSideEffect.ShowSealFailure)
                }
        }
    }
}

private const val CAPSULE_TEXT_KEY = "capsule_text"
