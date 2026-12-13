package com.hilingual.devtools

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hilingual.core.common.extension.collectSideEffect
import com.hilingual.core.designsystem.component.textfield.HilingualBasicTextField
import com.hilingual.core.designsystem.component.toggle.HilingualBasicToggleSwitch
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.ui.component.topappbar.TitleCenterAlignedTopAppBar

private const val DEFAULT_DEEP_LINK = "hilingual://app/home"

@Composable
internal fun DevToolsRoute(
    viewModel: DevToolsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    viewModel.message.collectSideEffect { context.showToast(it) }

    DevToolsScreen(
        uiState = uiState,
        onCopy = context::copyToClipboard,
        onCorruptAccessToken = viewModel::corruptAccessToken,
        onCorruptRefreshToken = viewModel::corruptRefreshToken,
        onOpenDeepLink = context::openDeepLink,
        onSendPush = { type, deepLink ->
            context.runIfNotificationEnabled { viewModel.sendPush(type, deepLink) }
        },
        onSendReminder = { context.runIfNotificationEnabled(viewModel::sendReminder) },
        onResetSplashOnboarding = viewModel::resetSplashOnboarding,
        onResetHomeOnboarding = viewModel::resetHomeOnboarding,
        onResetNotificationDialog = viewModel::resetNotificationDialog,
        onResetRecoveryReminder = viewModel::resetRecoveryReminder,
        onComposableNameVisibleChange = viewModel::updateComposableNameVisible,
        onRestartApp = viewModel::restartApp,
    )
}

@Composable
private fun DevToolsScreen(
    uiState: DevToolsUiState,
    onCopy: (String, String) -> Unit,
    onCorruptAccessToken: () -> Unit,
    onCorruptRefreshToken: () -> Unit,
    onOpenDeepLink: (String) -> Unit,
    onSendPush: (DevPushType, String) -> Unit,
    onSendReminder: () -> Unit,
    onResetSplashOnboarding: () -> Unit,
    onResetHomeOnboarding: () -> Unit,
    onResetNotificationDialog: () -> Unit,
    onResetRecoveryReminder: () -> Unit,
    onComposableNameVisibleChange: (Boolean) -> Unit,
    onRestartApp: () -> Unit,
) {
    var deepLink by rememberSaveable { mutableStateOf(DEFAULT_DEEP_LINK) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HilingualTheme.colors.white)
            .systemBarsPadding()
            .imePadding(),
    ) {
        TitleCenterAlignedTopAppBar(title = "개발자 모드")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            SectionTitle("정보 (누르면 복사)")
            CopyItem("서버 주소 (테스트)", uiState.baseUrl, onCopy)
            CopyItem("액세스 토큰", uiState.accessToken, onCopy)
            CopyItem("리프레시 토큰", uiState.refreshToken, onCopy)
            CopyItem("FCM 토큰", uiState.fcmToken, onCopy)
            CopyItem("유저 ID", uiState.userId, onCopy)
            CopyItem("기기 UUID", uiState.deviceUuid, onCopy)
            CopyItem("앱 버전", uiState.appVersion, onCopy)
            CopyItem("기기", uiState.deviceName, onCopy)
            CopyItem("Android 버전", uiState.osVersion, onCopy)

            SectionTitle("화면")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DevToolsItem(
                    title = "컴포저블 이름 표시",
                    description = "화면 이름과 터치한 컴포넌트 이름을 표시합니다. 바꾸면 앱이 재시작됩니다.",
                    onClick = { onComposableNameVisibleChange(!uiState.isComposableNameVisible) },
                    modifier = Modifier.weight(1f),
                )
                HilingualBasicToggleSwitch(
                    isChecked = uiState.isComposableNameVisible,
                    onCheckedChange = onComposableNameVisibleChange,
                )
            }

            SectionTitle("세션")
            DevToolsItem(
                title = "액세스 토큰 망가뜨리기",
                description = "다음 요청에서 토큰 재발급을 유도합니다.",
                onClick = onCorruptAccessToken,
            )
            DevToolsItem(
                title = "리프레시 토큰 망가뜨리기",
                description = "액세스 토큰까지 망가뜨리면 다음 요청에서 세션 만료를 유도합니다.",
                onClick = onCorruptRefreshToken,
            )

            SectionTitle("딥링크")
            HilingualBasicTextField(
                value = deepLink,
                onValueChanged = { deepLink = it },
                placeholder = DEFAULT_DEEP_LINK,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            DevToolsItem(
                title = "딥링크 실행",
                description = "로그인한 상태에서만 이동합니다.",
                onClick = { onOpenDeepLink(deepLink) },
            )

            SectionTitle("알림 (푸시에는 위 딥링크가 담깁니다)")
            DevPushType.entries.forEach { type ->
                DevToolsItem(
                    title = "푸시: ${type.value}",
                    onClick = { onSendPush(type, deepLink) },
                )
            }
            DevToolsItem(title = "리마인드 알림", onClick = onSendReminder)

            SectionTitle("노출 기록 초기화")
            DevToolsItem(title = "스플래시 온보딩", onClick = onResetSplashOnboarding)
            DevToolsItem(title = "홈 온보딩", onClick = onResetHomeOnboarding)
            DevToolsItem(title = "알림 팝업", onClick = onResetNotificationDialog)
            DevToolsItem(
                title = "기록 살리기 모달",
                description = "매월 마지막 7일 등 노출 조건은 그대로 적용됩니다.",
                onClick = onResetRecoveryReminder,
            )
            DevToolsItem(title = "앱 재시작", onClick = onRestartApp)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = HilingualTheme.typography.bodySB14,
        color = HilingualTheme.colors.hilingualOrange,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun CopyItem(title: String, value: String?, onCopy: (String, String) -> Unit) {
    DevToolsItem(
        title = title,
        description = value ?: "없음",
        isEnabled = value != null,
        onClick = { value?.let { onCopy(title, it) } },
    )
}

@Composable
private fun DevToolsItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    isEnabled: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = isEnabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = title,
            style = HilingualTheme.typography.bodyM16,
            color = HilingualTheme.colors.black,
        )
        if (description != null) {
            Text(
                text = description,
                style = HilingualTheme.typography.captionR12,
                color = HilingualTheme.colors.gray500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

private fun Context.copyToClipboard(label: String, value: String) {
    getSystemService<ClipboardManager>()?.setPrimaryClip(ClipData.newPlainText(label, value))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) showToast("$label 복사됨")
}

private fun Context.openDeepLink(deepLink: String) {
    val intent = Intent(Intent.ACTION_VIEW, deepLink.trim().toUri())
        .setPackage(packageName)
        .addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP,
        )
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        showToast("열 수 없는 딥링크입니다.")
    }
}

private fun Context.runIfNotificationEnabled(action: () -> Unit) {
    if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
        action()
    } else {
        showToast("알림 권한을 허용해 주세요.")
    }
}
