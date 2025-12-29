package com.streaming.anistream.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.streaming.anistream.adapter.HistoryAdapter
import com.streaming.anistream.databinding.FragmentHistoryBinding
import com.streaming.anistream.ui.detail.AnimeDetailActivity
import com.streaming.anistream.utils.HistoryManager

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var historyManager: HistoryManager
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        historyManager = HistoryManager(requireContext())
        setupRecyclerView()

        loadHistory()
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter { historyItem ->
            val intent = Intent(requireContext(), AnimeDetailActivity::class.java).apply {
                putExtra(AnimeDetailActivity.EXTRA_ANIME_ID, historyItem.animeId)
            }
            startActivity(intent)
        }
        binding.rvHistory.apply {
            adapter = historyAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun loadHistory() {
        val history = historyManager.getAllHistory().values.sortedByDescending { it.watchedAt }
        historyAdapter.updateData(history)
    }

    override fun onResume() {
        super.onResume()
        // Refresh history when the fragment becomes visible
        loadHistory()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
