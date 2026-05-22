package com.vhuarcaya.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vhuarcaya.myapplication.data.model.Airport
import com.vhuarcaya.myapplication.databinding.ItemAirportBinding

class AirportAdapter(
    private val onAirportClick: (Airport) -> Unit
) : ListAdapter<Airport, AirportAdapter.AirportViewHolder>(AirportDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AirportViewHolder {
        val binding = ItemAirportBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AirportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AirportViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AirportViewHolder(
        private val binding: ItemAirportBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(airport: Airport) {
            binding.airportTextView.text = "${airport.iataCode} ${airport.name}"
            binding.root.setOnClickListener {
                onAirportClick(airport)
            }
        }
    }

    class AirportDiffCallback : DiffUtil.ItemCallback<Airport>() {
        override fun areItemsTheSame(oldItem: Airport, newItem: Airport): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Airport, newItem: Airport): Boolean {
            return oldItem == newItem
        }
    }
}