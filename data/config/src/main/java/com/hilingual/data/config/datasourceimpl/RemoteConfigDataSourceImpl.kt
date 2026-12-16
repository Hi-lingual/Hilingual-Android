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
package com.hilingual.data.config.datasourceimpl

import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.hilingual.core.common.constant.STABLE_VERSION
import com.hilingual.core.common.extension.onLogFailure
import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.config.constant.KEY_LATEST_VERSION
import com.hilingual.data.config.constant.KEY_MIN_FORCE_VERSION
import com.hilingual.data.config.constant.KEY_WRAPUP_END_AT
import com.hilingual.data.config.constant.KEY_WRAPUP_START_AT
import com.hilingual.data.config.datasource.ConfigRemoteDataSource
import com.hilingual.data.config.model.AppVersion
import com.hilingual.data.config.model.AppVersionInfo
import com.hilingual.data.config.model.WrapUpConfigModel
import com.hilingual.data.config.model.toWrapUpInstantOrNull
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import timber.log.Timber

internal class RemoteConfigDataSourceImpl @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
) : ConfigRemoteDataSource {

    private val fetchMutex = Mutex()

    override suspend fun getAppVersionInfo(): AppVersionInfo {
        refresh()

        val minForceVersionStr = remoteConfig.getString(KEY_MIN_FORCE_VERSION)
            .takeIf { it.isNotBlank() } ?: STABLE_VERSION
        val latestVersionStr = remoteConfig.getString(KEY_LATEST_VERSION)
            .takeIf { it.isNotBlank() } ?: STABLE_VERSION

        return AppVersionInfo(
            minForceVersion = AppVersion(minForceVersionStr),
            latestVersion = AppVersion(latestVersionStr),
        )
    }

    override suspend fun getActivatedWrapUpConfig(): WrapUpConfigModel {
        remoteConfig.ensureInitialized().await()
        return readWrapUpConfig()
    }

    override suspend fun refreshWrapUpConfig(): WrapUpConfigModel {
        refresh()
        return readWrapUpConfig()
    }

    override fun observeWrapUpConfig(): Flow<WrapUpConfigModel> = callbackFlow {
        trySend(readWrapUpConfig())
        val registration = remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                if (configUpdate.updatedKeys.none {
                        it in WRAP_UP_CONFIG_KEYS
                    }
                ) {
                    return
                }
                launch {
                    suspendRunCatching {
                        remoteConfig.activate().await()
                        readWrapUpConfig()
                    }.onSuccess { trySend(it) }.onLogFailure { }
                }
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Timber.e(error)
            }
        })
        launch {
            suspendRunCatching { refreshWrapUpConfig() }.onSuccess { trySend(it) }.onLogFailure { }
        }
        awaitClose { registration.remove() }
    }

    private fun readWrapUpConfig() = WrapUpConfigModel(
        startAt = remoteConfig.getString(KEY_WRAPUP_START_AT).toWrapUpInstantOrNull(),
        endAt = remoteConfig.getString(KEY_WRAPUP_END_AT).toWrapUpInstantOrNull(),
    )

    private suspend fun refresh() = fetchMutex.withLock { remoteConfig.fetchAndActivate().await() }
}

private val WRAP_UP_CONFIG_KEYS = setOf(
    KEY_WRAPUP_START_AT,
    KEY_WRAPUP_END_AT,
)
