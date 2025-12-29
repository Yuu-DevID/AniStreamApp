package com.streaming.anistream.model

import com.google.gson.annotations.SerializedName

data class ScheduleResponse(
    @SerializedName("data") val data: List<ScheduleItem>
)

data class ScheduleItem(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("broadcast") val broadcast: String?,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("latest_episode") val latestEpisode: Int?,
    @SerializedName("type") val type: String? // Added type field
)

data class GenreItem(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("slug") val slug: String,
    @SerializedName("series_count") val seriesCount: Int?
)

// Helper class for UI sectioning
data class ScheduleSection(
    val dayName: String,
    val items: List<ScheduleItem>
)
