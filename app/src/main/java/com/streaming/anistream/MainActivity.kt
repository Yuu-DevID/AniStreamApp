package com.streaming.anistream

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.streaming.anistream.adapter.MainPagerAdapter
import com.streaming.anistream.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupViewPagerAndNavigation()
    }

    private fun setupViewPagerAndNavigation() {
        val adapter = MainPagerAdapter(this)
        binding.viewPagerMain.adapter = adapter
        binding.viewPagerMain.isUserInputEnabled = false 
        
        // Increase offscreen page limit to keep fragments alive and loaded
        binding.viewPagerMain.offscreenPageLimit = 2

        binding.viewPagerMain.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> binding.bottomNavigation.selectedItemId = R.id.nav_home
                    1 -> binding.bottomNavigation.selectedItemId = R.id.nav_schedule
                    2 -> binding.bottomNavigation.selectedItemId = R.id.nav_history
                    3 -> binding.bottomNavigation.selectedItemId = R.id.nav_saved
                }
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> binding.viewPagerMain.currentItem = 0
                R.id.nav_schedule -> binding.viewPagerMain.currentItem = 1
                R.id.nav_history -> binding.viewPagerMain.currentItem = 2
                R.id.nav_saved -> binding.viewPagerMain.currentItem = 3
            }
            true
        }
    }
}
