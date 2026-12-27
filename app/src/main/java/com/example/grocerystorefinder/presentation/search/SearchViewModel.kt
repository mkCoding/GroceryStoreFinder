package com.example.grocerystorefinder.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocerystorefinder.domain.usecase.RefreshStoresUseCase
import com.example.grocerystorefinder.domain.usecase.SearchStoresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchStores: SearchStoresUseCase,
    private val refreshStores: RefreshStoresUseCase
): ViewModel(){

    // Private, changeable copy of the screen state. Only this class can modify it
    private val _uiState = MutableStateFlow(SearchUIState())

    // Read-only version the screen observes
    val uiState: StateFlow<SearchUIState> = _uiState.asStateFlow()

    // Handles to the running background work, so old work can be cancelled
    // when user changes the search
    private var cacheJob:Job? = null
    private var refreshJob: Job? = null

    // called whenever user types in text box
    fun onQueryChange(newQuery:String){
        _uiState.update { it.copy(query = newQuery) }
        search()
    }

    private fun search(debounce: Boolean = true) {
        val state = _uiState.value.stateCode
        val query = _uiState.value.query

        // show what's already saved on device immediately
        // collect keeps listening, so the list updates when new data
        // is saved
        cacheJob?.cancel()
        cacheJob = viewModelScope.launch {
            searchStores(state, query).collect { stores ->
                _uiState.update { it.copy(stores = stores) }
            }
        }

        /*
         Step 2: after user stops typing, ask the API
         for fresh results

         If they type again within 500ms, this job is cancelled and restarted
         trigger step 1's collector to show them
         */
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            if (debounce) delay(500.milliseconds)
            _uiState.update { it.copy(isRefreshing = true) }
            val result = refreshStores(state,query)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    errorMessage = if (result.isFailure){
                        "Couldn't update. Showing saved results"
                    }else{
                        null
                    }
                )
            }
        }
    }

    // called when the user picks a state (for example "GA")
    fun onStateSelected(newStateCode: String) {
        _uiState.update { it.copy(stateCode = newStateCode) }
        search(debounce = false)
    }

    // called after the screen has shown the error message, so it isn't shown again
    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }




}