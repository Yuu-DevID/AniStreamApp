package com.streaming.anistream.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.streaming.anistream.databinding.ItemEpisodeBinding
import com.streaming.anistream.model.Episode
import java.text.SimpleDateFormat
import java.util.Locale

class EpisodeAdapter(
    private var episodes: List<Episode> = emptyList(),
    private val onEpisodeClick: (Episode) -> Unit
) : RecyclerView.Adapter<EpisodeAdapter.EpisodeViewHolder>() {

    private var isAscending = false // Default sort: Newest first (Descending)

    fun updateData(newEpisodes: List<Episode>) {
        episodes = if (isAscending) {
            newEpisodes.sortedBy { it.number }
        } else {
            newEpisodes.sortedByDescending { it.number }
        }
        notifyDataSetChanged()
    }

    fun toggleSort() {
        isAscending = !isAscending
        episodes = episodes.reversed()
        notifyDataSetChanged()
    }

    fun isAscendingOrder(): Boolean = isAscending

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EpisodeViewHolder {
        val binding = ItemEpisodeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EpisodeViewHolder(binding, onEpisodeClick)
    }

    override fun onBindViewHolder(holder: EpisodeViewHolder, position: Int) {
        holder.bind(episodes[position])
    }

    override fun getItemCount(): Int = episodes.size

    class EpisodeViewHolder(
        private val binding: ItemEpisodeBinding,
        private val onEpisodeClick: (Episode) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(episode: Episode) {
            binding.tvEpisodeNumber.text = "Episode ${episode.number}"
            binding.tvEpisodeTitle.text = episode.title ?: "No Title"

            binding.tvDate.text = episode.dateCreated?.let { formatDate(it) } ?: ""

            Glide.with(binding.root.context)
                .load(episode.thumbnailUrl)
                .transform(CenterCrop())
                .into(binding.ivThumbnail)

            itemView.setOnClickListener {
                onEpisodeClick(episode)
            }
        }

        private fun formatDate(dateString: String): String {
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
                val date = inputFormat.parse(dateString)
                return if (date != null) outputFormat.format(date) else dateString
            } catch (e: Exception) {
                return dateString
            }
        }
    }
}
