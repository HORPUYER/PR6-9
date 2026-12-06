package com.example.shevchenko_pr7.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.shevchenko_pr7.R
import com.example.shevchenko_pr7.data.DeckWithStats
import com.example.shevchenko_pr7.databinding.ItemDeckBinding

class DecksAdapter(
    private val onTrainClick: (DeckWithStats) -> Unit,
    private val onAddWordClick: (DeckWithStats) -> Unit,
    private val onImportClick: (DeckWithStats) -> Unit
) : RecyclerView.Adapter<DecksAdapter.DeckViewHolder>() {

    private var items: List<DeckWithStats> = emptyList()

    fun submitList(newItems: List<DeckWithStats>) {
        items = newItems
        notifyDataSetChanged()
    }

    class DeckViewHolder(val binding: ItemDeckBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeckViewHolder {
        val binding = ItemDeckBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DeckViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DeckViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        holder.binding.tvDeckTitle.text = item.title
        holder.binding.tvDeckStats.text = context.getString(
            R.string.deck_stats,
            item.totalWords,
            item.learnedWords
        )
        holder.binding.btnTrainDeck.setOnClickListener { onTrainClick(item) }
        holder.binding.btnAddWordToDeck.setOnClickListener { onAddWordClick(item) }
        holder.binding.btnImportWords.setOnClickListener { onImportClick(item) }
    }

    override fun getItemCount(): Int = items.size
}