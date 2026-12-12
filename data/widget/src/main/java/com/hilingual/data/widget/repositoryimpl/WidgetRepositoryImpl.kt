/*
 * Copyright 2026 The Hilingual Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hilingual.data.widget.repositoryimpl

import android.os.SystemClock
import com.hilingual.core.common.di.qualifier.ApplicationScope
import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.core.common.util.toIsoDate
import com.hilingual.core.network.auth.TokenProvider
import com.hilingual.data.widget.datasource.WidgetLocalDataSource
import com.hilingual.data.widget.datasource.WidgetRemoteDataSource
import com.hilingual.data.widget.model.WidgetStreakModel
import com.hilingual.data.widget.model.WidgetTopicModel
import com.hilingual.data.widget.model.toModel
import com.hilingual.data.widget.repository.WidgetRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class WidgetRepositoryImpl @Inject constructor(
    private val widgetRemoteDataSource: WidgetRemoteDataSource,
    private val widgetLocalDataSource: WidgetLocalDataSource,
    private val tokenProvider: TokenProvider,
    @ApplicationScope private val scope: CoroutineScope,
) : WidgetRepository {
    private val lock = Any()
    private val cacheMutex = Mutex()
    private var generation = 0
    private var topicRequest: SharedRequest<WidgetTopicModel>? = null
    private var streakRequest: SharedRequest<WidgetStreakModel>? = null

    override suspend fun isLoggedIn(): Boolean =
        !tokenProvider.getAccessToken().isNullOrBlank()

    override suspend fun getTopic(date: LocalDate): Result<WidgetTopicModel> {
        val request = synchronized(lock) {
            topicRequest?.takeIf { request -> request.canReuse(date) }
                ?: run {
                    val requestGeneration = generation
                    SharedRequest(date, scope.async { loadTopic(date, requestGeneration) })
                        .also { request -> topicRequest = request }
                }
        }
        return request.result.await()
    }

    private suspend fun loadTopic(date: LocalDate, requestGeneration: Int): Result<WidgetTopicModel> {
        val remoteResult = suspendRunCatching {
            widgetRemoteDataSource.getTopic(date = date.toIsoDate()).data!!.toModel()
        }

        remoteResult.getOrNull()?.let { topic ->
            saveIfCurrent(requestGeneration) { widgetLocalDataSource.saveTopic(topic) }
            return remoteResult
        }

        val cachedTopic = suspendRunCatching { widgetLocalDataSource.getTopic(date) }.getOrNull()
        return cachedTopic?.let(Result.Companion::success) ?: remoteResult
    }

    override suspend fun getStreak(date: LocalDate): Result<WidgetStreakModel> {
        val request = synchronized(lock) {
            streakRequest?.takeIf { request -> request.canReuse(date) }
                ?: run {
                    val requestGeneration = generation
                    SharedRequest(date, scope.async { loadStreak(date, requestGeneration) })
                        .also { request -> streakRequest = request }
                }
        }
        return request.result.await()
    }

    private suspend fun loadStreak(date: LocalDate, requestGeneration: Int): Result<WidgetStreakModel> {
        val remoteResult = suspendRunCatching {
            check(isLoggedIn())
            widgetRemoteDataSource.getStreak(date = date.toIsoDate()).data!!.toModel()
        }

        remoteResult.getOrNull()?.let { streak ->
            saveIfCurrent(requestGeneration) { widgetLocalDataSource.saveStreak(streak) }
            return remoteResult
        }

        val cachedStreak = suspendRunCatching { widgetLocalDataSource.getStreak(date) }.getOrNull()
        return cachedStreak?.let(Result.Companion::success) ?: remoteResult
    }

    override suspend fun clearCache() {
        cacheMutex.withLock {
            synchronized(lock) {
                generation++
                topicRequest = null
                streakRequest = null
            }
            widgetLocalDataSource.clear()
        }
    }

    private suspend fun saveIfCurrent(requestGeneration: Int, save: suspend () -> Unit) {
        cacheMutex.withLock {
            if (!isCurrent(requestGeneration)) return
            suspendRunCatching { save() }
        }
    }

    private fun isCurrent(requestGeneration: Int): Boolean =
        synchronized(lock) { generation == requestGeneration }

    private class SharedRequest<T>(
        private val date: LocalDate,
        val result: Deferred<Result<T>>,
    ) {
        @Volatile
        private var completedAtMillis: Long? = null

        init {
            result.invokeOnCompletion { completedAtMillis = SystemClock.elapsedRealtime() }
        }

        fun canReuse(requestDate: LocalDate): Boolean {
            if (date != requestDate) return false
            val completedAt = completedAtMillis ?: return true
            return SystemClock.elapsedRealtime() - completedAt <= REQUEST_DEDUPLICATION_WINDOW_MILLIS
        }
    }

    private companion object {
        const val REQUEST_DEDUPLICATION_WINDOW_MILLIS = 2_000L
    }
}
