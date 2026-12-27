package com.example.grocerystorefinder.di

import com.example.grocerystorefinder.data.remote.GeoapifyStateFilterProvider
import com.example.grocerystorefinder.data.remote.StateFilterProvider
import com.example.grocerystorefinder.data.repository.StoreRepositoryImpl
import com.example.grocerystorefinder.domain.repository.StoreRepository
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
    abstract fun bindStoreRepository(
        impl: StoreRepositoryImpl
    ): StoreRepository

    @Binds
    @Singleton
    abstract fun bindStateFilterProvider(
        impl: GeoapifyStateFilterProvider
    ): StateFilterProvider
}
