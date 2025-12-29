package com.streaming.anistream.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.streaming.anistream.databinding.ItemTrendingSliderBinding

class TrendingSliderAdapter(private var items: List<AnimeDisplayItem> = emptyList()) :
    RecyclerView.Adapter<TrendingSliderAdapter.TrendingViewHolder>() {

    fun updateData(newItems: List<AnimeDisplayItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrendingViewHolder {
        val binding = ItemTrendingSliderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrendingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrendingViewHolder, position: Int) {
        val realPosition = if (items.isNotEmpty()) position % items.size else 0
        holder.bind(items[realPosition])
    }

    override fun getItemCount(): Int = if (items.isNotEmpty()) Int.MAX_VALUE else 0

    class TrendingViewHolder(private val binding: ItemTrendingSliderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AnimeDisplayItem) {
            binding.tvTitle.text = item.title
            binding.tvRating.text = item.rating
            binding.tvEpisode.text = item.episodeText

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .centerCrop()
                .into(binding.ivBanner)
        }
    }
}
