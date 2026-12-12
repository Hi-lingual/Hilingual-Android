package com.hilingual.app

import com.hilingual.core.common.analytics.UserIdentityTracker
import com.hilingual.core.common.app.AppRestarter
import com.hilingual.core.common.app.SessionManager
import com.hilingual.core.common.di.qualifier.ApplicationScope
import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.core.common.widget.WidgetUpdater
import com.hilingual.data.auth.repository.AuthRepository
import com.hilingual.data.notification.repository.ReminderRepository
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import timber.log.Timber

@Singleton
class SessionManagerImpl @Inject constructor(
    private val authRepository: AuthRepository,
    private val userIdentityTracker: UserIdentityTracker,
    private val widgetUpdater: WidgetUpdater,
    private val reminderRepository: ReminderRepository,
    private val appRestarter: AppRestarter,
    @ApplicationScope private val scope: CoroutineScope,
) : SessionManager {
    private val isEnding = AtomicBoolean(false)

    override fun endSession() {
        if (!isEnding.compareAndSet(false, true)) return

        scope.launch {
            runCleanup("auth") { authRepository.clearSession() }
            runCleanup("user identity") { userIdentityTracker.clearUserId() }
            runCleanup("widget") { widgetUpdater.clearCache() }
            runCleanup("reminder") { reminderRepository.clearReminder().getOrThrow() }
            appRestarter.restartApp()
        }
    }

    private suspend fun runCleanup(name: String, cleanup: suspend () -> Unit) {
        suspendRunCatching { withTimeout(CLEANUP_TIMEOUT) { cleanup() } }
            .onFailure { Timber.e(it, "Session cleanup failed: $name") }
    }

    private companion object {
        val CLEANUP_TIMEOUT = 3.seconds
    }
}
