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
package com.hilingual.data.config.repositoryimpl

import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.config.datasource.ConfigRemoteDataSource
import com.hilingual.data.config.model.AppVersionInfo
import com.hilingual.data.config.model.WrapUpConfigModel
import com.hilingual.data.config.repository.ConfigRepository
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest

internal class ConfigRepositoryImpl @Inject constructor(
    private val configRemoteDataSource: ConfigRemoteDataSource,
) : ConfigRepository {
    override suspend fun getAppVersionInfo(): Result<AppVersionInfo> =
        suspendRunCatching {
            configRemoteDataSource.getAppVersionInfo()
        }

    override suspend fun getActivatedWrapUpConfig(): Result<WrapUpConfigModel> =
        suspendRunCatching { configRemoteDataSource.getActivatedWrapUpConfig() }

    override suspend fun refreshWrapUpConfig(): Result<WrapUpConfigModel> =
        suspendRunCatching { configRemoteDataSource.refreshWrapUpConfig() }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeWrapUpVisibility(): Flow<Boolean> = configRemoteDataSource.observeWrapUpConfig()
        .distinctUntilChanged()
        .transformLatest { config ->
            var now = Instant.now()
            emit(config.isVisibleAt(now))
            while (true) {
                val nextChange = config.nextVisibilityChangeAfter(now) ?: break
                delay(Duration.between(now, nextChange).toMillis() + 1)
                now = Instant.now()
                emit(config.isVisibleAt(now))
            }
        }.distinctUntilChanged()
}
