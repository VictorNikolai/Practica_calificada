package com.vhuarcaya.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vhuarcaya.myapplication.FlightSearchApplication
import com.vhuarcaya.myapplication.data.model.Airport
import com.vhuarcaya.myapplication.data.model.Flight
import com.vhuarcaya.myapplication.data.repository.FlightRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

sealed class UiState {
    object Initial : UiState()
    object Loading : UiState()
    data class ShowingSuggestions(val airports: List<Airport>) : UiState()
    data class ShowingFlights(
        val departureAirport: Airport,
        val flights: List<Flight>
    ) : UiState()
    data class ShowingFavorites(val favorites: List<Flight>) : UiState()
}

@OptIn(FlowPreview::class)
class FlightSearchViewModel(
    private val repository: FlightRepository
) : ViewModel() {

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private val _selectedAirport = MutableStateFlow<Airport?>(null)

    private val _uiState = MutableStateFlow<UiState>(UiState.Initial)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadSavedSearchText()

        viewModelScope.launch {
            searchText
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    handleSearchTextChange(query)
                }
        }
    }

    private fun loadSavedSearchText() {
        viewModelScope.launch {
            repository.savedSearchText.collect { savedText ->
                if (savedText.isNotEmpty() && _searchText.value.isEmpty()) {
                    _searchText.value = savedText
                }
            }
        }
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text

        viewModelScope.launch {
            repository.saveSearchText(text)
        }

        if (text.isEmpty()) {
            _selectedAirport.value = null
        }
    }

    private suspend fun handleSearchTextChange(query: String) {
        when {
            query.isEmpty() -> {
                showFavorites()
            }
            _selectedAirport.value == null -> {
                android.util.Log.d("FlightSearch", "Buscando: $query")
                showAirportSuggestions(query)
            }
        }
    }

    private suspend fun showAirportSuggestions(query: String) {
        repository.searchAirports(query).collect { airports ->
            android.util.Log.d("FlightSearch", "Resultados encontrados: ${airports.size}")
            airports.forEach { airport ->
                android.util.Log.d("FlightSearch", "- ${airport.iataCode} ${airport.name}")
            }
            _uiState.value = UiState.ShowingSuggestions(airports)
        }
    }

    fun onAirportSelected(airport: Airport) {
        _selectedAirport.value = airport
        _searchText.value = airport.iataCode

        viewModelScope.launch {
            repository.saveSearchText(airport.iataCode)
            showFlights(airport)
        }
    }

    private suspend fun showFlights(airport: Airport) {
        _uiState.value = UiState.Loading

        repository.getFlightsFromAirport(airport.iataCode).collect { flights ->
            _uiState.value = UiState.ShowingFlights(
                departureAirport = airport,
                flights = flights
            )
        }
    }

    private suspend fun showFavorites() {
        repository.getAllFavoriteFlights().collect { favorites ->
            _uiState.value = if (favorites.isEmpty()) {
                UiState.Initial
            } else {
                UiState.ShowingFavorites(favorites)
            }
        }
    }

    fun toggleFavorite(flight: Flight) {
        viewModelScope.launch {
            if (flight.isFavorite) {
                repository.removeFavorite(flight.departureCode, flight.destinationCode)
            } else {
                repository.addFavorite(flight.departureCode, flight.destinationCode)
            }
        }
    }

    fun clearSearch() {
        _searchText.value = ""
        _selectedAirport.value = null

        viewModelScope.launch {
            repository.clearSearchText()
            showFavorites()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as FlightSearchApplication)
                FlightSearchViewModel(application.repository)
            }
        }
    }
}