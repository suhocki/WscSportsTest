package com.example.wscsportstest.di

import com.example.wscsportstest.data.repository.WscRepository
import com.example.wscsportstest.data.repository.WscRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWscRepository(
        wscRepositoryImpl: WscRepositoryImpl
    ): WscRepository
}
