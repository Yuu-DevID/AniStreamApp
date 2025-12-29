package com.streaming.anistream.ui.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.viewpager2.widget.ViewPager2
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.streaming.anistream.R
import com.streaming.anistream.adapter.AnimeAdapter
import com.streaming.anistream.adapter.AnimeDisplayItem
import com.streaming.anistream.adapter.GenreAdapter
import com.streaming.anistream.adapter.TrendingSliderAdapter
import com.streaming.anistream.databinding.FragmentHomeBinding
import com.streaming.anistream.model.GenreAnimeResponse
import com.streaming.anistream.model.GenreItem
import com.streaming.anistream.model.HomeResponse
import com.streaming.anistream.network.ApiService
import com.streaming.anistream.ui.common.AnimeListActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val updatedAdapter = AnimeAdapter(isGrid = true)
    private val trendingAdapter = TrendingSliderAdapter()
    private val moviesAdapter = AnimeAdapter(isGrid = false)
    private val completedAdapter = AnimeAdapter(isGrid = false)
    private val genreAdapter = GenreAdapter()
    
    // Search Adapter using List layout
    private val searchAdapter = AnimeAdapter(isGrid = false, isList = true)
    private var searchHandler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    private val sliderHandler = Handler(Looper.getMainLooper())
    private val sliderRunnable = Runnable {
        if (trendingAdapter.itemCount > 0) {
            binding.vpTrending.currentItem = (binding.vpTrending.currentItem + 1) % trendingAdapter.itemCount
        }
    }

    private val backPressedCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            closeSearch()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupSwipeRefresh()
        setupSearch()
        setupBackPressHandler()
        startShimmer()
        fetchData()
        fetchGenreData()
    }

    private fun setupBackPressHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)
    }

    private fun setupSearch() {
        // Setup Search RecyclerView
        binding.rvSearchResults.layoutManager = LinearLayoutManager(context)
        binding.rvSearchResults.adapter = searchAdapter

        // Main search button in toolbar
        binding.btnSearch.setOnClickListener {
            openSearch()
        }

        // Close search overlay
        binding.btnCloseSearch.setOnClickListener {
            closeSearch()
        }
        
        // Clear search text
        binding.btnClearSearch.setOnClickListener {
            binding.etSearchOverlay.text.clear()
        }

        // Live Search Logic
        binding.etSearchOverlay.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                
                searchRunnable?.let { searchHandler.removeCallbacks(it) }
                if (query.isNotEmpty()) {
                    searchRunnable = Runnable { performLiveSearch(query) }
                    searchHandler.postDelayed(searchRunnable!!, 500) // 500ms debounce
                } else {
                    searchAdapter.updateData(emptyList())
                    binding.searchProgressBar.visibility = View.GONE
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // On Enter pressed (though live search is active, this handles 'Done')
        binding.etSearchOverlay.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.etSearchOverlay.windowToken, 0)
                true
            } else {
                false
            }
        }
        
        // Hide overlay if clicked outside card (on dim background)
        binding.searchOverlayContainer.setOnClickListener {
             closeSearch()
        }
    }

    private fun openSearch() {
        binding.searchOverlayContainer.visibility = View.VISIBLE
        binding.etSearchOverlay.requestFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.etSearchOverlay, InputMethodManager.SHOW_IMPLICIT)
        backPressedCallback.isEnabled = true
    }

    private fun closeSearch() {
        binding.searchOverlayContainer.visibility = View.GONE
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearchOverlay.windowToken, 0)
        binding.etSearchOverlay.text.clear()
        searchAdapter.updateData(emptyList())
        backPressedCallback.isEnabled = false
    }
    
    private fun performLiveSearch(query: String) {
        binding.searchProgressBar.visibility = View.VISIBLE
        
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.100.4:4743/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ApiService::class.java)
        service.searchAnime(query, 1).enqueue(object : Callback<GenreAnimeResponse> {
            override fun onResponse(call: Call<GenreAnimeResponse>, response: Response<GenreAnimeResponse>) {
                binding.searchProgressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val data = response.body()?.data ?: emptyList()
                    val displayItems = data.map {
                        AnimeDisplayItem(
                            id = it.id,
                            title = it.title,
                            imageUrl = it.imageUrl,
                            rating = it.rating?.toString() ?: "N/A",
                            episodeText = it.latestEpisode?.let { ep -> "Ep $ep" } ?: "",
                            type = it.type ?: "TV"
                        )
                    }
                    searchAdapter.updateData(displayItems)
                }
            }

            override fun onFailure(call: Call<GenreAnimeResponse>, t: Throwable) {
                binding.searchProgressBar.visibility = View.GONE
                Log.e("HomeFragment", "Search error", t)
            }
        })
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            startShimmer()
            fetchData()
            fetchGenreData()
        }
        binding.swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(requireContext(), R.color.orange_500))
    }

    private fun startShimmer() {
        binding.shimmerViewContainer.root.startShimmer()
        binding.shimmerViewContainer.root.visibility = View.VISIBLE
        binding.homeContent.visibility = View.GONE
    }

    private fun stopShimmer() {
        binding.shimmerViewContainer.root.stopShimmer()
        binding.shimmerViewContainer.root.visibility = View.GONE
        binding.homeContent.visibility = View.VISIBLE
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerViews() {
        binding.rvUpdatedAnime.layoutManager = GridLayoutManager(context, 3)
        binding.rvUpdatedAnime.adapter = updatedAdapter
        binding.rvUpdatedAnime.isNestedScrollingEnabled = false

        binding.vpTrending.adapter = trendingAdapter
        binding.vpTrending.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 4000)
                updateIndicators(position)
            }
        })

        // Genre Setup
        val flexLayoutManager = FlexboxLayoutManager(context)
        flexLayoutManager.flexDirection = FlexDirection.ROW
        flexLayoutManager.flexWrap = FlexWrap.WRAP
        flexLayoutManager.justifyContent = JustifyContent.FLEX_START
        binding.rvGenreHome.layoutManager = flexLayoutManager
        binding.rvGenreHome.adapter = genreAdapter

        setupHorizontalRecyclerView(binding.rvMovies, moviesAdapter)
        setupHorizontalRecyclerView(binding.rvCompleted, completedAdapter)
    }

    private fun setupIndicators(count: Int) {
        binding.sliderIndicators.removeAllViews()
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(8, 0, 8, 0)
        }

        for (i in 0 until count) {
            val imageView = ImageView(context)
            imageView.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.indicator_selector))
            imageView.layoutParams = params
            imageView.isSelected = i == 0
            binding.sliderIndicators.addView(imageView)
        }
    }

    private fun updateIndicators(position: Int) {
        val childCount = binding.sliderIndicators.childCount
        if (childCount > 0) {
            val realPosition = position % childCount
            for (i in 0 until childCount) {
                val imageView = binding.sliderIndicators.getChildAt(i) as ImageView
                imageView.isSelected = i == realPosition
            }
        }
    }

    private fun setupHorizontalRecyclerView(recyclerView: RecyclerView, adapter: AnimeAdapter) {
        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = adapter
    }

    private fun fetchData() {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.100.4:4743/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ApiService::class.java)
        service.getHomeData().enqueue(object : Callback<HomeResponse> {
            override fun onResponse(call: Call<HomeResponse>, response: Response<HomeResponse>) {
                stopShimmer() // Data loaded, stop shimmer
                if (response.isSuccessful) {
                    response.body()?.let { homeResponse ->
                        updateUI(homeResponse)
                    }
                } else {
                    Toast.makeText(context, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<HomeResponse>, t: Throwable) {
                stopShimmer() // Even on error, stop shimmer to perhaps show error state (currently just shows empty content + toast)
                Log.e("HomeFragment", "Network error", t)
                Toast.makeText(context, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    
    private fun fetchGenreData() {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.100.4:4743/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ApiService::class.java)
        service.getGenreData().enqueue(object : Callback<List<GenreItem>> {
            override fun onResponse(call: Call<List<GenreItem>>, response: Response<List<GenreItem>>) {
                if (response.isSuccessful) {
                    response.body()?.let { genres ->
                        val sortedGenres = genres.sortedBy { it.name }
                        genreAdapter.submitList(sortedGenres)
                    }
                }
            }

            override fun onFailure(call: Call<List<GenreItem>>, t: Throwable) {
                Log.e("HomeFragment", "Genre Network error", t)
            }
        })
    }

    private fun updateUI(data: HomeResponse) {
        val updatedItems = data.updatedAnime.take(12).map {
            AnimeDisplayItem(
                id = it.series.id,
                title = it.series.title,
                imageUrl = it.series.imageUrl,
                rating = it.series.rating?.toString() ?: "N/A",
                episodeText = "Ep ${it.episodeNumber}"
            )
        }
        updatedAdapter.updateData(updatedItems)

        data.homeSections.forEach { section ->
            val items = section.data.map { anime ->
                AnimeDisplayItem(
                    id = anime.id,
                    title = anime.title,
                    imageUrl = anime.imageUrl,
                    rating = anime.rating?.toString() ?: "N/A",
                    episodeText = anime.latestEpisode?.let { "Ep $it" } ?: ""
                )
            }

            when (section.type) {
                "all_trending" -> {
                    val trendingItems = items.take(7)
                    trendingAdapter.updateData(trendingItems)
                    setupIndicators(trendingItems.size)
                    if (trendingItems.isNotEmpty()) {
                        val startPosition = Int.MAX_VALUE / 2
                        val startOffset = startPosition % trendingItems.size
                        val initialPosition = startPosition - startOffset
                        binding.vpTrending.setCurrentItem(initialPosition, false)
                    }
                }
                "all_movies" -> {
                    moviesAdapter.updateData(items.take(10))
                }
                "all_completed" -> {
                    completedAdapter.updateData(items.take(10))
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sliderHandler.postDelayed(sliderRunnable, 4000)
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
        binding.shimmerViewContainer.root.stopShimmer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
