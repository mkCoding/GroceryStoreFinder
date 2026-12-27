package com.example.grocerystorefinder.domain.usecase

import com.example.grocerystorefinder.domain.repository.StoreRepository
import javax.inject.Inject

/** Fetches fresh results from the API into the cache. */
class RefreshStoresUseCase @Inject constructor(
    private val repository: StoreRepository
) {
    suspend operator fun invoke(stateCode: String, query: String): Result<Unit> {
        val trimmed = query.trim()
        // Fetch all stores when query is blank; skip 1–2 letter API calls while typing.
        if (stateCode.isBlank() || (trimmed.isNotEmpty() && trimmed.length < MIN_QUERY_LENGTH)) {
            return Result.success(Unit)
        }
        return repository.refreshStores(stateCode, trimmed)
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}