/*
 * Copyright 2025 The Hilingual Project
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
package com.hilingual.core.network.auth

import com.hilingual.core.common.app.SessionManager
import com.hilingual.core.network.constant.AUTHORIZATION
import com.hilingual.core.network.constant.BEARER
import dagger.Lazy
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import timber.log.Timber

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val tokenRefreshService: TokenRefreshService,
    private val sessionManager: Lazy<SessionManager>,
) : Authenticator {

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        val requestToken = response.request.header(AUTHORIZATION) ?: return null
        if (response.responseCount() > MAX_AUTH_ATTEMPTS) return null

        return runBlocking {
            mutex.withLock { reauthenticate(response.request, requestToken) }
        }
    }

    private suspend fun reauthenticate(request: Request, requestToken: String): Request? {
        Timber.d("인증 필요. 요청 토큰: $requestToken")

        val currentToken = tokenProvider.getAccessToken() ?: return null
        if (requestToken != "$BEARER $currentToken") {
            Timber.d("토큰 이미 갱신됨. 새 토큰으로 재시도")
            return request.withAccessToken(currentToken)
        }

        val refreshToken = tokenProvider.getRefreshToken() ?: run {
            Timber.d("리프레시 토큰 없음. 세션 종료.")
            return expireSession()
        }

        Timber.d("토큰 재발급 시도.")
        return tokenRefreshService.refreshToken(refreshToken).fold(
            onSuccess = { (newAccessToken, _) ->
                Timber.d("토큰 재발급 성공. 요청 재시도.")
                request.withAccessToken(newAccessToken)
            },
            onFailure = { throwable ->
                if (throwable is IOException) {
                    Timber.d(throwable, "토큰 재발급 네트워크 실패. 세션 유지.")
                    null
                } else {
                    Timber.d(throwable, "토큰 재발급 실패. 세션 종료.")
                    expireSession()
                }
            },
        )
    }

    private suspend fun expireSession(): Request? {
        tokenProvider.clearTokens()
        sessionManager.get().endSession()
        return null
    }

    private fun Request.withAccessToken(accessToken: String): Request =
        newBuilder()
            .header(AUTHORIZATION, "$BEARER $accessToken")
            .build()

    private fun Response.responseCount(): Int =
        generateSequence(this) { it.priorResponse }.count()

    private companion object {
        const val MAX_AUTH_ATTEMPTS = 2
    }
}
