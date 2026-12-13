package com.hilingual.devtools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hilingual.core.common.app.AppRestarter
import com.hilingual.core.common.app.DeviceInfoProvider
import com.hilingual.core.common.app.FcmTokenProvider
import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.core.notification.HilingualNotificationManager
import com.hilingual.data.auth.datasource.AuthLocalDataSource
import com.hilingual.data.notification.datasource.NotificationLocalDataSource
import com.hilingual.data.onboarding.datasource.OnboardingLocalDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel
internal class DevToolsViewModel @Inject constructor(
    private val authLocalDataSource: AuthLocalDataSource,
    private val onboardingLocalDataSource: OnboardingLocalDataSource,
    private val notificationLocalDataSource: NotificationLocalDataSource,
    private val notificationManager: HilingualNotificationManager,
    private val fcmTokenProvider: FcmTokenProvider,
    private val deviceInfoProvider: DeviceInfoProvider,
    private val appRestarter: AppRestarter,
    private val preferences: DevToolsPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DevToolsUiState())
    val uiState = _uiState.asStateFlow()

    private val _message = Channel<String>(Channel.BUFFERED)
    val message = _message.receiveAsFlow()

    fun load() {
        _uiState.update {
            it.copy(
                isComposableNameVisible = preferences.isComposableNameVisible,
                deviceUuid = deviceInfoProvider.getUuid(),
                appVersion = deviceInfoProvider.getAppVersion(),
                osVersion = deviceInfoProvider.getOsVersion(),
                deviceName = deviceInfoProvider.getDeviceName(),
            )
        }
        viewModelScope.launch {
            suspendRunCatching { loadAccount() }.onFailure(Timber::e)
        }
        viewModelScope.launch {
            val fcmToken = suspendRunCatching { fcmTokenProvider.getToken() }.onFailure(Timber::e).getOrNull()
            _uiState.update { it.copy(fcmToken = fcmToken) }
        }
    }

    fun corruptAccessToken() = corruptTokens { accessToken, refreshToken ->
        accessToken + CORRUPT_SUFFIX to refreshToken
    }

    fun corruptRefreshToken() = corruptTokens { accessToken, refreshToken ->
        accessToken to refreshToken + CORRUPT_SUFFIX
    }

    fun resetSplashOnboarding() = runAction("스플래시 온보딩 기록을 초기화했습니다.") {
        onboardingLocalDataSource.updateIsSplashOnboardingCompleted(false)
    }

    fun resetHomeOnboarding() = runAction("홈 온보딩 기록을 초기화했습니다.") {
        onboardingLocalDataSource.updateIsHomeOnboardingCompleted(false)
    }

    fun resetNotificationDialog() = runAction("알림 팝업 기록을 초기화했습니다.") {
        notificationLocalDataSource.updateIsNotificationDialogShown(false)
    }

    fun resetRecoveryReminder() = runAction("기록 살리기 모달 기록을 초기화했습니다.") {
        onboardingLocalDataSource.updateRecoveryReminderLastShownMonth("")
    }

    fun sendPush(type: DevPushType, deepLink: String) {
        notificationManager.sendPushNotification(
            notificationType = type.value,
            title = "[테스트] ${type.value}",
            message = deepLink.ifBlank { "딥링크 없음" },
            deepLink = deepLink,
        )
    }

    fun sendReminder() {
        notificationManager.showCustomReminderNotification()
    }

    fun updateComposableNameVisible(isVisible: Boolean) {
        preferences.isComposableNameVisible = isVisible
        appRestarter.restartApp()
    }

    fun restartApp() {
        appRestarter.restartApp()
    }

    private suspend fun loadAccount() {
        val accessToken = authLocalDataSource.getAccessToken()
        val refreshToken = authLocalDataSource.getRefreshToken()
        val userId = authLocalDataSource.getUserId()?.toString()
        _uiState.update {
            it.copy(accessToken = accessToken, refreshToken = refreshToken, userId = userId)
        }
    }

    private fun corruptTokens(transform: (String, String) -> Pair<String, String>) =
        runAction("토큰을 변경했습니다.") {
            val accessToken = checkNotNull(authLocalDataSource.getAccessToken()) { "로그인이 필요합니다." }
            val refreshToken = checkNotNull(authLocalDataSource.getRefreshToken()) { "로그인이 필요합니다." }
            val (newAccessToken, newRefreshToken) = transform(accessToken, refreshToken)
            authLocalDataSource.saveTokens(newAccessToken, newRefreshToken)
            loadAccount()
        }

    private fun runAction(successMessage: String, action: suspend () -> Unit) {
        viewModelScope.launch {
            suspendRunCatching { action() }
                .onSuccess { _message.send(successMessage) }
                .onFailure {
                    Timber.e(it)
                    _message.send(it.message ?: "실패했습니다.")
                }
        }
    }

    private companion object {
        const val CORRUPT_SUFFIX = "x"
    }
}
