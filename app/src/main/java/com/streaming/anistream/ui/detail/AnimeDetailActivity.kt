package com.streaming.anistream.ui.detail

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.flexbox.FlexboxLayout
import com.streaming.anistream.R
import com.streaming.anistream.adapter.AnimeAdapter
import com.streaming.anistream.adapter.AnimeDisplayItem
import com.streaming.anistream.adapter.EpisodeAdapter
import com.streaming.anistream.databinding.ActivityAnimeDetailBinding
import com.streaming.anistream.model.AnimeDetail
import com.streaming.anistream.model.AnimeDetailResponse
import com.streaming.anistream.model.Episode
import com.streaming.anistream.model.Video
import com.streaming.anistream.model.VideoResponse
import com.streaming.anistream.network.ApiService
import com.streaming.anistream.ui.player.PlayerActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AnimeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnimeDetailBinding
    private var animeId: String? = null
    private var animeDetail: AnimeDetail? = null
    private val recommendationAdapter = AnimeAdapter(isGrid = false)
    private val episodeAdapter = EpisodeAdapter { episode -> onEpisodeClicked(episode) }
    private lateinit var apiService: ApiService
    private var currentEpisodes: List<Episode> = emptyList()

    private val playerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val nextEpisodeId = result.data?.getStringExtra("NEXT_EPISODE_ID")
            if (nextEpisodeId != null) {
                val nextEpisode = currentEpisodes.find { it.id == nextEpisodeId }
                if (nextEpisode != null) {
                    onEpisodeClicked(nextEpisode)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animeId = intent.getStringExtra(EXTRA_ANIME_ID)

        setupRetrofit()
        setupUI()

        if (animeId != null) {
            fetchAnimeDetail(animeId!!)
        } else {
            Toast.makeText(this, "Anime ID not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupRetrofit() {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.100.4:4743/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(ApiService::class.java)
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }
        binding.rvRecommendations.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvRecommendations.adapter = recommendationAdapter
        binding.rvEpisodes.layoutManager = LinearLayoutManager(this)
        binding.rvEpisodes.adapter = episodeAdapter

        binding.btnSortEpisodes.setOnClickListener {
            episodeAdapter.toggleSort()
            val sortText = if (episodeAdapter.isAscendingOrder()) "Oldest" else "Newest"
            binding.btnSortEpisodes.text = sortText
            binding.btnSortEpisodes.icon = if (episodeAdapter.isAscendingOrder())
                getDrawable(android.R.drawable.arrow_down_float)
            else
                getDrawable(android.R.drawable.arrow_up_float)
        }
    }

    private fun onEpisodeClicked(episode: Episode) {
        val index = currentEpisodes.indexOf(episode)
        fetchEpisodeVideos(episode.id, index, episode.title)
    }

    private fun fetchAnimeDetail(id: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.contentLayout.visibility = View.GONE

        apiService.getAnimeDetail(id).enqueue(object : Callback<AnimeDetailResponse> {
            override fun onResponse(call: Call<AnimeDetailResponse>, response: Response<AnimeDetailResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    response.body()?.data?.let {
                        animeDetail = it
                        binding.contentLayout.visibility = View.VISIBLE
                        updateUI(it)
                    }
                } else {
                    Toast.makeText(this@AnimeDetailActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AnimeDetailResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Log.e("AnimeDetailActivity", "Network error", t)
                Toast.makeText(this@AnimeDetailActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchEpisodeVideos(episodeId: String, index: Int, title: String?) {
        apiService.getEpisodeVideos(episodeId).enqueue(object : Callback<VideoResponse> {
            override fun onResponse(call: Call<VideoResponse>, response: Response<VideoResponse>) {
                if (response.isSuccessful) {
                    val videos = response.body()?.data
                    if (!videos.isNullOrEmpty()) {
                        val intent = Intent(this@AnimeDetailActivity, PlayerActivity::class.java).apply {
                            putParcelableArrayListExtra(PlayerActivity.EXTRA_VIDEOS, ArrayList(videos))
                            putStringArrayListExtra(PlayerActivity.EXTRA_EPISODE_IDS, ArrayList(currentEpisodes.map { it.id }))
                            putExtra(PlayerActivity.EXTRA_CURRENT_EPISODE_INDEX, index)
                            putExtra(PlayerActivity.EXTRA_EPISODE_TITLE, title)
                            putExtra(PlayerActivity.EXTRA_ANIME_ID, animeId)
                            putExtra(PlayerActivity.EXTRA_ANIME_TITLE, animeDetail?.title)
                            putExtra(PlayerActivity.EXTRA_ANIME_IMAGE_URL, animeDetail?.imageUrl)
                        }
                        playerLauncher.launch(intent)
                    } else {
                        Toast.makeText(this@AnimeDetailActivity, "No video sources found", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<VideoResponse>, t: Throwable) {
                Toast.makeText(this@AnimeDetailActivity, "Failed to fetch video sources", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(detail: AnimeDetail) {
        Glide.with(this).load(detail.imageUrl).into(binding.ivPoster)
        Glide.with(this).load(detail.imageUrl).into(binding.ivBackdrop)

        binding.tvTitle.text = detail.title
        binding.tvSubTitle.text = detail.titleEnglish ?: detail.titleJapanese ?: ""

        binding.tvRating.text = "★ ${detail.rating ?: "N/A"}"
        binding.tvType.text = detail.type ?: "TV"
        binding.tvStatus.text = detail.status ?: "Unknown"
        binding.tvEpisodes.text = "${detail.episodes?.size ?: 0} Eps"

        binding.tvSynopsis.text = detail.synopsis ?: "No synopsis available."

        binding.flexboxGenres.removeAllViews()
        detail.genres?.forEach { genreWrapper ->
            val genreChip = layoutInflater.inflate(R.layout.item_genre_chip, binding.flexboxGenres, false) as TextView
            genreChip.text = genreWrapper.genre.name
            binding.flexboxGenres.addView(genreChip)
        }

        if (detail.episodes != null) {
            currentEpisodes = detail.episodes
            episodeAdapter.updateData(currentEpisodes)
        }

        if (!detail.recommendations.isNullOrEmpty()) {
            val recItems = detail.recommendations.map {
                AnimeDisplayItem(
                    id = it.id,
                    title = it.title,
                    imageUrl = it.imageUrl,
                    rating = "",
                    episodeText = ""
                )
            }
            recommendationAdapter.updateData(recItems)
            binding.layoutRecommendations.visibility = View.VISIBLE
        } else {
            binding.layoutRecommendations.visibility = View.GONE
        }
    }

    companion object {
        const val EXTRA_ANIME_ID = "extra_anime_id"
    }
}
