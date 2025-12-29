package com.streaming.anistream.model

data class HistoryItem(
    val animeId: String,
    val episodeId: String,
    val episodeTitle: String,
    val animeTitle: String,
    val imageUrl: String,
    var position: Long,
    var duration: Long,
    var watchedAt: Long
)
