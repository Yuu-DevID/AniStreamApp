package com.streaming.anistream.ui.common

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.streaming.anistream.adapter.AnimeAdapter
import com.streaming.anistream.adapter.AnimeDisplayItem
import com.streaming.anistream.databinding.ActivityAnimeListBinding
import com.streaming.anistream.model.AnimeItem
import com.streaming.anistream.model.GenreAnimeResponse
import com.streaming.anistream.network.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AnimeListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnimeListBinding
    private val animeAdapter = AnimeAdapter(isGrid = true)
    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false
    
    // Type of list: GENRE or SEARCH
    private var listType: String? = null
    private var queryId: String? = null // Genre ID or Search Query
    private var queryTitle: String? = null // Genre Name or Search Query for title

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimeListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listType = intent.getStringExtra(EXTRA_LIST_TYPE)
        queryId = intent.getStringExtra(EXTRA_QUERY_ID)
        queryTitle = intent.getStringExtra(EXTRA_QUERY_TITLE)

        setupUI()
        setupRecyclerView()
        loadData()
    }

    private fun setupUI() {
        binding.toolbarTitle.text = queryTitle ?: "Anime List"
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val layoutManager = GridLayoutManager(this, 3)
        binding.rvAnimeList.layoutManager = layoutManager
        binding.rvAnimeList.adapter = animeAdapter

        binding.rvAnimeList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                        loadData()
                    }
                }
            }
        })
    }

    private fun loadData() {
        isLoading = true
        binding.progressBar.visibility = View.VISIBLE

        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.100.4:4743/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ApiService::class.java)
        
        val call = if (listType == TYPE_GENRE) {
            service.getAnimeByGenre(queryId ?: "", currentPage)
        } else {
            service.searchAnime(queryId ?: "", currentPage)
        }

        call.enqueue(object : Callback<GenreAnimeResponse> {
            override fun onResponse(call: Call<GenreAnimeResponse>, response: Response<GenreAnimeResponse>) {
                isLoading = false
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val data = response.body()?.data ?: emptyList()
                    if (data.isNotEmpty()) {
                        val displayItems = data.map {
                            AnimeDisplayItem(
                                id = it.id,
                                title = it.title,
                                imageUrl = it.imageUrl,
                                rating = it.rating?.toString() ?: "N/A",
                                episodeText = it.latestEpisode?.let { ep -> "Ep $ep" } ?: ""
                            )
                        }
                        animeAdapter.addData(displayItems)
                        currentPage++
                    } else {
                        isLastPage = true
                    }
                } else {
                    Toast.makeText(this@AnimeListActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenreAnimeResponse>, t: Throwable) {
                isLoading = false
                binding.progressBar.visibility = View.GONE
                Log.e("AnimeListActivity", "Network error", t)
                Toast.makeText(this@AnimeListActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    companion object {
        const val EXTRA_LIST_TYPE = "extra_list_type"
        const val EXTRA_QUERY_ID = "extra_query_id"
        const val EXTRA_QUERY_TITLE = "extra_query_title"
        const val TYPE_GENRE = "type_genre"
        const val TYPE_SEARCH = "type_search"
    }
}
