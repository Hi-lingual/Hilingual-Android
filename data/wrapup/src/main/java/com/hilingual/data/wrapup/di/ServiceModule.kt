package com.hilingual.data.wrapup.di

import com.hilingual.data.wrapup.service.WrapUpService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    @Provides
    @Singleton
    fun provideWrapUpService(retrofit: Retrofit): WrapUpService = retrofit.create(WrapUpService::class.java)
}
