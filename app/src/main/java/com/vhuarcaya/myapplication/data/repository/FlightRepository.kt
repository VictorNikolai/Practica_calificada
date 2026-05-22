package com.vhuarcaya.myapplication.data.repository

import com.vhuarcaya.myapplication.data.dao.FlightDao
import com.vhuarcaya.myapplication.data.model.Airport
import com.vhuarcaya.myapplication.data.model.Favorite
import com.vhuarcaya.myapplication.data.model.Flight
import com.vhuarcaya.myapplication.data.preferences.SearchPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class FlightRepository(
    private val flightDao: FlightDao,
    private val searchPreferences: SearchPreferences
) {

    fun searchAirports(query: String): Flow<List<Airport>> {
        return flightDao.searchAirports(query)
    }

    suspend fun getAirportByCode(iataCode: String): Airport? {
        return flightDao.getAirportByCode(iataCode)
    }

    fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        return combine(
            flightDao.getDestinationAirports(departureCode),
            flightDao.getFavoriteRoutes()
        ) { destinations, favoriteRoutes ->
            destinations.map { destination ->
                val routeKey = "$departureCode-${destination.iataCode}"
                Flight(
                    departureCode = departureCode,
                    departureName = "",
                    destinationCode = destination.iataCode,
                    destinationName = destination.name,
                    isFavorite = routeKey in favoriteRoutes
                )
            }
        }
    }

    fun getAllFavoriteFlights(): Flow<List<Flight>> {
        return flightDao.getAllFavorites().map { favorites ->
            favorites.mapNotNull { favorite ->
                val departure = flightDao.getAirportByCode(favorite.departureCode)
                val destination = flightDao.getAirportByCode(favorite.destinationCode)

                if (departure != null && destination != null) {
                    Flight(
                        departureCode = departure.iataCode,
                        departureName = departure.name,
                        destinationCode = destination.iataCode,
                        destinationName = destination.name,
                        isFavorite = true
                    )
                } else {
                    null
                }
            }
        }
    }

    suspend fun addFavorite(departureCode: String, destinationCode: String) {
        val favorite = Favorite(
            departureCode = departureCode,
            destinationCode = destinationCode
        )
        flightDao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(departureCode: String, destinationCode: String) {
        flightDao.deleteFavoriteByRoute(departureCode, destinationCode)
    }

    val savedSearchText: Flow<String> = searchPreferences.searchText

    suspend fun saveSearchText(text: String) {
        searchPreferences.saveSearchText(text)
    }

    suspend fun clearSearchText() {
        searchPreferences.clearSearchText()
    }
}