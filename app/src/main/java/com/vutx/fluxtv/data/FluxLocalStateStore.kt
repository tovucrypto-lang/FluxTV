package com.vutx.fluxtv.data

import android.content.Context
import com.vutx.fluxtv.core.model.EqPreset
import com.vutx.fluxtv.core.model.LibraryFilter
import com.vutx.fluxtv.core.model.PlaybackOrderMode
import com.vutx.fluxtv.core.model.SoundEffectOption
import com.vutx.fluxtv.core.model.VideoDisplayMode

data class PersistedAppSettings(
    val auraIntensity: Float = 0.78f,
    val filterBySizeEnabled: Boolean = false,
    val minFileSizeKb: Int = 0,
    val filterByLengthEnabled: Boolean = false,
    val minAudioSeconds: Int = 40,
    val sleepTimerEnabled: Boolean = false,
    val sleepTimerMinutes: Int = 30,
    val bassBoost: Float = 0f,
    val replayGainEnabled: Boolean = true,
    val eqPreset: EqPreset = EqPreset.CUSTOM,
    val customEqBands: List<Float> = EqPreset.CUSTOM.bands,
    val soundEffect: SoundEffectOption = SoundEffectOption.SYSTEM_SPATIAL_AUDIO,
    val libraryFilter: LibraryFilter = LibraryFilter.MUSIC
)

enum class PersistedQueueType {
    LIBRARY,
    FOLDER,
    PLAYLIST
}

data class PersistedPlaybackState(
    val trackId: Long? = null,
    val contentUri: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queueType: PersistedQueueType = PersistedQueueType.LIBRARY,
    val queueFolderKey: String? = null,
    val queuePlaylistId: Long? = null,
    val orderMode: PlaybackOrderMode = PlaybackOrderMode.REPEAT_ALL,
    val videoMode: VideoDisplayMode = VideoDisplayMode.VIDEO
)

/**
 * 100% Offline SharedPreferences store for all user Settings and Player/Mini-Player session state.
 * Guarantees settings and playback position/source survive app close and process death.
 */
class FluxLocalStateStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): PersistedAppSettings {
        val eqPresetName = prefs.getString(KEY_EQ_PRESET, EqPreset.CUSTOM.name)
        val eqPreset = EqPreset.entries.firstOrNull { it.name == eqPresetName } ?: EqPreset.CUSTOM

        val soundEffectName = prefs.getString(KEY_SOUND_EFFECT, SoundEffectOption.SYSTEM_SPATIAL_AUDIO.name)
        val soundEffect = SoundEffectOption.entries.firstOrNull { it.name == soundEffectName }
            ?: SoundEffectOption.SYSTEM_SPATIAL_AUDIO

        val libFilterName = prefs.getString(KEY_LIBRARY_FILTER, LibraryFilter.MUSIC.name)
        val libFilter = LibraryFilter.entries.firstOrNull { it.name == libFilterName } ?: LibraryFilter.MUSIC

        val rawBands = prefs.getString(KEY_CUSTOM_EQ_BANDS, null)
        val customBands = rawBands
            ?.split(',')
            ?.mapNotNull { it.toFloatOrNull()?.coerceIn(-1f, 1f) }
            ?.takeIf { it.size == 10 }
            ?: EqPreset.CUSTOM.bands

        return PersistedAppSettings(
            auraIntensity = prefs.getFloat(KEY_AURA_INTENSITY, 0.78f).coerceIn(0.25f, 1f),
            filterBySizeEnabled = prefs.getBoolean(KEY_FILTER_SIZE_ENABLED, false),
            minFileSizeKb = prefs.getInt(KEY_MIN_FILE_SIZE_KB, 0).coerceIn(0, 2048),
            filterByLengthEnabled = prefs.getBoolean(KEY_FILTER_LENGTH_ENABLED, false),
            minAudioSeconds = prefs.getInt(KEY_MIN_AUDIO_SECONDS, 40).coerceIn(0, 300),
            sleepTimerEnabled = prefs.getBoolean(KEY_SLEEP_TIMER_ENABLED, false),
            sleepTimerMinutes = prefs.getInt(KEY_SLEEP_TIMER_MINUTES, 30).coerceIn(1, 90),
            bassBoost = prefs.getFloat(KEY_BASS_BOOST, 0f).coerceIn(0f, 1f),
            replayGainEnabled = prefs.getBoolean(KEY_REPLAY_GAIN_ENABLED, true),
            eqPreset = eqPreset,
            customEqBands = customBands,
            soundEffect = soundEffect,
            libraryFilter = libFilter
        )
    }

    fun saveSettings(settings: PersistedAppSettings) {
        prefs.edit()
            .putFloat(KEY_AURA_INTENSITY, settings.auraIntensity.coerceIn(0.25f, 1f))
            .putBoolean(KEY_FILTER_SIZE_ENABLED, settings.filterBySizeEnabled)
            .putInt(KEY_MIN_FILE_SIZE_KB, settings.minFileSizeKb.coerceIn(0, 2048))
            .putBoolean(KEY_FILTER_LENGTH_ENABLED, settings.filterByLengthEnabled)
            .putInt(KEY_MIN_AUDIO_SECONDS, settings.minAudioSeconds.coerceIn(0, 300))
            .putBoolean(KEY_SLEEP_TIMER_ENABLED, settings.sleepTimerEnabled)
            .putInt(KEY_SLEEP_TIMER_MINUTES, settings.sleepTimerMinutes.coerceIn(1, 90))
            .putFloat(KEY_BASS_BOOST, settings.bassBoost.coerceIn(0f, 1f))
            .putBoolean(KEY_REPLAY_GAIN_ENABLED, settings.replayGainEnabled)
            .putString(KEY_EQ_PRESET, settings.eqPreset.name)
            .putString(KEY_CUSTOM_EQ_BANDS, settings.customEqBands.joinToString(","))
            .putString(KEY_SOUND_EFFECT, settings.soundEffect.name)
            .putString(KEY_LIBRARY_FILTER, settings.libraryFilter.name)
            .apply()
    }

    fun loadPlaybackState(): PersistedPlaybackState {
        val hasTrackId = prefs.contains(KEY_PB_TRACK_ID)
        val trackId = if (hasTrackId) prefs.getLong(KEY_PB_TRACK_ID, -1L).takeIf { it >= 0L } else null
        val contentUri = prefs.getString(KEY_PB_CONTENT_URI, null)?.takeIf { it.isNotBlank() }
        val positionMs = prefs.getLong(KEY_PB_POSITION_MS, 0L).coerceAtLeast(0L)
        val durationMs = prefs.getLong(KEY_PB_DURATION_MS, 0L).coerceAtLeast(0L)

        val qTypeName = prefs.getString(KEY_PB_QUEUE_TYPE, PersistedQueueType.LIBRARY.name)
        val queueType = PersistedQueueType.entries.firstOrNull { it.name == qTypeName }
            ?: PersistedQueueType.LIBRARY
        val folderKey = prefs.getString(KEY_PB_QUEUE_FOLDER_KEY, null)?.takeIf { it.isNotBlank() }
        val playlistId = if (prefs.contains(KEY_PB_QUEUE_PLAYLIST_ID)) {
            prefs.getLong(KEY_PB_QUEUE_PLAYLIST_ID, -1L).takeIf { it >= 0L }
        } else null

        val orderName = prefs.getString(KEY_PB_ORDER_MODE, PlaybackOrderMode.REPEAT_ALL.name)
        val orderMode = PlaybackOrderMode.entries.firstOrNull { it.name == orderName }
            ?: PlaybackOrderMode.REPEAT_ALL

        val videoModeName = prefs.getString(KEY_PB_VIDEO_MODE, VideoDisplayMode.VIDEO.name)
        val videoMode = VideoDisplayMode.entries.firstOrNull { it.name == videoModeName }
            ?: VideoDisplayMode.VIDEO

        return PersistedPlaybackState(
            trackId = trackId,
            contentUri = contentUri,
            positionMs = positionMs,
            durationMs = durationMs,
            queueType = queueType,
            queueFolderKey = folderKey,
            queuePlaylistId = playlistId,
            orderMode = orderMode,
            videoMode = videoMode
        )
    }

    fun savePlaybackState(state: PersistedPlaybackState, immediate: Boolean = false) {
        val editor = prefs.edit()
            .putLong(KEY_PB_POSITION_MS, state.positionMs.coerceAtLeast(0L))
            .putLong(KEY_PB_DURATION_MS, state.durationMs.coerceAtLeast(0L))
            .putString(KEY_PB_QUEUE_TYPE, state.queueType.name)
            .putString(KEY_PB_ORDER_MODE, state.orderMode.name)
            .putString(KEY_PB_VIDEO_MODE, state.videoMode.name)

        if (state.trackId != null) editor.putLong(KEY_PB_TRACK_ID, state.trackId)
        else editor.remove(KEY_PB_TRACK_ID)

        if (state.contentUri != null) editor.putString(KEY_PB_CONTENT_URI, state.contentUri)
        else editor.remove(KEY_PB_CONTENT_URI)

        if (state.queueFolderKey != null) editor.putString(KEY_PB_QUEUE_FOLDER_KEY, state.queueFolderKey)
        else editor.remove(KEY_PB_QUEUE_FOLDER_KEY)

        if (state.queuePlaylistId != null) editor.putLong(KEY_PB_QUEUE_PLAYLIST_ID, state.queuePlaylistId)
        else editor.remove(KEY_PB_QUEUE_PLAYLIST_ID)

        if (immediate) editor.commit() else editor.apply()
    }

    /**
     * Picks a random greeting index in [0, totalCount) avoiding immediate repetition
     * from the last shown greeting, and records the update timestamp for 4-hour rotation.
     */
    fun pickNextGreetingIndex(totalCount: Int, nowMs: Long = System.currentTimeMillis()): Pair<Int, Long> {
        if (totalCount <= 1) return 0 to nowMs
        val lastIdx = prefs.getInt(KEY_GREETING_INDEX, -1)
        val candidates = (0 until totalCount).filter { it != lastIdx }
        val nextIdx = candidates.random()
        prefs.edit()
            .putInt(KEY_GREETING_INDEX, nextIdx)
            .putLong(KEY_GREETING_UPDATED_MS, nowMs)
            .apply()
        return nextIdx to nowMs
    }

    companion object {
        private const val PREFS_NAME = "fluxtv_app_state_store"

        // Settings keys
        private const val KEY_AURA_INTENSITY = "settings_aura_intensity"
        private const val KEY_FILTER_SIZE_ENABLED = "settings_filter_size_enabled"
        private const val KEY_MIN_FILE_SIZE_KB = "settings_min_file_size_kb"
        private const val KEY_FILTER_LENGTH_ENABLED = "settings_filter_length_enabled"
        private const val KEY_MIN_AUDIO_SECONDS = "settings_min_audio_seconds"
        private const val KEY_SLEEP_TIMER_ENABLED = "settings_sleep_timer_enabled"
        private const val KEY_SLEEP_TIMER_MINUTES = "settings_sleep_timer_minutes"
        private const val KEY_BASS_BOOST = "settings_bass_boost"
        private const val KEY_REPLAY_GAIN_ENABLED = "settings_replay_gain_enabled"
        private const val KEY_EQ_PRESET = "settings_eq_preset"
        private const val KEY_CUSTOM_EQ_BANDS = "settings_custom_eq_bands"
        private const val KEY_SOUND_EFFECT = "settings_sound_effect"
        private const val KEY_LIBRARY_FILTER = "settings_library_filter"

        // Playback & Queue state keys
        private const val KEY_PB_TRACK_ID = "playback_track_id"
        private const val KEY_PB_CONTENT_URI = "playback_content_uri"
        private const val KEY_PB_POSITION_MS = "playback_position_ms"
        private const val KEY_PB_DURATION_MS = "playback_duration_ms"
        private const val KEY_PB_QUEUE_TYPE = "playback_queue_type"
        private const val KEY_PB_QUEUE_FOLDER_KEY = "playback_queue_folder_key"
        private const val KEY_PB_QUEUE_PLAYLIST_ID = "playback_queue_playlist_id"
        private const val KEY_PB_ORDER_MODE = "playback_order_mode"
        private const val KEY_PB_VIDEO_MODE = "playback_video_mode"

        // Greeting rotation keys
        private const val KEY_GREETING_INDEX = "library_greeting_index"
        private const val KEY_GREETING_UPDATED_MS = "library_greeting_updated_ms"
    }
}
