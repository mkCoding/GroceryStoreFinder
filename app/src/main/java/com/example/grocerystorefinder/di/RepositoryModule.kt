package com.example.grocerystorefinder.di

import com.example.grocerystorefinder.data.local.SelectedStateRepositoryImpl
import com.example.grocerystorefinder.data.remote.DeviceCurrentStateProvider
import com.example.grocerystorefinder.data.remote.DeviceNetworkMonitor
import com.example.grocerystorefinder.data.remote.GeoapifyStateFilterProvider
import com.example.grocerystorefinder.data.remote.StateFilterProvider
import com.example.grocerystorefinder.data.repository.StoreRepositoryImpl
import com.example.grocerystorefinder.domain.repository.CurrentStateProvider
import com.example.grocerystorefinder.domain.repository.NetworkMonitor
import com.example.grocerystorefinder.domain.repository.SelectedStateRepository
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

    @Binds
    @Singleton
    abstract fun bindSelectedStateRepository(
        impl: SelectedStateRepositoryImpl
    ): SelectedStateRepository

    @Binds
    @Singleton
    abstract fun bindCurrentStateProvider(
        impl: DeviceCurrentStateProvider
    ): CurrentStateProvider

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        impl: DeviceNetworkMonitor
    ): NetworkMonitor
}
