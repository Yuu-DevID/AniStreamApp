package com.streaming.anistream.model

import com.google.gson.annotations.SerializedName

data class HomeResponse(
    @SerializedName("home") val homeSections: List<HomeSection>,
    @SerializedName("updated") val updatedAnime: List<UpdatedAnime>
)

data class HomeSection(
    @SerializedName("title") val title: String,
    @SerializedName("type") val type: String,
    @SerializedName("data") val data: List<AnimeItem>
)

data class AnimeItem(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("latest_episode") val latestEpisode: Int?,
    @SerializedName("type") val type: String? // Added type field
)

data class UpdatedAnime(
    @SerializedName("id") val id: String,
    @SerializedName("number") val episodeNumber: Int,
    @SerializedName("seri") val series: SeriesInfo,
    @SerializedName("total_views") val totalViews: Int
)

data class SeriesInfo(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("rating") val rating: Double?
)

data class GenreAnimeResponse(
    @SerializedName("data") val data: List<AnimeItem>
)
