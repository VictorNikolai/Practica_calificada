package com.vhuarcaya.myapplication.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "search_preferences"
)

class SearchPreferences(private val context: Context) {

    companion object {
        private val SEARCH_TEXT_KEY = stringPreferencesKey("search_text")
    }

    val searchText: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[SEARCH_TEXT_KEY] ?: ""
        }

    suspend fun saveSearchText(searchText: String) {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_TEXT_KEY] = searchText
        }
    }

    suspend fun clearSearchText() {
        context.dataStore.edit { preferences ->
            preferences.remove(SEARCH_TEXT_KEY)
        }
    }
}