package com.example.grocerystorefinder.presentation.search

/** The text to show in place of the store cards, or null when there's nothing to say. */
internal fun listMessage(state: SearchUIState): String? {
    val region = state.country.regionWord
    return when {
        state.isLocating -> null   // a state may be about to be selected
        state.stateCode.isBlank() -> "Select a $region to see grocery stores"
        state.stores.isNotEmpty() -> null
        state.isOffline && (state.loadFailed || state.noResults) ->
            if (state.query.isBlank()) {
                "You're offline. Connect to the internet to load stores for this $region"
            } else {
                "You're offline, and no saved stores match your search"
            }
        state.loadFailed -> "Couldn't load stores. Check your connection and try again"
        state.noResults -> "No results found"
        else -> null
    }
}
