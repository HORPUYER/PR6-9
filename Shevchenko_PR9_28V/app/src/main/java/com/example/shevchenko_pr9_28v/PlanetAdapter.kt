package com.example.shevchenko_pr9_28v

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlanetAdapter(
    private var items: List<Planet>
) : RecyclerView.Adapter<PlanetAdapter.PlanetViewHolder>() {

    class PlanetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(android.R.id.text1)
        val tvSubtitle: TextView = itemView.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return PlanetViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlanetViewHolder, position: Int) {
        val planet = items[position]
        holder.tvTitle.text = "${planet.name} — диаметр: ${planet.diameterKm} км"
        holder.tvSubtitle.text =
            "Орбита: ${planet.orbit.distanceMkm} млн км | Спутников: ${planet.moons.size}"
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Planet>) {
        items = newItems
        notifyDataSetChanged()
    }
}