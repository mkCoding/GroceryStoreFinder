package com.example.grocerystorefinder.presentation.search

import com.example.grocerystorefinder.data.remote.dto.FeatureModel
import com.example.grocerystorefinder.data.remote.dto.PlacesResponseModel
import com.example.grocerystorefinder.domain.model.Store
import java.util.Objects

data class SearchUIState (
    val query:String = "",
    val stateCode:String = "",
    val stores:List<Store> = emptyList(),
    val isRefreshing:Boolean = false,
    // true while finding the user's current state
    val isLocating:Boolean = false,
    // true only after a search finished successfully with nothing to show
    val noResults:Boolean = false,
    val isLoadingMore:Boolean = false,
    // where the next page starts, or null when there are no more pages
    val nextOffset:Int? = null,
    val errorMessage:String? = null
)