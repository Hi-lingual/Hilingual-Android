package com.hilingual.launcher

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

@HiltWorker
internal class WrapUpLauncherIconWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val iconSync: WrapUpLauncherIconSync,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = iconSync.restoreAfterEnd().fold(
        onSuccess = { Result.success() },
        onFailure = {
            Timber.e(it)
            Result.retry()
        },
    )
}
