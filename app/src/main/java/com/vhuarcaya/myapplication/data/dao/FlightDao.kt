package com.vhuarcaya.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vhuarcaya.myapplication.data.model.Airport
import com.vhuarcaya.myapplication.data.model.Favorite
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {

    @Query("""
        SELECT * FROM airport 
        WHERE iata_code LIKE '%' || :searchQuery || '%' 
        OR name LIKE '%' || :searchQuery || '%'
        ORDER BY passengers DESC
    """)
    fun searchAirports(searchQuery: String): Flow<List<Airport>>

    @Query("""
        SELECT * FROM airport 
        WHERE iata_code != :departureCode
        ORDER BY passengers DESC
    """)
    fun getDestinationAirports(departureCode: String): Flow<List<Airport>>

    @Query("SELECT * FROM airport WHERE iata_code = :iataCode")
    suspend fun getAirportByCode(iataCode: String): Airport?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: Favorite)

    @Query("""
        DELETE FROM favorite 
        WHERE departure_code = :departureCode 
        AND destination_code = :destinationCode
    """)
    suspend fun deleteFavoriteByRoute(departureCode: String, destinationCode: String)

    @Query("SELECT * FROM favorite")
    fun getAllFavorites(): Flow<List<Favorite>>

    @Query("""
        SELECT departure_code || '-' || destination_code 
        FROM favorite
    """)
    fun getFavoriteRoutes(): Flow<List<String>>
}