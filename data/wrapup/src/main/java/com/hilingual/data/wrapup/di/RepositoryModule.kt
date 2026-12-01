package com.hilingual.data.wrapup.di

import com.hilingual.data.wrapup.repository.WrapUpRepository
import com.hilingual.data.wrapup.repositoryimpl.WrapUpRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindsWrapUpRepository(impl: WrapUpRepositoryImpl): WrapUpRepository
}
