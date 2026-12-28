package com.example.grocerystorefinder.domain.usecase

import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.domain.repository.StoreRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Observes cached stores for a state, filtered by name. */
class SearchStoresUseCase @Inject constructor(
    private val repository: StoreRepository
) {
    operator fun invoke(country: Country, stateCode: String, query: String): Flow<List<Store>> {
        if (stateCode.isBlank()) return flowOf(emptyList())
        return repository.searchStores(country, stateCode, query)
    }
}