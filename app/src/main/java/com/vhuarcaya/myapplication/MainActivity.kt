package com.vhuarcaya.myapplication  // SIN .ui
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.vhuarcaya.myapplication.databinding.ActivityMainBinding
import com.vhuarcaya.myapplication.ui.adapter.AirportAdapter
import com.vhuarcaya.myapplication.ui.adapter.FlightAdapter
import com.vhuarcaya.myapplication.ui.viewmodel.FlightSearchViewModel
import com.vhuarcaya.myapplication.ui.viewmodel.UiState
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: FlightSearchViewModel by viewModels { FlightSearchViewModel.Factory }

    private val airportAdapter = AirportAdapter { airport ->
        viewModel.onAirportSelected(airport)
    }

    private val flightAdapter = FlightAdapter { flight ->
        viewModel.toggleFavorite(flight)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchField()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupSearchField() {
        binding.searchEditText.addTextChangedListener { text ->
            viewModel.onSearchTextChange(text.toString())
        }

        binding.searchInputLayout.setEndIconOnClickListener {
            viewModel.clearSearch()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.searchText.collect { text ->
                if (binding.searchEditText.text.toString() != text) {
                    binding.searchEditText.setText(text)
                    binding.searchEditText.setSelection(text.length)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUI(state)
            }
        }
    }

    private fun updateUI(state: UiState) {
        binding.apply {
            when (state) {
                is UiState.Initial -> {
                    progressBar.visibility = View.GONE
                    emptyTextView.visibility = View.VISIBLE
                    titleTextView.visibility = View.GONE
                    recyclerView.visibility = View.GONE
                }

                is UiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    emptyTextView.visibility = View.GONE
                    titleTextView.visibility = View.GONE
                    recyclerView.visibility = View.GONE
                }

                is UiState.ShowingSuggestions -> {
                    progressBar.visibility = View.GONE
                    emptyTextView.visibility = if (state.airports.isEmpty()) View.VISIBLE else View.GONE
                    titleTextView.visibility = View.GONE
                    recyclerView.visibility = if (state.airports.isNotEmpty()) View.VISIBLE else View.GONE

                    recyclerView.adapter = airportAdapter
                    airportAdapter.submitList(state.airports)
                }

                is UiState.ShowingFlights -> {
                    progressBar.visibility = View.GONE
                    emptyTextView.visibility = View.GONE
                    titleTextView.visibility = View.VISIBLE
                    titleTextView.text = "Flights from ${state.departureAirport.iataCode}"
                    recyclerView.visibility = View.VISIBLE

                    val flightsWithNames = state.flights.map { flight ->
                        flight.copy(departureName = state.departureAirport.name)
                    }

                    recyclerView.adapter = flightAdapter
                    flightAdapter.submitList(flightsWithNames)
                }

                is UiState.ShowingFavorites -> {
                    progressBar.visibility = View.GONE
                    emptyTextView.visibility = View.GONE
                    titleTextView.visibility = View.VISIBLE
                    titleTextView.text = "Favorite routes"
                    recyclerView.visibility = View.VISIBLE

                    recyclerView.adapter = flightAdapter
                    flightAdapter.submitList(state.favorites)
                }
            }
        }
    }
}