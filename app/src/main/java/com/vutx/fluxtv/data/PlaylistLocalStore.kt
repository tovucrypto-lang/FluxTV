package com.vutx.fluxtv.data

import android.content.Context
import com.vutx.fluxtv.core.model.PlaylistItem
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight 100% offline local persistence for user playlists.
 * Survives process restarts without requiring any network or external permissions.
 */
class PlaylistLocalStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPlaylists(): List<PlaylistItem> {
        val raw = prefs.getString(KEY_PLAYLISTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val trackIdsJson = obj.optJSONArray("trackIds") ?: JSONArray()
                    val trackIds = buildList {
                        for (j in 0 until trackIdsJson.length()) {
                            add(trackIdsJson.getLong(j))
                        }
                    }
                    add(
                        PlaylistItem(
                            id = obj.getLong("id"),
                            name = obj.getString("name"),
                            trackIds = trackIds,
                            createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePlaylists(playlists: List<PlaylistItem>) {
        val array = JSONArray()
        playlists.forEach { playlist ->
            val tracksJson = JSONArray()
            playlist.trackIds.forEach { tracksJson.put(it) }
            val obj = JSONObject()
                .put("id", playlist.id)
                .put("name", playlist.name)
                .put("trackIds", tracksJson)
                .put("createdAtMs", playlist.createdAtMs)
            array.put(obj)
        }
        prefs.edit().putString(KEY_PLAYLISTS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "fluxtv_playlists_store"
        private const val KEY_PLAYLISTS = "playlists_json"
    }
}
