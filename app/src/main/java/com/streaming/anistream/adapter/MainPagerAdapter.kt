package com.streaming.anistream.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.streaming.anistream.ui.history.HistoryFragment
import com.streaming.anistream.ui.home.HomeFragment
import com.streaming.anistream.ui.saved.SavedFragment
import com.streaming.anistream.ui.schedule.ScheduleFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()
            1 -> ScheduleFragment()
            2 -> HistoryFragment()
            3 -> SavedFragment()
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}
