package com.vhuarcaya.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vhuarcaya.myapplication.R
import com.vhuarcaya.myapplication.data.model.Flight
import com.vhuarcaya.myapplication.databinding.ItemFlightBinding

class FlightAdapter(
    private val onFavoriteClick: (Flight) -> Unit
) : ListAdapter<Flight, FlightAdapter.FlightViewHolder>(FlightDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightViewHolder {
        val binding = ItemFlightBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FlightViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FlightViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FlightViewHolder(
        private val binding: ItemFlightBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(flight: Flight) {
            binding.apply {
                departCodeTextView.text = flight.departureCode
                departNameTextView.text = flight.departureName
                arriveCodeTextView.text = flight.destinationCode
                arriveNameTextView.text = flight.destinationName

                val iconRes = if (flight.isFavorite) {
                    R.drawable.ic_star
                } else {
                    R.drawable.ic_star_border
                }
                favoriteButton.setImageResource(iconRes)

                favoriteButton.setOnClickListener {
                    onFavoriteClick(flight)
                }
            }
        }
    }

    class FlightDiffCallback : DiffUtil.ItemCallback<Flight>() {
        override fun areItemsTheSame(oldItem: Flight, newItem: Flight): Boolean {
            return oldItem.departureCode == newItem.departureCode &&
                    oldItem.destinationCode == newItem.destinationCode
        }

        override fun areContentsTheSame(oldItem: Flight, newItem: Flight): Boolean {
            return oldItem == newItem
        }
    }
}