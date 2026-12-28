package com.example.grocerystorefinder.data.local

import android.content.Context
import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.repository.SelectedStateRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SelectedStateRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : SelectedStateRepository {

    private val prefs = context.getSharedPreferences("search_settings", Context.MODE_PRIVATE)

    override fun getLastCountry(): Country? =
        Country.fromCode(prefs.getString(KEY_LAST_COUNTRY, null))

    override fun saveLastCountry(country: Country) {
        prefs.edit().putString(KEY_LAST_COUNTRY, country.code).apply()
    }

    override fun getLastState(country: Country): String? =
        prefs.getString(stateKey(country), null)?.takeIf { it in country.regionNamesByCode }

    override fun saveLastState(country: Country, stateCode: String) {
        prefs.edit().putString(stateKey(country), stateCode).apply()
    }

    // The US keeps the original key, so a state saved before other countries were added still works
    private fun stateKey(country: Country): String =
        if (country == Country.UNITED_STATES) KEY_LAST_STATE else "${KEY_LAST_STATE}_${country.code}"

    private companion object {
        const val KEY_LAST_COUNTRY = "last_country"
        const val KEY_LAST_STATE = "last_state"
    }
}
