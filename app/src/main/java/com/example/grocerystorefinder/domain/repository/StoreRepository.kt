package com.example.grocerystorefinder.domain.repository

import com.example.grocerystorefinder.domain.model.Store
import kotlinx.coroutines.flow.Flow

interface StoreRepository{

    /*
    Emits matches from local cache; updates automatically when the cache
     */

    fun searchStores(stateCode:String, query: String): Flow<List<Store>>

    // fetches fresh results from the API and saves them to cache
    suspend fun refreshStores(stateCode:String, query:String):Result<Unit>
    suspend fun getStore(id:String):Store?


}