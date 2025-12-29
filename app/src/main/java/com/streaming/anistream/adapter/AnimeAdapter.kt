package com.streaming.anistream.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.streaming.anistream.databinding.ItemAnimeCardBinding
import com.streaming.anistream.databinding.ItemAnimeGridBinding
import com.streaming.anistream.databinding.ItemAnimeListBinding
import com.streaming.anistream.ui.detail.AnimeDetailActivity

data class AnimeDisplayItem(
    val id: String,
    val title: String,
    val imageUrl: String,
    val rating: String,
    val episodeText: String,
    val type: String = "", 
    val extraInfo: String = "" 
)

class AnimeAdapter(
    private var items: MutableList<AnimeDisplayItem> = mutableListOf(),
    private val isGrid: Boolean = false,
    private val isList: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    fun updateData(newItems: List<AnimeDisplayItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun addData(newItems: List<AnimeDisplayItem>) {
        val startPosition = items.size
        items.addAll(newItems)
        notifyItemRangeInserted(startPosition, newItems.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when {
            isList -> {
                val binding = ItemAnimeListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                AnimeListViewHolder(binding)
            }
            isGrid -> {
                val binding = ItemAnimeGridBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                AnimeGridViewHolder(binding)
            }
            else -> {
                val binding = ItemAnimeCardBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                AnimeCardViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is AnimeListViewHolder -> holder.bind(items[position])
            is AnimeGridViewHolder -> holder.bind(items[position])
            is AnimeCardViewHolder -> holder.bind(items[position])
        }
    }

    override fun getItemCount(): Int = items.size

    class AnimeCardViewHolder(private val binding: ItemAnimeCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AnimeDisplayItem) {
            binding.tvTitle.text = item.title
            binding.tvRating.text = item.rating
            binding.tvEpisode.text = item.episodeText

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .into(binding.ivPoster)
                
            binding.root.setOnClickListener {
                val intent = Intent(binding.root.context, AnimeDetailActivity::class.java)
                intent.putExtra(AnimeDetailActivity.EXTRA_ANIME_ID, item.id)
                binding.root.context.startActivity(intent)
            }
        }
    }
    
    class AnimeGridViewHolder(private val binding: ItemAnimeGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AnimeDisplayItem) {
            binding.tvTitle.text = item.title
            binding.tvRating.text = item.rating
            binding.tvEpisode.text = item.episodeText

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .into(binding.ivPoster)
                
            binding.root.setOnClickListener {
                val intent = Intent(binding.root.context, AnimeDetailActivity::class.java)
                intent.putExtra(AnimeDetailActivity.EXTRA_ANIME_ID, item.id)
                binding.root.context.startActivity(intent)
            }
        }
    }

    class AnimeListViewHolder(private val binding: ItemAnimeListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AnimeDisplayItem) {
            binding.tvTitle.text = item.title
            val infoList = mutableListOf<String>()
            if (item.type.isNotEmpty()) infoList.add(item.type)
            if (item.episodeText.isNotEmpty()) infoList.add(item.episodeText)
            if (item.rating != "N/A" && item.rating != "0.0") infoList.add("★ ${item.rating}")
            
            binding.tvInfo.text = infoList.joinToString(" • ")
            
            if (item.extraInfo.isNotEmpty()) {
                binding.tvExtra.text = item.extraInfo
                binding.tvExtra.visibility = android.view.View.VISIBLE
            } else {
                binding.tvExtra.visibility = android.view.View.GONE
            }

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .into(binding.ivPoster)
                
            binding.root.setOnClickListener {
                val intent = Intent(binding.root.context, AnimeDetailActivity::class.java)
                intent.putExtra(AnimeDetailActivity.EXTRA_ANIME_ID, item.id)
                binding.root.context.startActivity(intent)
            }
        }
    }
}
