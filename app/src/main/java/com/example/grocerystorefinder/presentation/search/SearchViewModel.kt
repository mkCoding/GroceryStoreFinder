package com.example.grocerystorefinder.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.domain.repository.CurrentStateProvider
import com.example.grocerystorefinder.domain.repository.SelectedStateRepository
import com.example.grocerystorefinder.domain.usecase.RefreshStoresUseCase
import com.example.grocerystorefinder.domain.usecase.SearchStoresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchStores: SearchStoresUseCase,
    private val refreshStores: RefreshStoresUseCase,
    private val selectedState: SelectedStateRepository,
    private val currentState: CurrentStateProvider
): ViewModel(){

    // Private, changeable copy of the screen state. Only this class can modify it
    private val _uiState = MutableStateFlow(SearchUIState())

    // Read-only version the screen observes
    val uiState: StateFlow<SearchUIState> = _uiState.asStateFlow()

    // Handles to the running background work, so old work can be cancelled
    // when user changes the search
    private var cacheJob:Job? = null
    private var refreshJob: Job? = null
    private var loadMoreJob: Job? = null

    // true once extra pages are loading, so new stores go at the end of the list
    private var appendNewStores = false

    // true when no state is selected or remembered, such as the first time the app opens
    val needsCurrentState: Boolean
        get() = _uiState.value.stateCode.isBlank()

    // Must stay below the properties above, because it uses them
    init {
        selectedState.getLastState()?.let { onStateSelected(it) }
    }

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
        loadMoreJob?.cancel()
        appendNewStores = false
        _uiState.update {
            it.copy(noResults = false, isLoadingMore = false, nextOffset = null)
        }
        cacheJob?.cancel()
        cacheJob = viewModelScope.launch {
            searchStores(state, query).collect { stores ->
                _uiState.update {
                    it.copy(
                        stores = if (appendNewStores) appendNew(it.stores, stores) else stores
                    )
                }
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
            // read the saved results now, so "no results" isn't decided from an outdated list
            val stores = searchStores(state, query).first()
            _uiState.update {
                it.copy(
                    stores = stores,
                    isRefreshing = false,
                    nextOffset = result.getOrNull(),
                    noResults = state.isNotBlank() && result.isSuccess && stores.isEmpty(),
                    errorMessage = if (result.isFailure){
                        "Couldn't update. Showing saved results"
                    }else{
                        null
                    }
                )
            }
        }
    }

    // called when the user scrolls near the end of the list
    fun onLoadMore() {
        val current = _uiState.value
        val offset = current.nextOffset ?: return
        if (current.isRefreshing || loadMoreJob?.isActive == true) return

        appendNewStores = true
        loadMoreJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            val result = refreshStores(current.stateCode, current.query, offset)
            val saved = searchStores(current.stateCode, current.query).first()
            _uiState.update {
                it.copy(
                    stores = appendNew(it.stores, saved),
                    isLoadingMore = false,
                    // keep the same offset after a failure, so scrolling back down retries it
                    nextOffset = if (result.isSuccess) result.getOrNull() else offset,
                    errorMessage = if (result.isFailure) "Couldn't load more stores" else null
                )
            }
        }
    }

    // called when the user picks a state (for example "GA")
    fun onStateSelected(newStateCode: String) {
        _uiState.update { it.copy(stateCode = newStateCode) }
        selectedState.saveLastState(newStateCode)
        search(debounce = false)
    }

    // called once the user allows location, to select the state they are in
    fun onLocationAllowed() {
        if (!needsCurrentState || _uiState.value.isLocating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true) }
            val code = currentState.currentStateCode()
            _uiState.update { it.copy(isLocating = false) }

            // the user may have picked a state while we were looking
            if (!needsCurrentState) return@launch
            if (code != null) {
                onStateSelected(code)
            } else {
                _uiState.update {
                    it.copy(errorMessage = "Couldn't find your state. Please select one")
                }
            }
        }
    }

    // called after the screen has shown the error message, so it isn't shown again
    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }




}

/** Keeps the stores already on screen in place and adds new ones at the end. */
internal fun appendNew(shown: List<Store>, latest: List<Store>): List<Store> {
    val latestById = latest.associateBy { it.id }
    val shownIds = shown.mapTo(HashSet()) { it.id }
    return shown.mapNotNull { latestById[it.id] } + latest.filter { it.id !in shownIds }
}
