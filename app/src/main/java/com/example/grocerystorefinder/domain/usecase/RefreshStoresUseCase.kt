package com.example.grocerystorefinder.domain.usecase

import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.repository.StoreRepository
import javax.inject.Inject

/** Fetches a page of fresh results into the cache. Returns the next page's offset, or null if none. */
class RefreshStoresUseCase @Inject constructor(
    private val repository: StoreRepository
) {
    suspend operator fun invoke(
        country: Country,
        stateCode: String,
        query: String,
        offset: Int = 0
    ): Result<Int?> {
        val trimmed = query.trim()
        // Fetch all stores when query is blank; skip 1–2 letter API calls while typing.
        if (stateCode.isBlank() || (trimmed.isNotEmpty() && trimmed.length < MIN_QUERY_LENGTH)) {
            return Result.success(null)
        }
        return repository.refreshStores(country, stateCode, trimmed, offset)
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}