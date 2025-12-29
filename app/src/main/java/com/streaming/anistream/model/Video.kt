package com.streaming.anistream.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Video(
    val id: String,
    val quality: String,
    val streaming_url: String
) : Parcelable
