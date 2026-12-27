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
    val errorMessage:String? = null
)