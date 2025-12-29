package com.streaming.anistream.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.streaming.anistream.model.HistoryItem

class HistoryManager(context: Context) {

    private val prefs = context.getSharedPreferences("anistream_history", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveHistory(item: HistoryItem) {
        val history = getAllHistory().toMutableMap()
        history[item.episodeId] = item
        val json = gson.toJson(history)
        prefs.edit().putString("watch_history", json).apply()
    }

    fun getHistory(episodeId: String): HistoryItem? {
        return getAllHistory()[episodeId]
    }

    fun getAllHistory(): Map<String, HistoryItem> {
        val json = prefs.getString("watch_history", null)
        return if (json != null) {
            val type = object : TypeToken<Map<String, HistoryItem>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyMap()
        }
    }
}
