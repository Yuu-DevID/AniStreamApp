package com.streaming.anistream.ui.schedule

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.streaming.anistream.R
import com.streaming.anistream.adapter.AnimeAdapter
import com.streaming.anistream.adapter.AnimeDisplayItem
import com.streaming.anistream.databinding.FragmentScheduleBinding
import com.streaming.anistream.databinding.ItemScheduleSectionBinding
import com.streaming.anistream.model.ScheduleResponse
import com.streaming.anistream.model.ScheduleSection
import com.streaming.anistream.network.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        fetchScheduleData()
    }

    private fun fetchScheduleData() {
        binding.progressBar.visibility = View.VISIBLE
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.100.4:4743/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(ApiService::class.java)
        service.getScheduleData().enqueue(object : Callback<ScheduleResponse> {
            override fun onResponse(call: Call<ScheduleResponse>, response: Response<ScheduleResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    response.body()?.let { scheduleResponse ->
                        processAndDisplaySchedule(scheduleResponse)
                    }
                } else {
                    Toast.makeText(context, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ScheduleResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Log.e("ScheduleFragment", "Network error", t)
                Toast.makeText(context, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun processAndDisplaySchedule(data: ScheduleResponse) {
        val daysOfWeek = listOf("Mondays", "Tuesdays", "Wednesdays", "Thursdays", "Fridays", "Saturdays", "Sundays")
        val sections = mutableListOf<ScheduleSection>()

        val groupedByDay = data.data.groupBy { item ->
            val broadcast = item.broadcast ?: ""
            daysOfWeek.find { broadcast.contains(it, ignoreCase = true) } ?: "Unscheduled"
        }

        daysOfWeek.forEach { day ->
            val items = groupedByDay[day] ?: emptyList()
            sections.add(ScheduleSection(day, items))
        }
        
        val unscheduledItems = groupedByDay["Unscheduled"]
        if (!unscheduledItems.isNullOrEmpty()) {
             sections.add(ScheduleSection("Unscheduled / Others", unscheduledItems))
        }

        displaySections(sections)
    }

    private fun displaySections(sections: List<ScheduleSection>) {
        binding.scheduleContainer.removeAllViews()
        val inflater = LayoutInflater.from(context)

        sections.forEach { section ->
            val sectionBinding = ItemScheduleSectionBinding.inflate(inflater, binding.scheduleContainer, true)
            sectionBinding.tvDayName.text = section.dayName

            if (section.items.isEmpty()) {
                sectionBinding.rvScheduleItems.visibility = View.GONE
                sectionBinding.tvEmpty.visibility = View.VISIBLE
            } else {
                sectionBinding.rvScheduleItems.visibility = View.VISIBLE
                sectionBinding.tvEmpty.visibility = View.GONE
                
                // Use isList = true for list-style layout
                val adapter = AnimeAdapter(isGrid = false, isList = true) 
                sectionBinding.rvScheduleItems.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                sectionBinding.rvScheduleItems.adapter = adapter
                
                val displayItems = section.items.map {
                     AnimeDisplayItem(
                        id = it.id,
                        title = it.title,
                        imageUrl = it.imageUrl,
                        rating = it.rating?.toString() ?: "N/A",
                        episodeText = it.latestEpisode?.let { ep -> "Ep $ep" } ?: "",
                        type = it.type ?: "TV"
                    )
                }
                adapter.updateData(displayItems)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
