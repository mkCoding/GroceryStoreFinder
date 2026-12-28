package com.example.grocerystorefinder.data.local

import android.content.Context
import com.example.grocerystorefinder.domain.repository.SelectedStateRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SelectedStateRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : SelectedStateRepository {

    private val prefs = context.getSharedPreferences("search_settings", Context.MODE_PRIVATE)

    override fun getLastState(): String? = prefs.getString(KEY_LAST_STATE, null)

    override fun saveLastState(stateCode: String) {
        prefs.edit().putString(KEY_LAST_STATE, stateCode).apply()
    }

    private companion object {
        const val KEY_LAST_STATE = "last_state"
    }
}
