package com.hilingual.devtools

internal data class DevToolsUiState(
    val baseUrl: String = BuildConfig.BASE_URL,
    val isComposableNameVisible: Boolean = false,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val fcmToken: String? = null,
    val userId: String? = null,
    val deviceUuid: String? = null,
    val appVersion: String? = null,
    val osVersion: String? = null,
    val deviceName: String? = null,
)

internal enum class DevPushType(val value: String) {
    STREAK("reminder_streak"),
    WINBACK("reminder_winback"),
    FRIEND_FOLLOW("friend_follow"),
    DIARY_EMPATHY("diary_empathy"),
}
