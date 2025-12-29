package com.streaming.anistream.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.streaming.anistream.R
import com.streaming.anistream.databinding.ItemHistoryBinding
import com.streaming.anistream.model.HistoryItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class HistoryAdapter(private val onHistoryClick: (HistoryItem) -> Unit) :
    RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    private var historyList: List<HistoryItem> = emptyList()

    fun updateData(newHistory: List<HistoryItem>) {
        historyList = newHistory
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding, onHistoryClick)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val currentItem = historyList[position]
        val previousItem = if (position > 0) historyList[position - 1] else null
        holder.bind(currentItem, previousItem)
    }

    override fun getItemCount(): Int = historyList.size

    class HistoryViewHolder(private val binding: ItemHistoryBinding, private val onHistoryClick: (HistoryItem) -> Unit) :
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        fun bind(item: HistoryItem, prevItem: HistoryItem?) {
            // Set Date Header Visibility
            val showHeader = prevItem == null || !isSameDay(item.watchedAt, prevItem.watchedAt)
            binding.tvDateHeader.visibility = if (showHeader) View.VISIBLE else View.GONE
            if (showHeader) {
                binding.tvDateHeader.text = dateFormat.format(item.watchedAt)
            }

            // Bind data
            binding.tvAnimeTitle.text = item.animeTitle
            binding.tvEpisodeTitle.text = item.episodeTitle
            binding.tvWatchedTime.text = timeFormat.format(item.watchedAt)

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .into(binding.ivAnimePoster)

            if (item.duration > 0) {
                val progress = (item.position * 100 / item.duration).toInt()
                binding.pbWatchProgress.progress = progress
            } else {
                binding.pbWatchProgress.progress = 0
            }

            val positionStr = formatMillis(item.position)
            val durationStr = formatMillis(item.duration)
            binding.tvProgressText.text = "$positionStr / $durationStr"

            itemView.setOnClickListener {
                onHistoryClick(item)
            }
        }

        private fun isSameDay(millis1: Long, millis2: Long): Boolean {
            val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
            val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                   cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }

        private fun formatMillis(millis: Long): String {
            return String.format("%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millis),
                TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millis))
            )
        }
    }
}
