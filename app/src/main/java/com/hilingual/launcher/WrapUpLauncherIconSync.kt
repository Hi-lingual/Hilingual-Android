package com.hilingual.launcher

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.config.model.WrapUpConfigModel
import com.hilingual.data.config.repository.ConfigRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

@Singleton
internal class WrapUpLauncherIconSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val configRepository: ConfigRepository,
    private val launcherIconManager: LauncherIconManager,
) {
    private val dispatcher = Dispatchers.IO.limitedParallelism(1)

    fun start(scope: CoroutineScope) {
        scope.launch {
            val workManager = WorkManager.getInstance(context)
            workManager.cancelUniqueWork(LEGACY_WRAP_UP_START_WORK)
            var refreshOnStart = true
            ProcessLifecycleOwner.get().lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                configRepository.getActivatedWrapUpConfig()
                    .onSuccess { config -> applyOnForeground(config).onFailure(Timber::e) }
                    .onFailure(Timber::e)
                if (refreshOnStart) {
                    configRepository.refreshWrapUpConfig()
                        .onSuccess { config -> applyOnForeground(config).onFailure(Timber::e) }
                        .onFailure(Timber::e)
                    refreshOnStart = false
                }
            }
        }
    }

    private suspend fun applyOnForeground(config: WrapUpConfigModel): Result<Unit> = withContext(dispatcher) {
        val now = Instant.now()
        val active = config.isVisibleAt(now)
        val update = launcherIconManager.updateIcon(active)
        if (update.isFailure) return@withContext update
        if (active) {
            scheduleEnd(config, now, ExistingWorkPolicy.REPLACE)
        } else {
            suspendRunCatching<Unit> { WorkManager.getInstance(context).cancelUniqueWork(WRAP_UP_END_WORK).await() }
        }
    }

    suspend fun restoreAfterEnd(): Result<Unit> = configRepository.getActivatedWrapUpConfig().fold(
        onSuccess = { config ->
            withContext(dispatcher) {
                val now = Instant.now()
                if (config.isVisibleAt(now)) {
                    // The activated end may have moved since this work was enqueued.
                    scheduleEnd(config, now, ExistingWorkPolicy.APPEND_OR_REPLACE)
                } else {
                    launcherIconManager.updateIcon(useWrapUpIcon = false)
                }
            }
        },
        onFailure = { Result.failure(it) },
    )

    private suspend fun scheduleEnd(
        config: WrapUpConfigModel,
        now: Instant,
        policy: ExistingWorkPolicy,
    ): Result<Unit> = suspendRunCatching<Unit> {
        val end = config.nextVisibilityChangeAfter(now) ?: return@suspendRunCatching
        val request = OneTimeWorkRequestBuilder<WrapUpLauncherIconWorker>()
            .setInitialDelay(Duration.between(now, end).toMillis() + 1, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WRAP_UP_END_WORK, policy, request).await()
    }
}

private const val LEGACY_WRAP_UP_START_WORK = "wrap_up_launcher_start"
private const val WRAP_UP_END_WORK = "wrap_up_launcher_end"
