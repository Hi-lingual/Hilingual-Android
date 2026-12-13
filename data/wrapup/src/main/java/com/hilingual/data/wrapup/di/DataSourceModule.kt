package com.hilingual.data.wrapup.di

import com.hilingual.data.wrapup.datasource.WrapUpRemoteDataSource
import com.hilingual.data.wrapup.datasourceimpl.WrapUpRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataSourceModule {
    @Binds
    @Singleton
    abstract fun bindsWrapUpRemoteDataSource(impl: WrapUpRemoteDataSourceImpl): WrapUpRemoteDataSource
}
