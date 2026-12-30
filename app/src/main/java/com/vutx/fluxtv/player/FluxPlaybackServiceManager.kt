package com.vutx.fluxtv.player

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.view.Surface
import com.vutx.fluxtv.core.model.EqPreset
import com.vutx.fluxtv.core.model.MediaItem
import com.vutx.fluxtv.core.model.PlaybackOrderMode
import com.vutx.fluxtv.core.model.PlaylistItem
import com.vutx.fluxtv.core.model.VideoDisplayMode
import com.vutx.fluxtv.data.FluxLocalStateStore
import com.vutx.fluxtv.data.LocalMediaArtworkLoader
import com.vutx.fluxtv.data.LocalMediaRepository
import com.vutx.fluxtv.data.PersistedPlaybackState
import com.vutx.fluxtv.data.PersistedQueueType
import com.vutx.fluxtv.data.PlaylistLocalStore
import com.vutx.fluxtv.widget.FluxWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PlaybackQueueSource {
    data object Library : PlaybackQueueSource
    data class Folder(val key: String) : PlaybackQueueSource
    data class Playlist(val id: Long) : PlaybackQueueSource
}

data class FluxPlaybackSnapshot(
    val currentItem: MediaItem? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isFavorite: Boolean = false,
    val orderMode: PlaybackOrderMode = PlaybackOrderMode.REPEAT_ALL,
    val videoMode: VideoDisplayMode = VideoDisplayMode.VIDEO,
    val queueSource: PlaybackQueueSource = PlaybackQueueSource.Library,
    val queueLabel: String = "Library",
    val queueTracks: List<MediaItem> = emptyList(),
    val playbackError: String? = null,
    val artworkBitmap: Bitmap? = null,
    val artworkDominantColorArgb: Long? = null
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Process-wide singleton playback hub shared by:
 * - Compose UI (FluxAppShell)
 * - Foreground Media Service (FluxPlaybackService -> Status Bar & Lock Screen)
 * - Android MediaSession (Lock Screen controls, Bluetooth/Headset media keys)
 * - Home Screen AppWidgets (4x1 Compact & 4x2 Expanded)
 */
object FluxPlaybackManager {

    const val FAVORITE_PLAYLIST_NAME = "Favorite"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var appContext: Context? = null
    private var controller: FluxMediaPlayerController? = null
    private var mediaSession: MediaSession? = null
    private var stateStore: FluxLocalStateStore? = null
    private var playlistStore: PlaylistLocalStore? = null
    private var mediaRepository: LocalMediaRepository? = null

    private var allItems: List<MediaItem> = emptyList()
    private var folderNames: Map<String, String> = emptyMap()
    private var playlistsCache: List<PlaylistItem> = emptyList()
    private var onPlaylistsChangedListener: ((List<PlaylistItem>) -> Unit)? = null

    private var tickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var artworkJob: Job? = null
    private var fallbackCdBitmap: Bitmap? = null

    private val _state = MutableStateFlow(FluxPlaybackSnapshot())
    val state: StateFlow<FluxPlaybackSnapshot> = _state.asStateFlow()

    val sessionToken: MediaSession.Token?
        get() = mediaSession?.sessionToken

    @Synchronized
    fun ensureInitialized(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        stateStore = FluxLocalStateStore(ctx)
        playlistStore = PlaylistLocalStore(ctx)
        mediaRepository = LocalMediaRepository(ctx)
        playlistsCache = playlistStore!!.loadPlaylists()

        val saved = stateStore!!.loadPlaybackState()
        val restoredQueueSource = when (saved.queueType) {
            PersistedQueueType.FOLDER -> saved.queueFolderKey
                ?.let { PlaybackQueueSource.Folder(it) }
                ?: PlaybackQueueSource.Library
            PersistedQueueType.PLAYLIST -> saved.queuePlaylistId
                ?.let { PlaybackQueueSource.Playlist(it) }
                ?: PlaybackQueueSource.Library
            PersistedQueueType.LIBRARY -> PlaybackQueueSource.Library
        }

        _state.value = FluxPlaybackSnapshot(
            positionMs = saved.positionMs,
            durationMs = saved.durationMs,
            orderMode = saved.orderMode,
            videoMode = saved.videoMode,
            queueSource = restoredQueueSource
        )

        val savedSettings = stateStore!!.loadSettings()
        controller = FluxMediaPlayerController(
            context = ctx,
            onPrepared = { durMs ->
                _state.update { cur ->
                    cur.copy(
                        durationMs = durMs.takeIf { it > 0L } ?: cur.durationMs,
                        playbackError = null
                    )
                }
                syncSystemMediaAndWidgets()
            },
            onCompletion = {
                scope.launch { stepQueue(+1, fromCompletion = true) }
            },
            onError = { errMsg ->
                _state.update { it.copy(playbackError = errMsg, isPlaying = false) }
                stopTicker()
                syncSystemMediaAndWidgets()
            }
        ).apply {
            val bands = if (savedSettings.eqPreset == EqPreset.CUSTOM) {
                savedSettings.customEqBands
            } else {
                savedSettings.eqPreset.bands
            }
            updateEqualizerBands(bands)
            updateBassBoost(savedSettings.bassBoost)
        }

        mediaSession = MediaSession(ctx, "FluxTVSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = play()
                override fun onPause() = pause()
                override fun onSkipToNext() = stepQueue(+1)
                override fun onSkipToPrevious() = stepQueue(-1)
                override fun onSeekTo(pos: Long) = seekTo(pos)
                override fun onStop() = pause()
            })
            isActive = true
        }
    }

    fun setPlaylistsListener(listener: ((List<PlaylistItem>) -> Unit)?) {
        onPlaylistsChangedListener = listener
    }

    fun syncPlaylists(playlists: List<PlaylistItem>) {
        playlistsCache = playlists
        val cur = _state.value
        val fav = isTrackFavorited(cur.currentItem?.id)
        val (qLabel, qTracks) = resolveQueue(cur.queueSource)
        _state.update {
            it.copy(
                isFavorite = fav,
                queueLabel = qLabel,
                queueTracks = qTracks
            )
        }
        syncSystemMediaAndWidgets()
    }

    /**
     * Called when MediaStore finishes scanning (from UI or cold-start Widget action).
     */
    fun updateMediaCatalog(items: List<MediaItem>, folderDisplayMap: Map<String, String>) {
        allItems = items
        folderNames = folderDisplayMap

        val cur = _state.value
        val saved = stateStore?.loadPlaybackState()

        val matched = cur.currentItem?.let { existing ->
            items.firstOrNull { it.id == existing.id }
        } ?: saved?.trackId?.let { savedId ->
            items.firstOrNull { it.id == savedId }
        } ?: saved?.contentUri?.let { savedUri ->
            items.firstOrNull { it.contentUri == savedUri }
        } ?: items.firstOrNull()

        val (qLabel, qTracks) = resolveQueue(cur.queueSource)

        if (matched != null) {
            val isSameTrack = cur.currentItem?.id == matched.id ||
                (cur.currentItem == null && (saved?.trackId == matched.id || saved?.contentUri == matched.contentUri))
            val effectiveDur = if (isSameTrack && cur.durationMs > 0L) cur.durationMs else matched.durationMs
            val effectivePos = if (isSameTrack) cur.positionMs.coerceIn(0L, effectiveDur.coerceAtLeast(0L)) else 0L
            _state.update {
                it.copy(
                    currentItem = matched,
                    durationMs = effectiveDur,
                    positionMs = effectivePos,
                    isFavorite = isTrackFavorited(matched.id),
                    queueLabel = qLabel,
                    queueTracks = qTracks
                )
            }
            loadArtworkFor(matched)
        } else {
            _state.update {
                it.copy(
                    currentItem = null,
                    isPlaying = false,
                    positionMs = 0L,
                    durationMs = 0L,
                    isFavorite = false,
                    queueLabel = qLabel,
                    queueTracks = qTracks,
                    artworkBitmap = null,
                    artworkDominantColorArgb = null
                )
            }
        }
        syncSystemMediaAndWidgets()
    }

    /**
     * Ensures catalog is loaded even when triggered from a Home Screen Widget after cold start.
     */
    fun ensureCatalogLoadedThen(context: Context, action: () -> Unit) {
        ensureInitialized(context)
        if (_state.value.currentItem != null && allItems.isNotEmpty()) {
            action()
            return
        }
        val repo = mediaRepository ?: return
        scope.launch {
            if (LocalMediaRepository.hasAnyMediaPermission(context)) {
                val snapshot = repo.scanDeviceMedia()
                val fMap = snapshot.folders.associate { it.key to it.displayName }
                updateMediaCatalog(snapshot.items, fMap)
            }
            action()
        }
    }

    fun playTrack(track: MediaItem, newQueueSource: PlaybackQueueSource? = null) {
        val ctx = appContext ?: return
        val effectiveSource = newQueueSource ?: _state.value.queueSource
        val (qLabel, qTracks) = resolveQueue(effectiveSource)

        _state.update {
            it.copy(
                currentItem = track,
                isPlaying = true,
                positionMs = 0L,
                durationMs = track.durationMs,
                isFavorite = isTrackFavorited(track.id),
                videoMode = VideoDisplayMode.VIDEO,
                queueSource = effectiveSource,
                queueLabel = qLabel,
                queueTracks = qTracks,
                playbackError = null
            )
        }

        controller?.loadAndPlay(track, autoPlay = true, initialPositionMs = 0L)
        loadArtworkFor(track)
        startTicker()
        persistState(immediate = false)
        startOrUpdateForegroundService(ctx, promoteForeground = true)
        syncSystemMediaAndWidgets()
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) pause() else play()
    }

    fun play() {
        val ctx = appContext ?: return
        val track = _state.value.currentItem ?: return
        val ctrl = controller ?: return

        if (!ctrl.isLoadedFor(track.contentUri)) {
            ctrl.loadAndPlay(
                item = track,
                autoPlay = true,
                initialPositionMs = _state.value.positionMs
            )
        } else {
            ctrl.play()
        }
        _state.update { it.copy(isPlaying = true, playbackError = null) }
        startTicker()
        startOrUpdateForegroundService(ctx, promoteForeground = true)
        syncSystemMediaAndWidgets()
    }

    fun pause() {
        val ctx = appContext ?: return
        val track = _state.value.currentItem
        val ctrl = controller
        val livePos = if (track != null && ctrl != null && ctrl.isLoadedFor(track.contentUri)) {
            ctrl.currentPositionMs()
        } else {
            _state.value.positionMs
        }
        ctrl?.pause()
        stopTicker()
        _state.update { it.copy(isPlaying = false, positionMs = livePos) }
        persistState(immediate = true)
        startOrUpdateForegroundService(ctx, promoteForeground = false)
        syncSystemMediaAndWidgets()
    }

    fun seekTo(positionMs: Long) {
        val dur = _state.value.durationMs
        val clamped = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        controller?.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
        persistState(immediate = false)
        syncSystemMediaAndWidgets()
    }

    fun seekBy(deltaMs: Long) {
        val cur = _state.value
        val track = cur.currentItem ?: return
        val ctrl = controller
        val livePos = if (ctrl != null && ctrl.isLoadedFor(track.contentUri)) {
            ctrl.currentPositionMs()
        } else {
            cur.positionMs
        }
        val dur = ctrl?.durationMs()?.takeIf { it > 0L }
            ?: cur.durationMs.takeIf { it > 0L }
            ?: track.durationMs
        val target = if (dur > 0L) {
            (livePos + deltaMs).coerceIn(0L, dur)
        } else {
            (livePos + deltaMs).coerceAtLeast(0L)
        }
        seekTo(target)
    }

    fun stepQueue(direction: Int, fromCompletion: Boolean = false) {
        val cur = _state.value
        val track = cur.currentItem ?: return
        val queue = cur.queueTracks.ifEmpty { allItems }
        if (queue.isEmpty()) return

        if (cur.orderMode == PlaybackOrderMode.REPEAT_ONE) {
            seekTo(0L)
            if (fromCompletion || cur.isPlaying) {
                play()
            }
            return
        }

        val currentPos = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val nextTrack = if (cur.orderMode == PlaybackOrderMode.SHUFFLE && queue.size > 1) {
            queue.filter { it.id != track.id }.random()
        } else {
            val nextIdx = (currentPos + direction + queue.size) % queue.size
            queue[nextIdx]
        }
        playTrack(nextTrack)
    }

    fun cycleOrderMode() {
        _state.update { it.copy(orderMode = it.orderMode.next()) }
        persistState(immediate = false)
        syncSystemMediaAndWidgets()
    }

    fun setVideoMode(mode: VideoDisplayMode) {
        if (mode == VideoDisplayMode.AUDIO_ONLY) {
            controller?.attachVideoSurface(null)
        }
        _state.update { it.copy(videoMode = mode) }
        persistState(immediate = false)
    }

    fun attachVideoSurface(surface: Surface?) {
        controller?.attachVideoSurface(surface)
    }

    fun updateEqualizerBands(bands: List<Float>) {
        controller?.updateEqualizerBands(bands)
    }

    fun updateBassBoost(level: Float) {
        controller?.updateBassBoost(level)
    }

    fun toggleFavoriteCurrentTrack() {
        val track = _state.value.currentItem ?: return
        val pStore = playlistStore ?: return
        val existingFav = playlistsCache.firstOrNull {
            it.name.equals(FAVORITE_PLAYLIST_NAME, ignoreCase = true)
        }
        val updated = if (existingFav == null) {
            val newFav = PlaylistItem(
                id = System.currentTimeMillis(),
                name = FAVORITE_PLAYLIST_NAME,
                trackIds = listOf(track.id)
            )
            listOf(newFav) + playlistsCache
        } else if (track.id in existingFav.trackIds) {
            playlistsCache.map { pl ->
                if (pl.id == existingFav.id) {
                    pl.copy(trackIds = pl.trackIds.filterNot { id -> id == track.id })
                } else pl
            }
        } else {
            playlistsCache.map { pl ->
                if (pl.id == existingFav.id) {
                    pl.copy(trackIds = (pl.trackIds + track.id).distinct())
                } else pl
            }
        }
        playlistsCache = updated
        pStore.savePlaylists(updated)
        onPlaylistsChangedListener?.invoke(updated)

        val (qLabel, qTracks) = resolveQueue(_state.value.queueSource)
        _state.update {
            it.copy(
                isFavorite = isTrackFavorited(track.id),
                queueLabel = qLabel,
                queueTracks = qTracks
            )
        }
        syncSystemMediaAndWidgets()
    }

    fun configureSleepTimer(
        enabled: Boolean,
        minutes: Int,
        onTimerFinished: () -> Unit
    ) {
        sleepTimerJob?.cancel()
        if (!enabled) {
            controller?.setVolume(1f)
            return
        }
        sleepTimerJob = scope.launch {
            var remainingSec = minutes.coerceIn(1, 90) * 60
            while (remainingSec > 0) {
                if (remainingSec <= 15) {
                    controller?.setVolume(remainingSec / 15f)
                } else {
                    controller?.setVolume(1f)
                }
                delay(1000L)
                remainingSec -= 1
            }
            pause()
            controller?.setVolume(1f)
            onTimerFinished()
        }
    }

    fun persistState(immediate: Boolean = false) {
        val store = stateStore ?: return
        val cur = _state.value
        val track = cur.currentItem ?: return
        val ctrl = controller
        val livePos = if (ctrl != null && ctrl.isLoadedFor(track.contentUri)) {
            ctrl.currentPositionMs()
        } else {
            cur.positionMs
        }
        val liveDur = ctrl?.durationMs()?.takeIf { it > 0L }
            ?: cur.durationMs.takeIf { it > 0L }
            ?: track.durationMs

        val (qType, qFolderKey, qPlaylistId) = when (val src = cur.queueSource) {
            PlaybackQueueSource.Library -> Triple(PersistedQueueType.LIBRARY, null, null)
            is PlaybackQueueSource.Folder -> Triple(PersistedQueueType.FOLDER, src.key, null)
            is PlaybackQueueSource.Playlist -> Triple(PersistedQueueType.PLAYLIST, null, src.id)
        }
        store.savePlaybackState(
            PersistedPlaybackState(
                trackId = track.id,
                contentUri = track.contentUri,
                positionMs = livePos,
                durationMs = liveDur,
                queueType = qType,
                queueFolderKey = qFolderKey,
                queuePlaylistId = qPlaylistId,
                orderMode = cur.orderMode,
                videoMode = cur.videoMode
            ),
            immediate = immediate
        )
    }

    fun getNotificationArtworkOrDefault(): Bitmap {
        _state.value.artworkBitmap?.let { return it }
        fallbackCdBitmap?.let { return it }
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                intArrayOf(0xFF0863F2.toInt(), 0xFF1FA0EF.toInt(), 0xFF7D0FF0.toInt()),
                floatArrayOf(0f, 0.486f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = 0x26FFFFFF
        }
        canvas.drawCircle(size / 2f, size / 2f, size * 0.32f, glowPaint)
        canvas.drawCircle(size / 2f, size / 2f, size * 0.44f, glowPaint)
        fallbackCdBitmap = bmp
        return bmp
    }

    private fun loadArtworkFor(track: MediaItem) {
        val ctx = appContext ?: return
        artworkJob?.cancel()
        val cached = LocalMediaArtworkLoader.peek(track, 512)
        if (cached != null) {
            _state.update {
                if (it.currentItem?.id == track.id) {
                    it.copy(
                        artworkBitmap = cached.androidBitmap,
                        artworkDominantColorArgb = cached.dominantColorArgb
                    )
                } else it
            }
            syncSystemMediaAndWidgets()
            return
        }
        _state.update {
            if (it.currentItem?.id == track.id) {
                it.copy(artworkBitmap = null, artworkDominantColorArgb = null)
            } else it
        }
        artworkJob = scope.launch {
            val loaded = LocalMediaArtworkLoader.load(ctx, track, 512)
            _state.update {
                if (it.currentItem?.id == track.id) {
                    it.copy(
                        artworkBitmap = loaded?.androidBitmap,
                        artworkDominantColorArgb = loaded?.dominantColorArgb
                    )
                } else it
            }
            syncSystemMediaAndWidgets()
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            var tickCount = 0
            while (_state.value.isPlaying) {
                val cur = _state.value
                val track = cur.currentItem ?: break
                val ctrl = controller ?: break
                if (ctrl.isLoadedFor(track.contentUri)) {
                    val dur = ctrl.durationMs().takeIf { it > 0L } ?: cur.durationMs
                    val pos = ctrl.currentPositionMs()
                    _state.update { it.copy(positionMs = pos, durationMs = dur) }
                    tickCount += 1
                    if (tickCount % 8 == 0) {
                        persistState(immediate = false)
                        updateMediaSessionPlaybackState()
                        appContext?.let { FluxWidgetUpdater.updateAll(it) }
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun isTrackFavorited(trackId: Long?): Boolean {
        if (trackId == null) return false
        val fav = playlistsCache.firstOrNull {
            it.name.equals(FAVORITE_PLAYLIST_NAME, ignoreCase = true)
        }
        return fav?.trackIds?.contains(trackId) == true
    }

    private fun resolveQueue(source: PlaybackQueueSource): Pair<String, List<MediaItem>> {
        return when (source) {
            PlaybackQueueSource.Library -> "Library" to allItems
            is PlaybackQueueSource.Folder -> {
                val displayName = folderNames[source.key] ?: source.key.substringAfterLast('/')
                val tracks = allItems.filter { it.folderPath == source.key }.ifEmpty { allItems }
                "Folder · $displayName" to tracks
            }
            is PlaybackQueueSource.Playlist -> {
                val pl = playlistsCache.firstOrNull { it.id == source.id }
                val tracks = pl?.trackIds?.mapNotNull { id -> allItems.firstOrNull { it.id == id } }.orEmpty()
                if (pl != null && tracks.isNotEmpty()) {
                    "Playlist · ${pl.name}" to tracks
                } else {
                    "Library" to allItems
                }
            }
        }
    }

    private fun updateMediaSessionMetadata() {
        val session = mediaSession ?: return
        val cur = _state.value
        val track = cur.currentItem ?: return
        val art = getNotificationArtworkOrDefault()
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, cur.queueLabel)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, cur.durationMs.coerceAtLeast(0L))
            .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art)
            .build()
        session.setMetadata(metadata)
    }

    private fun updateMediaSessionPlaybackState() {
        val session = mediaSession ?: return
        val cur = _state.value
        val pbState = if (cur.isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        val speed = if (cur.isPlaying) 1.0f else 0f
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_STOP

        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(pbState, cur.positionMs.coerceAtLeast(0L), speed)
                .build()
        )
    }

    private fun startOrUpdateForegroundService(context: Context, promoteForeground: Boolean) {
        val intent = Intent(context, FluxPlaybackService::class.java).apply {
            action = if (promoteForeground) {
                FluxPlaybackService.ACTION_START_OR_UPDATE
            } else {
                FluxPlaybackService.ACTION_UPDATE_PAUSED
            }
        }
        runCatching {
            if (promoteForeground && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    fun syncSystemMediaAndWidgets() {
        val ctx = appContext ?: return
        updateMediaSessionMetadata()
        updateMediaSessionPlaybackState()
        if (_state.value.currentItem != null && (_state.value.isPlaying || FluxPlaybackService.isRunning)) {
            startOrUpdateForegroundService(ctx, promoteForeground = _state.value.isPlaying)
        }
        FluxWidgetUpdater.updateAll(ctx)
    }
}
