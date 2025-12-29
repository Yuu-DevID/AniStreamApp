package com.streaming.anistream.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.streaming.anistream.R
import com.streaming.anistream.model.GenreItem
import com.streaming.anistream.ui.common.AnimeListActivity

class GenreAdapter(private var items: List<GenreItem> = emptyList()) : RecyclerView.Adapter<GenreAdapter.GenreViewHolder>() {

    fun submitList(newItems: List<GenreItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_genre_chip, parent, false)
        return GenreViewHolder(view)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class GenreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvGenre: TextView = itemView.findViewById(R.id.tvGenreName)

        fun bind(item: GenreItem) {
            tvGenre.text = item.name
            
            itemView.setOnClickListener {
                val context = itemView.context
                val intent = Intent(context, AnimeListActivity::class.java).apply {
                    putExtra(AnimeListActivity.EXTRA_LIST_TYPE, AnimeListActivity.TYPE_GENRE)
                    putExtra(AnimeListActivity.EXTRA_QUERY_ID, item.id)
                    putExtra(AnimeListActivity.EXTRA_QUERY_TITLE, item.name)
                }
                context.startActivity(intent)
            }
        }
    }
}
