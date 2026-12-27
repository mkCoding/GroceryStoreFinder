package com.example.grocerystorefinder.domain.usecase

import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.domain.repository.StoreRepository
import jakarta.inject.Inject


/** Loads one store for the details screen. */
class GetStoreDetailsUseCase @Inject constructor(
    private val repository: StoreRepository
) {
    suspend operator fun invoke(id: String): Store? = repository.getStore(id)
}