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
package com.hilingual.core.network.di

import com.hilingual.core.network.BuildConfig
import com.hilingual.core.network.BuildConfig.BASE_URL
import com.hilingual.core.network.auth.AuthInterceptor
import com.hilingual.core.network.auth.TokenAuthenticator
import com.hilingual.core.network.di.qualifier.LongTimeoutClient
import com.hilingual.core.network.di.qualifier.NoAuthClient
import com.hilingual.core.network.di.qualifier.RefreshClient
import com.hilingual.core.network.timezone.TimezoneInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            prettyPrint = true
        }

    @Provides
    @Singleton
    fun provideJsonConverter(json: Json): Converter.Factory =
        json.asConverterFactory("application/json".toMediaType())

    @Provides
    @Singleton
    fun provideLoggingInterceptor(json: Json): HttpLoggingInterceptor {
        if (BuildConfig.DEBUG) {
            return HttpLoggingInterceptor(createSmartLogger(json)).apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
        }
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        }
    }

    private fun createSmartLogger(json: Json) = HttpLoggingInterceptor.Logger { message ->
        val log = if (isPotentialJson(message)) prettyPrintJson(json, message) else message
        Timber.tag("okhttp").d(log)
    }

    private fun isPotentialJson(message: String): Boolean {
        val trimmed = message.trim()
        return trimmed.startsWith("{") || trimmed.startsWith("[")
    }

    private fun prettyPrintJson(json: Json, message: String): String = runCatching {
        val jsonElement = json.decodeFromString(JsonElement.serializer(), message)
        json.encodeToString(JsonElement.serializer(), jsonElement)
    }.getOrElse { message }

    @Provides
    @Singleton
    fun provideDefaultOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor,
        timezoneInterceptor: TimezoneInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(timezoneInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .callTimeout(30.seconds)
        .build()

    @Provides
    @Singleton
    @NoAuthClient
    fun provideLoginOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        timezoneInterceptor: TimezoneInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(timezoneInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        timezoneInterceptor: TimezoneInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(timezoneInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    @LongTimeoutClient
    fun provideLongTimeoutOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor,
        timezoneInterceptor: TimezoneInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(timezoneInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .connectTimeout(60.seconds)
        .readTimeout(60.seconds)
        .writeTimeout(60.seconds)
        .callTimeout(180.seconds)
        .build()

    @Provides
    @Singleton
    fun provideDefaultRetrofit(
        client: OkHttpClient,
        factory: Converter.Factory,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(factory)
            .build()

    @Provides
    @Singleton
    @NoAuthClient
    fun provideLoginRetrofit(
        @NoAuthClient client: OkHttpClient,
        factory: Converter.Factory,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(factory)
            .build()

    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshRetrofit(
        @RefreshClient client: OkHttpClient,
        factory: Converter.Factory,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(factory)
            .build()

    @Provides
    @Singleton
    @LongTimeoutClient
    fun provideLongTimeoutRetrofit(
        @LongTimeoutClient client: OkHttpClient,
        factory: Converter.Factory,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(factory)
            .build()
}
