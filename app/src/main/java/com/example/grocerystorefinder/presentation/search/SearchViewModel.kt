package com.example.grocerystorefinder.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.domain.repository.CurrentStateProvider
import com.example.grocerystorefinder.domain.repository.NetworkMonitor
import com.example.grocerystorefinder.domain.repository.NetworkStatus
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
    private val currentState: CurrentStateProvider,
    private val networkMonitor: NetworkMonitor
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
    private var locateJob: Job? = null

    // true once extra pages are loading, so new stores go at the end of the list
    private var appendNewStores = false

    // true when nothing is selected or remembered, such as the first time the app opens
    val needsCurrentState: Boolean
        get() = _uiState.value.stateCode.isBlank() && selectedState.getLastCountry() == null

    // Must stay below the properties above, because it uses them
    init {
        val country = selectedState.getLastCountry() ?: Country.UNITED_STATES
        _uiState.update { it.copy(country = country) }
        selectedState.getLastState(country)?.let { onStateSelected(it) }
        watchNetwork()
    }

    private fun watchNetwork() {
        viewModelScope.launch {
            networkMonitor.status.collect { status ->
                _uiState.update { it.copy(isOffline = status == NetworkStatus.OFFLINE) }
                // back online: load what couldn't be loaded before
                if (status != NetworkStatus.OFFLINE && _uiState.value.loadFailed) onRetry()
            }
        }
    }

    // called when the user taps "Try again"
    fun onRetry() {
        search(debounce = false)
    }

    // called whenever user types in text box
    fun onQueryChange(newQuery:String){
        _uiState.update { it.copy(query = newQuery) }
        search()
    }

    private fun search(debounce: Boolean = true) {
        val country = _uiState.value.country
        val state = _uiState.value.stateCode
        val query = _uiState.value.query

        // show what's already saved on device immediately
        // collect keeps listening, so the list updates when new data
        // is saved
        loadMoreJob?.cancel()
        appendNewStores = false
        _uiState.update {
            it.copy(noResults = false, loadFailed = false, isLoadingMore = false, nextOffset = null)
        }
        cacheJob?.cancel()
        cacheJob = viewModelScope.launch {
            searchStores(country, state, query).collect { stores ->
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
            val result = refreshStores(country, state, query)
            // read the saved results now, so "no results" isn't decided from an outdated list
            val stores = searchStores(country, state, query).first()
            _uiState.update {
                it.copy(
                    stores = stores,
                    isRefreshing = false,
                    nextOffset = result.getOrNull(),
                    noResults = state.isNotBlank() && result.isSuccess && stores.isEmpty(),
                    loadFailed = result.isFailure,
                    // the screen has its own messages for being offline or having nothing saved
                    errorMessage = if (result.isFailure && !it.isOffline && stores.isNotEmpty()){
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
            val result =
                refreshStores(current.country, current.stateCode, current.query, offset)
            val saved =
                searchStores(current.country, current.stateCode, current.query).first()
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

    // called when the user picks a country. Goes back to the last state they used there, if any
    fun onCountrySelected(country: Country) {
        if (country == _uiState.value.country) return
        stopLocating()
        selectedState.saveLastCountry(country)
        _uiState.update {
            it.copy(
                country = country,
                stateCode = selectedState.getLastState(country).orEmpty(),
                stores = emptyList()
            )
        }
        search(debounce = false)
    }

    // called when the user picks a state in the current country (for example "GA")
    fun onStateSelected(newStateCode: String) {
        stopLocating()
        val country = _uiState.value.country
        _uiState.update { it.copy(stateCode = newStateCode) }
        selectedState.saveLastCountry(country)
        selectedState.saveLastState(country, newStateCode)
        search(debounce = false)
    }

    // called once the user allows location, to select the country and state they are in
    fun onLocationAllowed() {
        if (!needsCurrentState || _uiState.value.isLocating) return
        _uiState.update { it.copy(isLocating = true) }
        locateJob = viewModelScope.launch {
            val region = currentState.currentRegion()
            _uiState.update { it.copy(isLocating = false) }
            if (region != null) {
                _uiState.update { it.copy(country = region.country) }
                onStateSelected(region.regionCode)
            } else {
                _uiState.update {
                    it.copy(errorMessage = "Couldn't find your location. Please make a selection")
                }
            }
        }
    }

    // the user's own choice wins over the location lookup
    private fun stopLocating() {
        locateJob?.cancel()
        _uiState.update { it.copy(isLocating = false) }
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
