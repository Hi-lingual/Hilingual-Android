package com.hilingual.presentation.wrapup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hilingual.core.common.extension.httpErrorDetailOrNull
import com.hilingual.core.common.extension.onLogFailure
import com.hilingual.core.common.extension.stateInWhileSubscribed
import com.hilingual.core.common.extension.updateSuccess
import com.hilingual.core.common.model.LoadErrorHandleAction
import com.hilingual.core.common.util.UiState
import com.hilingual.data.config.model.WrapUpConfigModel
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
import timber.log.Timber

@HiltViewModel
internal class WrapUpViewModel @Inject constructor(
    private val repository: WrapUpRepository,
    private val savedStateHandle: SavedStateHandle,
    configRepository: ConfigRepository,
) : ViewModel() {
    val config = configRepository.observeWrapUpConfig()
        .map<WrapUpConfigModel, WrapUpConfigModel?> { it }
        .stateInWhileSubscribed(scope = viewModelScope, initialValue = null)

    private val _uiState = MutableStateFlow<UiState<WrapUpUiModel>>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _capsuleState = MutableStateFlow(TimeCapsuleUiState(text = savedStateHandle["capsule_text"] ?: ""))
    val capsuleState = _capsuleState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<WrapUpSideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        retryLoad()
    }

    fun retryLoad() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getWrapUp(2026)
                .onSuccess { _uiState.value = UiState.Success(it.toUiModel()) }
                .onLogFailure { throwable ->
                    logApiFailure(operation = "GET /api/v1/wrap-up/2026", throwable = throwable)
                    _uiState.value = UiState.Failure(LoadErrorHandleAction.Retry)
                }
        }
    }

    fun updateCapsuleText(text: String): Boolean {
        if (_capsuleState.value.isSaving || text.length > 300) return false
        savedStateHandle["capsule_text"] = text
        _capsuleState.update { it.copy(text = text) }
        return true
    }

    fun discardCapsule() {
        if (_capsuleState.value.isSaving) return
        savedStateHandle["capsule_text"] = ""
        _capsuleState.value = TimeCapsuleUiState()
    }

    fun sealTimeCapsule() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        val capsule = _capsuleState.value
        if (!capsule.canSeal || data.timeCapsule.isSealed) return
        _capsuleState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.sealTimeCapsule(data.year, capsule.text)
                .onSuccess {
                    _uiState.updateSuccess {
                        it.copy(timeCapsule = it.timeCapsule.copy(isSealed = true))
                    }
                    savedStateHandle["capsule_text"] = ""
                    _capsuleState.value = TimeCapsuleUiState()
                    _sideEffect.emit(WrapUpSideEffect.CapsuleSealed)
                }
                .onLogFailure { throwable ->
                    logApiFailure(operation = "POST /api/v1/wrap-up/2026/time-capsule", throwable = throwable)
                    _capsuleState.update { it.copy(isSaving = false) }
                    _sideEffect.emit(WrapUpSideEffect.ShowSealFailure)
                }
        }
    }

    private fun logApiFailure(operation: String, throwable: Throwable) {
        Timber.tag(WRAP_UP_LOG_TAG).e(
            throwable,
            "%s failed: type=%s, message=%s, cause=%s, apiError=%s",
            operation,
            throwable::class.java.simpleName,
            throwable.message,
            throwable.cause?.message,
            throwable.httpErrorDetailOrNull(),
        )
    }
}

private const val WRAP_UP_LOG_TAG = "WrapUp"
