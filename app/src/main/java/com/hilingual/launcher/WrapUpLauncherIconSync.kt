package com.hilingual.launcher

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.hilingual.data.config.model.WrapUpConfigModel
import com.hilingual.data.config.repository.ConfigRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

@Singleton
internal class WrapUpLauncherIconSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val configRepository: ConfigRepository,
    private val launcherIconManager: LauncherIconManager,
) {
    private val syncMutex = Mutex()

    fun start(scope: CoroutineScope) {
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                scope.launch { sync().onFailure(Timber::e) }
            }
        })

        scope.launch {
            sync().onFailure(Timber::e)
            configRepository.observeWrapUpConfig().collectLatest { config ->
                sync().onFailure(Timber::e)
                var now = Instant.now()
                runCatching { scheduleBoundaries(config, now) }.onFailure(Timber::e)
                while (true) {
                    val boundary = config.nextVisibilityChangeAfter(now) ?: break
                    delay(delayUntil(now, boundary))
                    sync().onFailure(Timber::e)
                    now = Instant.now()
                }
            }
        }
    }

    suspend fun sync(): Result<Unit> = syncMutex.withLock {
        configRepository.getActivatedWrapUpConfig().fold(
            onSuccess = { config -> launcherIconManager.updateIcon(config.isVisibleAt(Instant.now())) },
            onFailure = { Result.failure(it) },
        )
    }

    private fun scheduleBoundaries(config: WrapUpConfigModel, now: Instant) {
        val next = config.nextVisibilityChangeAfter(now) ?: return
        if (config.isVisibleAt(now)) {
            scheduleSync(WRAP_UP_END_WORK, delayUntil(now, next))
        } else {
            scheduleSync(WRAP_UP_START_WORK, delayUntil(now, next))
            config.nextVisibilityChangeAfter(next)?.let { end ->
                scheduleSync(WRAP_UP_END_WORK, delayUntil(now, end))
            }
        }
    }

    private fun scheduleSync(workName: String, delayMillis: Long) {
        val request = OneTimeWorkRequestBuilder<WrapUpLauncherIconWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
    }

    private fun delayUntil(now: Instant, boundary: Instant): Long = Duration.between(now, boundary).toMillis() + 1
}

private const val WRAP_UP_START_WORK = "wrap_up_launcher_start"
private const val WRAP_UP_END_WORK = "wrap_up_launcher_end"
