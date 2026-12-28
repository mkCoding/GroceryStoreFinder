package com.example.grocerystorefinder.domain.repository

import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.Store
import kotlinx.coroutines.flow.Flow

interface StoreRepository{

    /*
    Emits matches from local cache; updates automatically when the cache
     */

    fun searchStores(country:Country, stateCode:String, query: String): Flow<List<Store>>

    // fetches one page of fresh results from the API, starting at offset, and saves them to cache.
    // Returns the offset of the next page, or null when there are no more
    suspend fun refreshStores(country:Country, stateCode:String, query:String, offset:Int = 0):Result<Int?>
    suspend fun getStore(id:String):Store?


}