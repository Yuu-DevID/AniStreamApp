package com.streaming.anistream.model

import com.google.gson.annotations.SerializedName

data class AnimeDetailResponse(
    @SerializedName("data") val data: AnimeDetail
)

data class AnimeDetail(
    val id: String,
    val title: String,
    @SerializedName("title_english") val titleEnglish: String?,
    @SerializedName("title_japanese") val titleJapanese: String?,
    @SerializedName("image_url") val imageUrl: String,
    val synopsis: String?,
    val rating: Double?,
    val type: String?,
    @SerializedName("season_status") val status: String?,
    @SerializedName("total_views") val totalViews: Int?,
    @SerializedName("release_date") val releaseDate: String?,
    val genres: List<GenreWrapper>?,
    val episodes: List<Episode>?,
    val recommendations: List<Recommendation>?
)

data class GenreWrapper(
    val genre: GenreItem
)

data class Episode(
    val id: String,
    val number: Int,
    @SerializedName("title_indonesian") val title: String?,
    @SerializedName("thumbnail_url") val thumbnailUrl: String?,
    @SerializedName("date_created") val dateCreated: String?
)

data class Recommendation(
    val id: String,
    val title: String,
    @SerializedName("image_url") val imageUrl: String
)
