package com.streaming.anistream.network

import com.streaming.anistream.model.AnimeDetailResponse
import com.streaming.anistream.model.GenreAnimeResponse
import com.streaming.anistream.model.GenreItem
import com.streaming.anistream.model.HomeResponse
import com.streaming.anistream.model.ScheduleResponse
import com.streaming.anistream.model.VideoResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("api/anime/home")
    fun getHomeData(): Call<HomeResponse>

    @GET("api/anime/schedule")
    fun getScheduleData(): Call<ScheduleResponse>

    @GET("api/anime/genre")
    fun getGenreData(): Call<List<GenreItem>>

    @GET("api/anime/genre/{genreId}")
    fun getAnimeByGenre(
        @Path("genreId") genreId: String,
        @Query("page") page: Int
    ): Call<GenreAnimeResponse>

    @GET("api/anime/search/{query}")
    fun searchAnime(
        @Path("query") query: String,
        @Query("page") page: Int
    ): Call<GenreAnimeResponse>

    @GET("api/anime/series/{id}")
    fun getAnimeDetail(
        @Path("id") id: String
    ): Call<AnimeDetailResponse>

    @GET("api/anime/episode/{id}/videos")
    fun getEpisodeVideos(
        @Path("id") id: String
    ): Call<VideoResponse>
}
