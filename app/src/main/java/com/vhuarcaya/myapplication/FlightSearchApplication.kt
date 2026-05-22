package com.vhuarcaya.myapplication

import android.app.Application
import com.vhuarcaya.myapplication.data.database.FlightDatabase
import com.vhuarcaya.myapplication.data.preferences.SearchPreferences
import com.vhuarcaya.myapplication.data.repository.FlightRepository

class FlightSearchApplication : Application() {

    private val database by lazy {
        FlightDatabase.getDatabase(this)
    }

    private val searchPreferences by lazy {
        SearchPreferences(this)
    }

    val repository by lazy {
        FlightRepository(
            flightDao = database.flightDao(),
            searchPreferences = searchPreferences
        )
    }
}