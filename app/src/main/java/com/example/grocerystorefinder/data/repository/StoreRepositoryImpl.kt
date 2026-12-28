package com.example.grocerystorefinder.data.repository

import com.example.grocerystorefinder.data.local.StoreDao
import com.example.grocerystorefinder.data.mapper.toDomain
import com.example.grocerystorefinder.data.mapper.toEntities
import com.example.grocerystorefinder.data.remote.GeoapifyApi
import com.example.grocerystorefinder.data.remote.StateFilterProvider
import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.domain.repository.StoreRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException


class StoreRepositoryImpl @Inject constructor(
    private val api: GeoapifyApi,
    private val dao: StoreDao,
    private val stateFilterProvider: StateFilterProvider
) : StoreRepository {

    override fun searchStores(
        country: Country,
        stateCode: String,
        query: String
    ): Flow<List<Store>> =
        dao.searchByNameInState(country.code, stateCode.uppercase(), query.trim())
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun refreshStores(
        country: Country,
        stateCode: String,
        query: String,
        offset: Int
    ): Result<Int?> =
        try {
            val code = stateCode.uppercase()
            val response = api.searchPlaces(
                name = query.trim().ifBlank { null },
                filter = stateFilterProvider.filterFor(country, code),
                limit = PAGE_SIZE,
                offset = offset
            )
            dao.insertAll(response.toEntities(country = country, requestedStateCode = code))
            // a full page means there may be more after it
            val isFullPage = response.features.orEmpty().size >= PAGE_SIZE
            Result.success(if (isFullPage) offset + PAGE_SIZE else null)
        } catch (e: CancellationException) {
            throw e   // never swallow coroutine cancellation
        } catch (e: Exception) {
            Result.failure(e)   // offline / 429 / parsing: caller keeps showing the cache
        }

    override suspend fun getStore(id: String): Store? =
        dao.getById(id)?.toDomain()

    private companion object {
        const val PAGE_SIZE = 500   // most Geoapify allows per request
    }
}