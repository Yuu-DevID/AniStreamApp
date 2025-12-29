package com.streaming.anistream.ui.player

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.streaming.anistream.R
import com.streaming.anistream.databinding.ActivityPlayerBinding
import com.streaming.anistream.model.HistoryItem
import com.streaming.anistream.model.Video
import com.streaming.anistream.utils.HistoryManager

class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private var player: ExoPlayer? = null
    private lateinit var historyManager: HistoryManager

    private var videos: List<Video>? = null
    private var episodeIds: List<String>? = null
    private var currentEpisodeIndex: Int = -1
    private var episodeTitle: String? = null
    private var animeId: String? = null
    private var animeTitle: String? = null
    private var animeImageUrl: String? = null

    private var isLocked = false

    private val aspectRatios = listOf("Fit", "Fill", "Zoom")
    private var currentAspectRatioIndex = 0

    private val playbackSpeeds = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)
    private var currentSpeedIndex = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Immersive mode
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN)

        historyManager = HistoryManager(this)

        videos = intent.getParcelableArrayListExtra(EXTRA_VIDEOS)
        episodeIds = intent.getStringArrayListExtra(EXTRA_EPISODE_IDS)
        currentEpisodeIndex = intent.getIntExtra(EXTRA_CURRENT_EPISODE_INDEX, -1)
        episodeTitle = intent.getStringExtra(EXTRA_EPISODE_TITLE)
        animeId = intent.getStringExtra(EXTRA_ANIME_ID)
        animeTitle = intent.getStringExtra(EXTRA_ANIME_TITLE)
        animeImageUrl = intent.getStringExtra(EXTRA_ANIME_IMAGE_URL)

        if (!videos.isNullOrEmpty() && !episodeIds.isNullOrEmpty()) {
            val history = historyManager.getHistory(episodeIds!![currentEpisodeIndex])
            initializePlayer(videos!!.first().streaming_url, history?.position ?: 0L)
        } else {
            finish()
        }

        setupCustomControls()
    }

    private fun initializePlayer(videoUrl: String, startPosition: Long) {
        player = ExoPlayer.Builder(this)
            .setSeekForwardIncrementMs(10000) // 10 seconds
            .setSeekBackIncrementMs(10000)    // 10 seconds
            .build()
        binding.playerView.player = player

        val mediaItem = MediaItem.fromUri(videoUrl)
        player?.setMediaItem(mediaItem, startPosition)
        player?.prepare()
        player?.play()
    }

    private fun setupCustomControls() {
        val backButton: ImageButton = binding.playerView.findViewById(R.id.btn_back)
        backButton.setOnClickListener { finish() }

        val episodeTitleTextView: TextView = binding.playerView.findViewById(R.id.tv_episode_title)
        val toolbarTitle = if (episodeTitle.isNullOrBlank()) animeTitle else "$animeTitle - $episodeTitle"
        episodeTitleTextView.text = toolbarTitle

        val qualityButton: LinearLayout = binding.playerView.findViewById(R.id.btn_quality)
        qualityButton.setOnClickListener { showQualitySelectionDialog() }

        val speedButton: LinearLayout = binding.playerView.findViewById(R.id.btn_speed)
        speedButton.setOnClickListener { showSpeedSelectionDialog() }

        val lockButton: LinearLayout = binding.playerView.findViewById(R.id.btn_lock)
        lockButton.setOnClickListener { toggleLockState(true) }

        val unlockButton: ImageButton = binding.playerView.findViewById(R.id.btn_unlock)
        unlockButton.setOnClickListener { toggleLockState(false) }

        val aspectRatioButton: LinearLayout = binding.playerView.findViewById(R.id.btn_aspect_ratio)
        aspectRatioButton.setOnClickListener { cycleAspectRatio() }

        val nextEpisodeButton: LinearLayout = binding.playerView.findViewById(R.id.btn_next_episode)
        if (currentEpisodeIndex != -1 && episodeIds != null && currentEpisodeIndex < episodeIds!!.size - 1) {
            nextEpisodeButton.setOnClickListener {
                val nextEpisodeId = episodeIds!![currentEpisodeIndex + 1]
                val resultIntent = Intent().putExtra("NEXT_EPISODE_ID", nextEpisodeId)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        } else {
            nextEpisodeButton.visibility = View.GONE
        }
    }

    private fun showQualitySelectionDialog() {
        val qualities = videos?.map { it.quality }?.toTypedArray() ?: emptyArray()

        AlertDialog.Builder(this)
            .setTitle("Select Quality")
            .setItems(qualities) { _, which ->
                val selectedVideo = videos!![which]
                val currentPosition = player?.currentPosition ?: 0
                player?.apply {
                    setMediaItem(MediaItem.fromUri(selectedVideo.streaming_url), currentPosition)
                    prepare()
                    play()
                }
                binding.playerView.findViewById<TextView>(R.id.tv_quality).text = "Kualitas (${selectedVideo.quality})"
            }
            .show()
    }

    private fun showSpeedSelectionDialog() {
        val speeds = playbackSpeeds.map { "${it}x" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Speed")
            .setItems(speeds) { _, which ->
                currentSpeedIndex = which
                player?.setPlaybackSpeed(playbackSpeeds[currentSpeedIndex])
                binding.playerView.findViewById<TextView>(R.id.tv_speed).text = "Speed (${speeds[which]})"
            }
            .show()
    }

    private fun cycleAspectRatio() {
        currentAspectRatioIndex = (currentAspectRatioIndex + 1) % aspectRatios.size
        val aspectRatio = aspectRatios[currentAspectRatioIndex]
        binding.playerView.findViewById<TextView>(R.id.tv_aspect_ratio).text = "Aspek ($aspectRatio)"
        adjustAspectRatio()
    }

    private fun adjustAspectRatio() {
        val aspectRatio = aspectRatios[currentAspectRatioIndex]
        binding.playerView.resizeMode = when (aspectRatio) {
            "Fill" -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
            "Zoom" -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            else -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
    }

    private fun toggleLockState(lock: Boolean) {
        isLocked = lock
        binding.playerView.findViewById<ImageButton>(R.id.btn_unlock).visibility = if (isLocked) View.VISIBLE else View.GONE
        binding.playerView.findViewById<LinearLayout>(R.id.center_controls).visibility = if (isLocked) View.GONE else View.VISIBLE
        binding.playerView.findViewById<LinearLayout>(R.id.bottom_bar).visibility = if (isLocked) View.GONE else View.VISIBLE
        binding.playerView.findViewById<LinearLayout>(R.id.top_bar).visibility = if (isLocked) View.GONE else View.VISIBLE
    }

    private fun saveHistory() {
        // Robust null checks to prevent any crash
        val safePlayer = player ?: return
        val safeAnimeId = animeId ?: return
        val safeAnimeTitle = animeTitle ?: return
        val safeAnimeImageUrl = animeImageUrl ?: return
        val safeEpisodeIds = episodeIds ?: return
        if (currentEpisodeIndex < 0 || currentEpisodeIndex >= safeEpisodeIds.size) return

        val item = HistoryItem(
            animeId = safeAnimeId,
            episodeId = safeEpisodeIds[currentEpisodeIndex],
            episodeTitle = episodeTitle ?: "Episode", // Fallback for nullable title
            animeTitle = safeAnimeTitle,
            imageUrl = safeAnimeImageUrl,
            position = safePlayer.currentPosition,
            duration = safePlayer.duration,
            watchedAt = System.currentTimeMillis()
        )
        historyManager.saveHistory(item)
    }

    override fun onPause() {
        super.onPause()
        saveHistory()
        player?.pause()
    }

    override fun onStop() {
        super.onStop()
        releasePlayer()
    }

    private fun releasePlayer() {
        saveHistory()
        player?.release()
        player = null
    }

    companion object {
        const val EXTRA_VIDEOS = "EXTRA_VIDEOS"
        const val EXTRA_EPISODE_IDS = "EXTRA_EPISODE_IDS"
        const val EXTRA_CURRENT_EPISODE_INDEX = "EXTRA_CURRENT_EPISODE_INDEX"
        const val EXTRA_EPISODE_TITLE = "EXTRA_EPISODE_TITLE"
        const val EXTRA_ANIME_ID = "EXTRA_ANIME_ID"
        const val EXTRA_ANIME_TITLE = "EXTRA_ANIME_TITLE"
        const val EXTRA_ANIME_IMAGE_URL = "EXTRA_ANIME_IMAGE_URL"
    }
}
