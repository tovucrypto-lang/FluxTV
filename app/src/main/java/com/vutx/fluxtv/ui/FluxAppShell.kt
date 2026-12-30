package com.vutx.fluxtv.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.vutx.fluxtv.R
import com.vutx.fluxtv.data.FluxLocalStateStore
import com.vutx.fluxtv.data.LocalMediaRepository
import com.vutx.fluxtv.data.PersistedAppSettings
import com.vutx.fluxtv.data.PlaylistLocalStore
import com.vutx.fluxtv.data.rememberMediaArtwork
import com.vutx.fluxtv.player.FluxPlaybackManager
import com.vutx.fluxtv.player.PlaybackQueueSource
import com.vutx.fluxtv.core.designsystem.component.AudioVideoModeToggle
import com.vutx.fluxtv.core.designsystem.component.AuraAmbientBackground
import com.vutx.fluxtv.core.designsystem.component.AuraBadgeTone
import com.vutx.fluxtv.core.designsystem.component.AuraBottomSheet
import com.vutx.fluxtv.core.designsystem.component.AuraFilterPill
import com.vutx.fluxtv.core.designsystem.component.AuraFormatBadge
import com.vutx.fluxtv.core.designsystem.component.AuraGlassCard
import com.vutx.fluxtv.core.designsystem.component.AuraMoreMenu
import com.vutx.fluxtv.core.designsystem.component.AuraMoreMenuItem
import com.vutx.fluxtv.core.designsystem.component.AuraRadioOptionCard
import com.vutx.fluxtv.core.designsystem.component.AuraSearchField
import com.vutx.fluxtv.core.designsystem.component.AuraSectionHeader
import com.vutx.fluxtv.core.designsystem.component.AuraSlider
import com.vutx.fluxtv.core.designsystem.component.AuraSplashScreen
import com.vutx.fluxtv.core.designsystem.component.AuraSwipeRevealDeleteRow
import com.vutx.fluxtv.core.designsystem.component.AuraToggleSwitch
import com.vutx.fluxtv.core.designsystem.component.EqPresetGrid
import com.vutx.fluxtv.core.designsystem.component.FloatingAuraMiniPlayer
import com.vutx.fluxtv.core.designsystem.component.RoundedWaveformScrubber
import com.vutx.fluxtv.core.designsystem.component.SpinningCdWithVisualizer
import com.vutx.fluxtv.core.designsystem.component.TenBandGraphicEqualizer
import com.vutx.fluxtv.core.designsystem.icon.FluxIconStyle
import com.vutx.fluxtv.core.designsystem.icon.FluxIcons
import com.vutx.fluxtv.core.designsystem.illustration.AuraIllustration
import com.vutx.fluxtv.core.designsystem.illustration.AuraIllustrationType
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens
import com.vutx.fluxtv.core.designsystem.theme.FluxTvTheme
import com.vutx.fluxtv.core.designsystem.theme.LocalAuraPalette
import com.vutx.fluxtv.core.model.EqPreset
import com.vutx.fluxtv.core.model.FolderNode
import com.vutx.fluxtv.core.model.LibraryFilter
import com.vutx.fluxtv.core.model.MediaItem
import com.vutx.fluxtv.core.model.MediaType
import com.vutx.fluxtv.core.model.PlaybackOrderMode
import com.vutx.fluxtv.core.model.PlaylistItem
import com.vutx.fluxtv.core.model.SoundEffectOption
import com.vutx.fluxtv.core.model.VideoDisplayMode

private enum class MainTab { LIBRARY, FOLDERS, PLAYLISTS }

private const val FAVORITE_PLAYLIST_NAME = FluxPlaybackManager.FAVORITE_PLAYLIST_NAME
private const val GREETING_ROTATION_INTERVAL_MS = 4L * 60L * 60L * 1000L // 4 hours

@Composable
fun FluxAppShell(
    openPlayerSignal: Int = 0,
    isInPipMode: Boolean = false,
    onEnterPipMode: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaRepository = remember(context) { LocalMediaRepository(context) }
    val playlistStore = remember(context) { PlaylistLocalStore(context) }
    val stateStore = remember(context) { FluxLocalStateStore(context) }

    remember(context) {
        FluxPlaybackManager.ensureInitialized(context)
        true
    }
    val playback by FluxPlaybackManager.state.collectAsState()

    val initialSettings = remember(stateStore) { stateStore.loadSettings() }
    val welcomeGreetings = remember(context) {
        context.resources.getStringArray(R.array.welcome_greetings).toList()
    }
    val initialGreeting = remember(stateStore, welcomeGreetings.size) {
        stateStore.pickNextGreetingIndex(welcomeGreetings.size)
    }
    var greetingIndex by remember { mutableIntStateOf(initialGreeting.first) }
    var greetingUpdatedAtMs by remember { mutableLongStateOf(initialGreeting.second) }

    fun rotateGreetingIfFourHoursElapsed() {
        val now = System.currentTimeMillis()
        if (now - greetingUpdatedAtMs >= GREETING_ROTATION_INTERVAL_MS) {
            val (nextIdx, ts) = stateStore.pickNextGreetingIndex(welcomeGreetings.size, now)
            greetingIndex = nextIdx
            greetingUpdatedAtMs = ts
        }
    }

    // Automatically rotate greeting every 4 hours while app stays open
    LaunchedEffect(greetingUpdatedAtMs, welcomeGreetings.size) {
        val elapsed = (System.currentTimeMillis() - greetingUpdatedAtMs).coerceAtLeast(0L)
        val remaining = (GREETING_ROTATION_INTERVAL_MS - elapsed).coerceAtLeast(1_000L)
        delay(remaining)
        rotateGreetingIfFourHoursElapsed()
    }

    var hasMediaPermission by remember { mutableStateOf(LocalMediaRepository.hasAnyMediaPermission(context)) }
    var hasRequestedPermission by remember { mutableStateOf(false) }
    var isScanningMedia by remember { mutableStateOf(false) }
    var rawDeviceItems by remember { mutableStateOf<List<MediaItem>>(emptyList()) }

    var playlists by remember { mutableStateOf(playlistStore.loadPlaylists()) }
    var showCreatePlaylistSheet by remember { mutableStateOf(false) }
    var selectedPlaylistId by remember { mutableStateOf<Long?>(null) }
    var showAddTracksFromFolder by remember { mutableStateOf(false) }
    var selectedFolderKey by remember { mutableStateOf<String?>(null) }

    var currentTab by remember { mutableStateOf(MainTab.LIBRARY) }
    var filter by remember { mutableStateOf(initialSettings.libraryFilter) }
    var showNowPlaying by remember { mutableStateOf(openPlayerSignal > 0) }
    var isVideoFullScreen by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showAudioEffects by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(openPlayerSignal == 0) }

    // Exit fullscreen automatically when entering PiP, switching to Audio mode, or closing Player
    LaunchedEffect(isInPipMode, showNowPlaying, playback.videoMode, playback.currentItem?.id) {
        if (isInPipMode || !showNowPlaying || playback.videoMode == VideoDisplayMode.AUDIO_ONLY || playback.currentItem?.supportsVideoToggle != true) {
            isVideoFullScreen = false
        }
    }

    // Open Now Playing directly when launched from Notification or Home Screen Widget
    LaunchedEffect(openPlayerSignal) {
        if (openPlayerSignal > 0) {
            showSplash = false
            showNowPlaying = true
        }
    }

    // Persisted user Settings restored immediately on launch
    var auraIntensity by remember { mutableFloatStateOf(initialSettings.auraIntensity) }
    var filterBySizeEnabled by remember { mutableStateOf(initialSettings.filterBySizeEnabled) }
    var minFileSizeKb by remember { mutableIntStateOf(initialSettings.minFileSizeKb) }
    var filterByLengthEnabled by remember { mutableStateOf(initialSettings.filterByLengthEnabled) }
    var minAudioSeconds by remember { mutableIntStateOf(initialSettings.minAudioSeconds) }
    var sleepTimerEnabled by remember { mutableStateOf(initialSettings.sleepTimerEnabled) }
    var sleepTimerMinutes by remember { mutableIntStateOf(initialSettings.sleepTimerMinutes) }
    var bassBoost by remember { mutableFloatStateOf(initialSettings.bassBoost) }
    var replayGainEnabled by remember { mutableStateOf(initialSettings.replayGainEnabled) }
    var eqPreset by remember { mutableStateOf(initialSettings.eqPreset) }
    var customEqBands by remember { mutableStateOf(initialSettings.customEqBands) }
    var selectedSoundEffect by remember { mutableStateOf(initialSettings.soundEffect) }

    // Persist every Settings change immediately so it applies on every future app launch
    LaunchedEffect(
        auraIntensity,
        filterBySizeEnabled,
        minFileSizeKb,
        filterByLengthEnabled,
        minAudioSeconds,
        sleepTimerEnabled,
        sleepTimerMinutes,
        bassBoost,
        replayGainEnabled,
        eqPreset,
        customEqBands,
        selectedSoundEffect,
        filter
    ) {
        stateStore.saveSettings(
            PersistedAppSettings(
                auraIntensity = auraIntensity,
                filterBySizeEnabled = filterBySizeEnabled,
                minFileSizeKb = minFileSizeKb,
                filterByLengthEnabled = filterByLengthEnabled,
                minAudioSeconds = minAudioSeconds,
                sleepTimerEnabled = sleepTimerEnabled,
                sleepTimerMinutes = sleepTimerMinutes,
                bassBoost = bassBoost,
                replayGainEnabled = replayGainEnabled,
                eqPreset = eqPreset,
                customEqBands = customEqBands,
                soundEffect = selectedSoundEffect,
                libraryFilter = filter
            )
        )
    }

    fun triggerDeviceScan() {
        val granted = LocalMediaRepository.hasAnyMediaPermission(context)
        hasMediaPermission = granted
        if (!granted) {
            rawDeviceItems = emptyList()
            return
        }
        scope.launch {
            isScanningMedia = true
            val snapshot = mediaRepository.scanDeviceMedia()
            rawDeviceItems = snapshot.items
            isScanningMedia = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasRequestedPermission = true
        triggerDeviceScan()
    }

    // Keep playlists synced two-way with FluxPlaybackManager (Notification & Widget Favorite button)
    DisposableEffect(Unit) {
        FluxPlaybackManager.setPlaylistsListener { updated ->
            playlists = updated
        }
        onDispose {
            FluxPlaybackManager.setPlaylistsListener(null)
        }
    }
    LaunchedEffect(playlists) {
        FluxPlaybackManager.syncPlaylists(playlists)
    }

    // Persist playback state on pause/stop and refresh MediaStore on resume (never kill background playback)
    DisposableEffect(context) {
        val lifecycleOwner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    triggerDeviceScan()
                    rotateGreetingIfFourHoursElapsed()
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    FluxPlaybackManager.persistState(immediate = true)
                }
                else -> Unit
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            FluxPlaybackManager.persistState(immediate = true)
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }

    // Initial scan if permission already granted, and prompt for Media + Notification permissions on first run
    LaunchedEffect(showSplash) {
        val hasMedia = LocalMediaRepository.hasAnyMediaPermission(context)
        if (hasMedia) {
            triggerDeviceScan()
        }
        val needsNotifPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (!showSplash && !hasRequestedPermission && (!hasMedia || needsNotifPermission)) {
            hasRequestedPermission = true
            permissionLauncher.launch(LocalMediaRepository.requiredPermissions())
        }
    }

    // Apply user's Settings filters (By size & By length) to real scanned files
    val visibleItems = remember(rawDeviceItems, filterBySizeEnabled, minFileSizeKb, filterByLengthEnabled, minAudioSeconds) {
        rawDeviceItems.filter { item ->
            val sizeOk = !filterBySizeEnabled || item.sizeBytes >= minFileSizeKb * 1024L
            val lengthOk = !filterByLengthEnabled || item.durationMs >= minAudioSeconds * 1000L
            sizeOk && lengthOk
        }
    }

    val visibleFolders = remember(visibleItems) {
        visibleItems
            .groupBy { it.folderPath }
            .map { (folderKey, group) ->
                val displayName = group.firstOrNull()?.folderDisplayName
                    ?.ifBlank { folderKey.substringAfterLast('/') }
                    ?: folderKey.substringAfterLast('/')
                val breadcrumb = "On this device › " + folderKey.split('/').filter { it.isNotBlank() }.joinToString(" › ")
                FolderNode(
                    key = folderKey,
                    displayName = displayName,
                    relativePath = breadcrumb,
                    audioCount = group.count { it.type == MediaType.AUDIO },
                    videoCount = group.count { it.type == MediaType.VIDEO }
                )
            }
            .sortedBy { it.displayName.lowercase() }
    }

    // Feed live catalog into FluxPlaybackManager so Foreground Service & Widgets stay in sync
    LaunchedEffect(visibleItems, visibleFolders) {
        FluxPlaybackManager.updateMediaCatalog(
            items = visibleItems,
            folderDisplayMap = visibleFolders.associate { it.key to it.displayName }
        )
    }

    val activeEqBands = if (eqPreset == EqPreset.CUSTOM) customEqBands else eqPreset.bands
    val selectedPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }
    val selectedFolder = visibleFolders.firstOrNull { it.key == selectedFolderKey }
    val currentItem = playback.currentItem

    fun startTrack(track: MediaItem, newQueueSource: PlaybackQueueSource? = null, openPlayer: Boolean = false) {
        FluxPlaybackManager.playTrack(track, newQueueSource)
        if (openPlayer) {
            showNowPlaying = true
        }
    }

    // Sync hardware Equalizer, BassBoost & Sleep Timer with process-wide playback hub
    LaunchedEffect(activeEqBands) {
        FluxPlaybackManager.updateEqualizerBands(activeEqBands)
    }
    LaunchedEffect(bassBoost) {
        FluxPlaybackManager.updateBassBoost(bassBoost)
    }
    LaunchedEffect(sleepTimerEnabled, sleepTimerMinutes) {
        FluxPlaybackManager.configureSleepTimer(sleepTimerEnabled, sleepTimerMinutes) {
            sleepTimerEnabled = false
        }
    }

    val currentArtworkBitmap = remember(playback.artworkBitmap) {
        playback.artworkBitmap?.asImageBitmap()
    }

    FluxTvTheme(
        seedColor = Color(playback.artworkDominantColorArgb ?: currentItem?.seedColorArgb ?: 0xFF1FA0EFL),
        auraIntensity = auraIntensity
    ) {
        if (isInPipMode && currentItem != null && currentItem.supportsVideoToggle) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                VideoTextureSurface(
                    onAttachVideoSurface = { surface ->
                        FluxPlaybackManager.attachVideoSurface(surface)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                AuraAmbientBackground {
                    when {
                        showNowPlaying && currentItem != null && isVideoFullScreen &&
                            currentItem.supportsVideoToggle && playback.videoMode == VideoDisplayMode.VIDEO -> {
                            val effectiveDurationMs = playback.durationMs.takeIf { it > 0L } ?: currentItem.durationMs
                            FullScreenVideoOverlay(
                                item = currentItem.copy(durationMs = effectiveDurationMs),
                                isPlaying = playback.isPlaying,
                                progress = playback.progress,
                                onAttachVideoSurface = { surface ->
                                    FluxPlaybackManager.attachVideoSurface(surface)
                                },
                                onProgressChange = { newProgress ->
                                    val targetMs = (newProgress.coerceIn(0f, 1f) * effectiveDurationMs).toLong()
                                    FluxPlaybackManager.seekTo(targetMs)
                                },
                                onPlayPauseToggle = { FluxPlaybackManager.togglePlayPause() },
                                onRewind10s = { FluxPlaybackManager.seekBy(-10_000L) },
                                onForward10s = { FluxPlaybackManager.seekBy(+10_000L) },
                                onEnterPipMode = {
                                    isVideoFullScreen = false
                                    onEnterPipMode()
                                },
                                onExitFullScreen = { isVideoFullScreen = false }
                            )
                        }

                        showNowPlaying && currentItem != null -> {
                            val effectiveDurationMs = playback.durationMs.takeIf { it > 0L } ?: currentItem.durationMs
                            NowPlayingOverlay(
                                item = currentItem.copy(durationMs = effectiveDurationMs),
                                artwork = currentArtworkBitmap,
                                isPlaying = playback.isPlaying,
                                isFavorite = playback.isFavorite,
                                orderMode = playback.orderMode,
                                queueLabel = playback.queueLabel,
                                queueTracks = playback.queueTracks,
                                playlists = playlists,
                                sleepTimerEnabled = sleepTimerEnabled,
                                sleepTimerMinutes = sleepTimerMinutes,
                                selectedEqPreset = eqPreset,
                                eqBands = activeEqBands,
                                progress = playback.progress,
                                playbackError = playback.playbackError,
                                videoMode = playback.videoMode,
                                onVideoModeChange = { mode ->
                                    FluxPlaybackManager.setVideoMode(mode)
                                },
                                onAttachVideoSurface = { surface ->
                                    FluxPlaybackManager.attachVideoSurface(surface)
                                },
                                onProgressChange = { newProgress ->
                                    val targetMs = (newProgress.coerceIn(0f, 1f) * effectiveDurationMs).toLong()
                                    FluxPlaybackManager.seekTo(targetMs)
                                },
                                onPlayPauseToggle = { FluxPlaybackManager.togglePlayPause() },
                                onCycleOrderMode = { FluxPlaybackManager.cycleOrderMode() },
                                onSelectQueueTrack = { chosen ->
                                    startTrack(chosen, openPlayer = false)
                                },
                                onSleepTimerToggle = { sleepTimerEnabled = it },
                                onSleepTimerMinutesChange = { sleepTimerMinutes = it.coerceIn(1, 90) },
                                onSelectEqPreset = { chosen -> eqPreset = chosen },
                                onEqBandChange = { index, level ->
                                    val updated = activeEqBands.toMutableList()
                                    if (index in updated.indices) {
                                        updated[index] = level.coerceIn(-1f, 1f)
                                    }
                                    customEqBands = updated
                                    eqPreset = EqPreset.CUSTOM
                                },
                                onToggleFavorite = {
                                    FluxPlaybackManager.toggleFavoriteCurrentTrack()
                                },
                                onAddTrackToPlaylist = { playlistId ->
                                    val updated = playlists.map { pl ->
                                        if (pl.id == playlistId) {
                                            pl.copy(trackIds = (pl.trackIds + currentItem.id).distinct())
                                        } else pl
                                    }
                                    playlists = updated
                                    playlistStore.savePlaylists(updated)
                                },
                                onCreatePlaylistFromPlayer = {
                                    showCreatePlaylistSheet = true
                                },
                                onNext = { FluxPlaybackManager.stepQueue(+1) },
                                onPrevious = { FluxPlaybackManager.stepQueue(-1) },
                                onRewind10s = { FluxPlaybackManager.seekBy(-10_000L) },
                                onForward10s = { FluxPlaybackManager.seekBy(+10_000L) },
                                onEnterPipMode = onEnterPipMode,
                                onEnterFullScreen = { isVideoFullScreen = true },
                                onDismiss = {
                                    isVideoFullScreen = false
                                    FluxPlaybackManager.attachVideoSurface(null)
                                    showNowPlaying = false
                                }
                            )
                        }

                    showAudioEffects -> AudioEffectsOverlay(
                        selectedSoundEffect = selectedSoundEffect,
                        selectedPreset = eqPreset,
                        eqBands = activeEqBands,
                        bassBoost = bassBoost,
                        replayGainEnabled = replayGainEnabled,
                        onSelectSoundEffect = { selectedSoundEffect = it },
                        onSelectPreset = { chosen ->
                            eqPreset = chosen
                        },
                        onEqBandChange = { index, level ->
                            val updated = activeEqBands.toMutableList()
                            if (index in updated.indices) {
                                updated[index] = level.coerceIn(-1f, 1f)
                            }
                            customEqBands = updated
                            eqPreset = EqPreset.CUSTOM
                        },
                        onBassBoostChange = { bassBoost = it },
                        onReplayGainToggle = { replayGainEnabled = it },
                        onBack = { showAudioEffects = false }
                    )

                    showSettings -> SettingsOverlay(
                        auraIntensity = auraIntensity,
                        filterBySizeEnabled = filterBySizeEnabled,
                        minFileSizeKb = minFileSizeKb,
                        filterByLengthEnabled = filterByLengthEnabled,
                        minAudioSeconds = minAudioSeconds,
                        sleepTimerEnabled = sleepTimerEnabled,
                        sleepTimerMinutes = sleepTimerMinutes,
                        onAuraIntensityChange = { auraIntensity = it },
                        onFilterBySizeToggle = { filterBySizeEnabled = it },
                        onMinFileSizeKbChange = { minFileSizeKb = it.coerceIn(0, 2048) },
                        onFilterByLengthToggle = { filterByLengthEnabled = it },
                        onMinAudioSecondsChange = { minAudioSeconds = it.coerceIn(0, 300) },
                        onSleepTimerToggle = { sleepTimerEnabled = it },
                        onSleepTimerMinutesChange = { sleepTimerMinutes = it.coerceIn(1, 90) },
                        onOpenAudioEffects = { showAudioEffects = true },
                        onDismiss = { showSettings = false }
                    )

                    selectedFolder != null -> FolderDetailOverlay(
                        folder = selectedFolder,
                        allTracks = visibleItems,
                        onPlayTrack = { track ->
                            startTrack(track, newQueueSource = PlaybackQueueSource.Folder(selectedFolder.key), openPlayer = true)
                        },
                        onBack = { selectedFolderKey = null }
                    )

                    selectedPlaylist != null && showAddTracksFromFolder -> AddTracksOverlay(
                        playlist = selectedPlaylist,
                        allTracks = visibleItems,
                        onAddTracks = { newIds ->
                            val mergedIds = (selectedPlaylist.trackIds + newIds).distinct()
                            val updated = playlists.map {
                                if (it.id == selectedPlaylist.id) it.copy(trackIds = mergedIds) else it
                            }
                            playlists = updated
                            playlistStore.savePlaylists(updated)
                            showAddTracksFromFolder = false
                        },
                        onBack = { showAddTracksFromFolder = false }
                    )

                    selectedPlaylist != null -> PlaylistDetailOverlay(
                        playlist = selectedPlaylist,
                        allTracks = rawDeviceItems,
                        onPlayTrack = { track ->
                            startTrack(track, newQueueSource = PlaybackQueueSource.Playlist(selectedPlaylist.id), openPlayer = true)
                        },
                        onAddNewClick = { showAddTracksFromFolder = true },
                        onRemoveTrack = { trackId ->
                            val updated = playlists.map {
                                if (it.id == selectedPlaylist.id) {
                                    it.copy(trackIds = it.trackIds.filterNot { id -> id == trackId })
                                } else it
                            }
                            playlists = updated
                            playlistStore.savePlaylists(updated)
                        },
                        onDeletePlaylist = {
                            val updated = playlists.filterNot { it.id == selectedPlaylist.id }
                            playlists = updated
                            playlistStore.savePlaylists(updated)
                            selectedPlaylistId = null
                            showAddTracksFromFolder = false
                        },
                        onBack = {
                            selectedPlaylistId = null
                            showAddTracksFromFolder = false
                        }
                    )

                    else -> Column(modifier = Modifier.fillMaxSize()) {
                        // Main Tab Content
                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                MainTab.LIBRARY -> LibraryTabContent(
                                    greetingText = welcomeGreetings.getOrElse(greetingIndex) {
                                        stringResource(R.string.greeting_evening)
                                    },
                                    items = visibleItems,
                                    filter = filter,
                                    hasPermission = hasMediaPermission,
                                    hasRequestedPermission = hasRequestedPermission,
                                    isScanning = isScanningMedia,
                                    onFilterChange = { filter = it },
                                    onSettingsClick = { showSettings = true },
                                    onGrantPermissionClick = {
                                        hasRequestedPermission = true
                                        permissionLauncher.launch(LocalMediaRepository.requiredPermissions())
                                    },
                                    onOpenAppSettingsClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                    Uri.fromParts("package", context.packageName, null)
                                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    },
                                    onRescanClick = { triggerDeviceScan() },
                                    onItemClick = { clicked ->
                                        startTrack(clicked, newQueueSource = PlaybackQueueSource.Library, openPlayer = true)
                                    }
                                )
                                MainTab.FOLDERS -> FoldersTabContent(
                                    folders = visibleFolders,
                                    hasPermission = hasMediaPermission,
                                    onGrantPermissionClick = {
                                        hasRequestedPermission = true
                                        permissionLauncher.launch(LocalMediaRepository.requiredPermissions())
                                    },
                                    onRescanClick = { triggerDeviceScan() },
                                    onOpenFolder = { folder -> selectedFolderKey = folder.key }
                                )
                                MainTab.PLAYLISTS -> PlaylistsTabContent(
                                    playlists = playlists,
                                    availableTrackIds = remember(rawDeviceItems) { rawDeviceItems.map { it.id }.toSet() },
                                    onCreatePlaylistClick = { showCreatePlaylistSheet = true },
                                    onOpenPlaylist = { playlist -> selectedPlaylistId = playlist.id }
                                )
                            }
                        }

                        // Floating Aura Mini-Player (only shown when device has at least one playable item)
                        if (currentItem != null) {
                            FloatingAuraMiniPlayer(
                                title = currentItem.title,
                                subtitle = "${currentItem.artist} · ${currentItem.formatBadge}",
                                isPlaying = playback.isPlaying,
                                progress = playback.progress,
                                artwork = currentArtworkBitmap,
                                onPlayPauseClick = { FluxPlaybackManager.togglePlayPause() },
                                onNextClick = { FluxPlaybackManager.stepQueue(+1) },
                                onClick = { showNowPlaying = true },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        // 3-Tab Bottom Navigation Bar
                        FluxBottomBar(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it }
                        )
                    }
                }
            }

            // Create Playlist Modal Bottom Sheet
            if (showCreatePlaylistSheet) {
                CreatePlaylistBottomSheet(
                    availableTracks = visibleItems,
                    onDismiss = { showCreatePlaylistSheet = false },
                    onCreate = { name, trackIds ->
                        val newItem = PlaylistItem(
                            id = System.currentTimeMillis(),
                            name = name,
                            trackIds = trackIds
                        )
                        val updated = listOf(newItem) + playlists
                        playlists = updated
                        playlistStore.savePlaylists(updated)
                        showCreatePlaylistSheet = false
                    }
                )
            }

            // 5.0-second Choreographed Aura Splash Screen on launch
            if (showSplash) {
                AuraSplashScreen(
                    copyrightText = stringResource(R.string.about_copyright),
                    durationMs = 5000L,
                    onSplashFinished = { showSplash = false },
                    footerBadge = {
                        Image(
                            painter = painterResource(R.drawable.ic_vutx_badge),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
        }
    }
}

@Composable
private fun LibraryTabContent(
    greetingText: String,
    items: List<MediaItem>,
    filter: LibraryFilter,
    hasPermission: Boolean,
    hasRequestedPermission: Boolean,
    isScanning: Boolean,
    onFilterChange: (LibraryFilter) -> Unit,
    onSettingsClick: () -> Unit,
    onGrantPermissionClick: () -> Unit,
    onOpenAppSettingsClick: () -> Unit,
    onRescanClick: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    val filtered = remember(items, filter) {
        when (filter) {
            LibraryFilter.ALL -> items
            LibraryFilter.MUSIC -> items.filter { it.type == MediaType.AUDIO }
            LibraryFilter.VIDEO -> items.filter { it.type == MediaType.VIDEO }
        }
    }
    val logoTopOffset = (LocalConfiguration.current.screenHeightDp / 7f).dp

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Positioned at 1/7 of total screen height from top
                    Spacer(modifier = Modifier.height(logoTopOffset))

                    // Transparent Aura Logo (no dark box), centered & larger
                    Image(
                        painter = painterResource(R.drawable.ic_fluxtv_icon_aura),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier.size(76.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Centered bilingual welcome greeting (randomized on launch & every 4 hours)
                    Text(
                        text = greetingText,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 19.sp,
                            lineHeight = 26.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = AuraFlowTokens.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // 32dp below greeting: Centered All / Music / Video filter tabs
                    Spacer(modifier = Modifier.height(32.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuraFilterPill(
                            label = stringResource(R.string.filter_all),
                            selected = filter == LibraryFilter.ALL,
                            onClick = { onFilterChange(LibraryFilter.ALL) }
                        )
                        AuraFilterPill(
                            label = stringResource(R.string.filter_music),
                            selected = filter == LibraryFilter.MUSIC,
                            onClick = { onFilterChange(LibraryFilter.MUSIC) }
                        )
                        AuraFilterPill(
                            label = stringResource(R.string.filter_video),
                            selected = filter == LibraryFilter.VIDEO,
                            onClick = { onFilterChange(LibraryFilter.VIDEO) }
                        )
                    }
                }
            }

            if (!hasPermission) {
                item {
                    AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AuraIllustration(
                                type = AuraIllustrationType.FOLDER_EMPTY,
                                modifier = Modifier.size(width = 168.dp, height = 120.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.media_permission_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = AuraFlowTokens.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.media_permission_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(AuraFlowTokens.BrandGradientBrush)
                                        .clickable(onClick = onGrantPermissionClick)
                                        .padding(horizontal = 18.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.media_permission_grant),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                                if (hasRequestedPermission) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(AuraFlowTokens.GlassSurface)
                                            .border(1.dp, AuraFlowTokens.GlassBorder, CircleShape)
                                            .clickable(onClick = onOpenAppSettingsClick)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.media_permission_open_settings),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AuraFlowTokens.TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (filtered.isEmpty() && !isScanning) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AuraIllustration(
                            type = AuraIllustrationType.FOLDER_EMPTY,
                            modifier = Modifier.size(width = 168.dp, height = 120.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.media_empty_device),
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(AuraFlowTokens.GlassSurface)
                                .border(1.dp, AuraFlowTokens.GlassBorder, CircleShape)
                                .clickable(onClick = onRescanClick)
                                .padding(horizontal = 18.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.media_rescan),
                                style = MaterialTheme.typography.labelMedium,
                                color = AuraFlowTokens.TextPrimary
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    MediaCollectionRow(item = item, onClick = { onItemClick(item) })
                }
            }
        }

        // Top-right Settings icon (clean, no background or border)
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 10.dp, end = 12.dp)
        ) {
            Icon(
                imageVector = FluxIcons.settings(FluxIconStyle.LINE),
                contentDescription = stringResource(R.string.settings_title),
                tint = AuraFlowTokens.TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    AuraSectionHeader(
        title = title,
        modifier = Modifier.padding(top = 6.dp)
    )
}

private fun formatFileSizeThreshold(sizeKb: Int): String {
    val kb = sizeKb.coerceIn(0, 2048)
    return when {
        kb < 1024 -> "${kb}KB"
        kb % 1024 == 0 -> "${kb / 1024}MB"
        else -> {
            val mbTenths = ((kb * 10) + 512) / 1024
            "${mbTenths / 10}.${mbTenths % 10}MB"
        }
    }
}

private fun formatLengthThreshold(totalSec: Int): String {
    val sec = totalSec.coerceIn(0, 300)
    val m = sec / 60
    val s = sec % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

@Composable
private fun SettingsOverlay(
    auraIntensity: Float,
    filterBySizeEnabled: Boolean,
    minFileSizeKb: Int,
    filterByLengthEnabled: Boolean,
    minAudioSeconds: Int,
    sleepTimerEnabled: Boolean,
    sleepTimerMinutes: Int,
    onAuraIntensityChange: (Float) -> Unit,
    onFilterBySizeToggle: (Boolean) -> Unit,
    onMinFileSizeKbChange: (Int) -> Unit,
    onFilterByLengthToggle: (Boolean) -> Unit,
    onMinAudioSecondsChange: (Int) -> Unit,
    onSleepTimerToggle: (Boolean) -> Unit,
    onSleepTimerMinutesChange: (Int) -> Unit,
    onOpenAudioEffects: () -> Unit,
    onDismiss: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen Header: Settings title using displayGreeting (displaySmall 26sp Bold)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.displaySmall, // displayGreeting
                        color = AuraFlowTokens.TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Text("✕", color = AuraFlowTokens.TextPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                }
                // 22dp + 12dp LazyColumn spacedBy + 6dp SettingsSectionHeader top = 40dp total gap
                Spacer(modifier = Modifier.height(22.dp))
            }
        }

        // ==================== SECTION 1: SLEEP TIMER ====================
        item { SettingsSectionHeader(stringResource(R.string.section_sleep_timer)) }

        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.sleep_timer_title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraFlowTokens.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.sleep_timer_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                        AuraToggleSwitch(
                            checked = sleepTimerEnabled,
                            onCheckedChange = onSleepTimerToggle
                        )
                    }

                    AnimatedVisibility(visible = sleepTimerEnabled) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.sleep_timer_fade_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                                Text(
                                    text = "$sleepTimerMinutes min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LocalAuraPalette.current.accent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            AuraSlider(
                                value = sleepTimerMinutes.toFloat(),
                                onValueChange = { onSleepTimerMinutesChange(it.toInt().coerceIn(1, 90)) },
                                valueRange = 1f..90f
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "1 min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                                Text(
                                    text = "90 min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==================== SECTION 2: HEADPHONES & AUDIO EFFECTS ====================
        item { SettingsSectionHeader(stringResource(R.string.section_audio_effects)) }

        item {
            AuraGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAudioEffects)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.section_audio_effects),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AuraFlowTokens.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.audio_effects_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Icon(
                        imageVector = FluxIcons.chevronRight(FluxIconStyle.LINE),
                        contentDescription = null,
                        tint = AuraFlowTokens.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // ==================== SECTION 3: FILTER AUDIO FILES ====================
        item { SettingsSectionHeader(stringResource(R.string.section_filter_audio)) }

        // By size (0KB .. 2MB)
        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.filter_by_size_title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraFlowTokens.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.filter_by_size_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                        AuraToggleSwitch(
                            checked = filterBySizeEnabled,
                            onCheckedChange = onFilterBySizeToggle
                        )
                    }

                    AnimatedVisibility(visible = filterBySizeEnabled) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "Hide files smaller than ${formatFileSizeThreshold(minFileSizeKb)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalAuraPalette.current.accent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            AuraSlider(
                                value = minFileSizeKb.toFloat(),
                                onValueChange = { onMinFileSizeKbChange(((it / 32f).toInt() * 32).coerceIn(0, 2048)) },
                                valueRange = 0f..2048f
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "0KB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                                Text(
                                    text = "2MB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // By length (0 sec .. 5 mins)
        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.filter_by_length_title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraFlowTokens.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.filter_by_length_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                        AuraToggleSwitch(
                            checked = filterByLengthEnabled,
                            onCheckedChange = onFilterByLengthToggle
                        )
                    }

                    AnimatedVisibility(visible = filterByLengthEnabled) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "Hide file shorter than ${formatLengthThreshold(minAudioSeconds)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalAuraPalette.current.accent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            AuraSlider(
                                value = minAudioSeconds.toFloat(),
                                onValueChange = { onMinAudioSecondsChange(((it / 5f).toInt() * 5).coerceIn(0, 300)) },
                                valueRange = 0f..300f
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "0 sec",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                                Text(
                                    text = "5 mins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuraFlowTokens.TextTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==================== SECTION 3: TOOL SETTINGS ====================
        item { SettingsSectionHeader(stringResource(R.string.section_tool_settings)) }

        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.aura_ambient_title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraFlowTokens.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.aura_ambient_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary
                            )
                        }
                        Text(
                            text = "${(auraIntensity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = LocalAuraPalette.current.accent,
                            modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AuraSlider(
                        value = auraIntensity,
                        onValueChange = onAuraIntensityChange
                    )
                }
            }
        }

        // About FluxTV footer card
        item {
            Spacer(modifier = Modifier.height(4.dp))
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_vutx_badge),
                        contentDescription = "Tô Vũ Logo",
                        modifier = Modifier.size(44.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.developed_by),
                            style = MaterialTheme.typography.titleMedium,
                            color = AuraFlowTokens.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.about_copyright),
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioEffectsOverlay(
    selectedSoundEffect: SoundEffectOption,
    selectedPreset: EqPreset,
    eqBands: List<Float>,
    bassBoost: Float,
    replayGainEnabled: Boolean,
    onSelectSoundEffect: (SoundEffectOption) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onEqBandChange: (Int, Float) -> Unit,
    onBassBoostChange: (Float) -> Unit,
    onReplayGainToggle: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    var showSoundEffectsSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Large Top App Bar: Back arrow on top, displayGreeting title below
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.offset(x = (-12).dp)
                ) {
                    Icon(
                        imageVector = FluxIcons.arrowLeft(FluxIconStyle.LINE),
                        contentDescription = "Back",
                        tint = AuraFlowTokens.TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.section_audio_effects),
                    style = MaterialTheme.typography.displaySmall, // displayGreeting (26sp Bold)
                    color = AuraFlowTokens.TextPrimary
                )
                // 28dp + 12dp LazyColumn spacedBy = 40dp total gap from app bar to content
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // 1. Card: Sound effects (value on right + right arrow, opens BottomSheet)
        item {
            AuraGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSoundEffectsSheet = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.sound_effects_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AuraFlowTokens.TextPrimary
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = selectedSoundEffect.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalAuraPalette.current.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = FluxIcons.chevronRight(FluxIconStyle.LINE),
                            contentDescription = null,
                            tint = AuraFlowTokens.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 2. Card: Bass Boost (with description + AuraSlider)
        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.bass_boost_title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraFlowTokens.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.bass_boost_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary
                            )
                        }
                        Text(
                            text = "${(bassBoost * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = LocalAuraPalette.current.accent,
                            modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AuraSlider(value = bassBoost, onValueChange = onBassBoostChange)
                }
            }
        }

        // 3. Card: ReplayGain Normalization
        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.replay_gain_title),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AuraFlowTokens.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.replay_gain_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    AuraToggleSwitch(checked = replayGainEnabled, onCheckedChange = onReplayGainToggle)
                }
            }
        }

        // ==================== SECTION: GRAPHIC EQUALIZER ====================
        item { SettingsSectionHeader(stringResource(R.string.graphic_eq_title)) }

        item {
            AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Block 1: Presets (3-column illustrated grid, default Custom, no right-side label)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.eq_presets_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = AuraFlowTokens.TextPrimary
                        )
                        EqPresetGrid(
                            selectedPreset = selectedPreset,
                            onSelectPreset = onSelectPreset
                        )
                    }

                    // Divider between Presets and Equalizer blocks
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(AuraFlowTokens.GlassBorder)
                    )

                    // Block 2: 10-Band Equalizer (100%, 50%, 0, -50%, -100%)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.eq_equalizer_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = AuraFlowTokens.TextPrimary
                        )
                        TenBandGraphicEqualizer(
                            bands = eqBands,
                            onBandChange = onEqBandChange
                        )
                    }
                }
            }
        }
    }

    if (showSoundEffectsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSoundEffectsSheet = false },
            sheetState = sheetState,
            containerColor = AuraFlowTokens.SurfaceElevated,
            contentColor = AuraFlowTokens.TextPrimary,
            shape = RoundedCornerShape(topStart = AuraFlowTokens.RadiusSheet, topEnd = AuraFlowTokens.RadiusSheet),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.sound_effects_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AuraFlowTokens.TextPrimary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(SoundEffectOption.entries, key = { it.name }) { option ->
                        AuraRadioOptionCard(
                            title = option.title,
                            description = option.description,
                            selected = option == selectedSoundEffect,
                            onClick = {
                                onSelectSoundEffect(option)
                                showSoundEffectsSheet = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaCollectionRow(
    item: MediaItem,
    onClick: () -> Unit
) {
    val thumb = rememberMediaArtwork(item, sizePx = 192)?.bitmap

    AuraGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (item.type == MediaType.AUDIO) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    AuraFlowTokens.BrandCobalt,
                                    Color(item.seedColorArgb),
                                    AuraFlowTokens.BrandViolet,
                                    AuraFlowTokens.BrandCobalt
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(AuraFlowTokens.BackgroundOled)
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 40.dp)
                        .clip(RoundedCornerShape(AuraFlowTokens.RadiusVideoThumb))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(item.seedColorArgb).copy(alpha = 0.65f), AuraFlowTokens.SurfaceCard)
                            )
                        )
                        .border(1.dp, AuraFlowTokens.GlassBorder, RoundedCornerShape(AuraFlowTokens.RadiusVideoThumb)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.24f))
                        )
                    }
                    Icon(
                        imageVector = FluxIcons.play(FluxIconStyle.SOLID),
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AuraFlowTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = AuraFlowTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AuraFormatBadge(
                text = item.formatBadge,
                tone = if (item.type == MediaType.AUDIO) AuraBadgeTone.LOSSLESS else AuraBadgeTone.VIDEO
            )
        }
    }
}

@Composable
private fun FoldersTabContent(
    folders: List<FolderNode>,
    hasPermission: Boolean,
    onGrantPermissionClick: () -> Unit,
    onRescanClick: () -> Unit,
    onOpenFolder: (FolderNode) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.tab_folders),
                style = MaterialTheme.typography.headlineSmall, // playerTitle (20sp Bold)
                color = AuraFlowTokens.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    // 28dp bottom + 12dp LazyColumn spacedBy = 40dp total gap to content
                    .padding(top = 12.dp, bottom = 28.dp)
            )
        }
        if (!hasPermission) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuraIllustration(
                        type = AuraIllustrationType.FOLDER_EMPTY,
                        modifier = Modifier.size(width = 180.dp, height = 128.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.media_permission_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = AuraFlowTokens.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AuraFlowTokens.BrandGradientBrush)
                            .clickable(onClick = onGrantPermissionClick)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.media_permission_grant),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        } else if (folders.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuraIllustration(
                        type = AuraIllustrationType.FOLDER_EMPTY,
                        modifier = Modifier.size(width = 180.dp, height = 128.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.media_empty_device),
                        style = MaterialTheme.typography.bodySmall,
                        color = AuraFlowTokens.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AuraFlowTokens.GlassSurface)
                            .border(1.dp, AuraFlowTokens.GlassBorder, CircleShape)
                            .clickable(onClick = onRescanClick)
                            .padding(horizontal = 18.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.media_rescan),
                            style = MaterialTheme.typography.labelMedium,
                            color = AuraFlowTokens.TextPrimary
                        )
                    }
                }
            }
        } else {
            items(folders, key = { it.key }) { folder ->
                AuraGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFolder(folder) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = FluxIcons.folder(FluxIconStyle.SOLID),
                            contentDescription = null,
                            tint = LocalAuraPalette.current.accent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = folder.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = AuraFlowTokens.TextPrimary
                            )
                            val countLabel = if (folder.totalCount == 1) "1 file" else "${folder.totalCount} files"
                            Text(
                                text = "${folder.relativePath} · $countLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = AuraFlowTokens.TextSecondary
                            )
                        }
                        Icon(
                            imageVector = FluxIcons.chevronRight(FluxIconStyle.LINE),
                            contentDescription = null,
                            tint = AuraFlowTokens.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderDetailOverlay(
    folder: FolderNode,
    allTracks: List<MediaItem>,
    onPlayTrack: (MediaItem) -> Unit,
    onBack: () -> Unit
) {
    val folderTracks = remember(folder, allTracks) {
        allTracks.filter { it.folderPath == folder.key }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.offset(x = (-12).dp)
                ) {
                    Icon(
                        imageVector = FluxIcons.arrowLeft(FluxIconStyle.LINE),
                        contentDescription = "Back",
                        tint = AuraFlowTokens.TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = folder.displayName,
                    style = MaterialTheme.typography.displaySmall,
                    color = AuraFlowTokens.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                val countText = if (folderTracks.size == 1) "1 file" else "${folderTracks.size} files"
                Text(
                    text = "${folder.relativePath} · $countText",
                    style = MaterialTheme.typography.bodySmall,
                    color = AuraFlowTokens.TextSecondary
                )
                // 28dp + 12dp LazyColumn spacedBy = 40dp total gap from app bar to content
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        if (folderTracks.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuraIllustration(
                        type = AuraIllustrationType.FOLDER_EMPTY,
                        modifier = Modifier.size(width = 180.dp, height = 128.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "This folder has no media files.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuraFlowTokens.TextSecondary
                    )
                }
            }
        } else {
            items(folderTracks, key = { it.id }) { track ->
                MediaCollectionRow(
                    item = track,
                    onClick = { onPlayTrack(track) }
                )
            }
        }
    }
}

@Composable
private fun PlaylistsTabContent(
    playlists: List<PlaylistItem>,
    availableTrackIds: Set<Long>,
    onCreatePlaylistClick: () -> Unit,
    onOpenPlaylist: (PlaylistItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        if (playlists.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.tab_playlists),
                    style = MaterialTheme.typography.headlineSmall, // playerTitle (20sp Bold)
                    color = AuraFlowTokens.TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))
                AuraIllustration(
                    type = AuraIllustrationType.PLAYLISTS_EMPTY,
                    modifier = Modifier.size(width = 212.dp, height = 152.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.playlists_empty_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuraFlowTokens.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AuraFlowTokens.BrandGradientBrush)
                        .clickable(onClick = onCreatePlaylistClick)
                        .padding(horizontal = 22.dp, vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.create_playlist),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.weight(1.25f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.tab_playlists),
                        style = MaterialTheme.typography.headlineSmall, // playerTitle (20sp Bold)
                        color = AuraFlowTokens.TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            // 28dp bottom + 12dp LazyColumn spacedBy = 40dp total gap to content
                            .padding(top = 12.dp, bottom = 28.dp)
                    )
                }
                items(playlists, key = { it.id }) { playlist ->
                    AuraGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPlaylist(playlist) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isFavoritePlaylist = playlist.name.equals(FAVORITE_PLAYLIST_NAME, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AuraFlowTokens.BrandGradientBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavoritePlaylist) {
                                        FluxIcons.favorite(FluxIconStyle.SOLID)
                                    } else {
                                        FluxIcons.playlist(FluxIconStyle.SOLID)
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AuraFlowTokens.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val count = playlist.trackIds.count { it in availableTrackIds }
                                Text(
                                    text = if (count == 1) "1 track" else "$count tracks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuraFlowTokens.TextSecondary
                                )
                            }
                            Icon(
                                imageVector = FluxIcons.chevronRight(FluxIconStyle.LINE),
                                contentDescription = null,
                                tint = AuraFlowTokens.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Top-right borderless "+" icon button to create additional playlists
            IconButton(
                onClick = onCreatePlaylistClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 12.dp)
            ) {
                Icon(
                    imageVector = FluxIcons.plus(FluxIconStyle.LINE),
                    contentDescription = stringResource(R.string.create_playlist),
                    tint = AuraFlowTokens.TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePlaylistBottomSheet(
    availableTracks: List<MediaItem>,
    onDismiss: () -> Unit,
    onCreate: (name: String, trackIds: List<Long>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalAuraPalette.current
    var name by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var selectedTrackIds by remember { mutableStateOf(setOf<Long>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AuraFlowTokens.SurfaceElevated,
        contentColor = AuraFlowTokens.TextPrimary,
        shape = RoundedCornerShape(topStart = AuraFlowTokens.RadiusSheet, topEnd = AuraFlowTokens.RadiusSheet),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.create_playlist),
                style = MaterialTheme.typography.headlineSmall,
                color = AuraFlowTokens.TextPrimary
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (showError && it.isNotBlank()) showError = false
                },
                label = { Text(stringResource(R.string.playlist_name_label)) },
                placeholder = { Text(stringResource(R.string.playlist_name_placeholder)) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text(stringResource(R.string.playlist_name_empty_error), color = AuraFlowTokens.SemanticError) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = AuraFlowTokens.GlassBorderStrong,
                    focusedLabelColor = palette.accent,
                    unfocusedLabelColor = AuraFlowTokens.TextSecondary,
                    focusedTextColor = AuraFlowTokens.TextPrimary,
                    unfocusedTextColor = AuraFlowTokens.TextPrimary,
                    cursorColor = palette.accent,
                    focusedContainerColor = AuraFlowTokens.GlassSurface,
                    unfocusedContainerColor = AuraFlowTokens.GlassSurface
                ),
                shape = RoundedCornerShape(AuraFlowTokens.RadiusRow),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.playlist_select_tracks),
                style = MaterialTheme.typography.labelMedium,
                color = AuraFlowTokens.TextSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                availableTracks.forEach { track ->
                    val checked = track.id in selectedTrackIds
                    AuraRadioOptionCard(
                        title = track.title,
                        description = "${track.artist} · ${track.formatBadge}",
                        selected = checked,
                        onClick = {
                            selectedTrackIds = if (checked) selectedTrackIds - track.id else selectedTrackIds + track.id
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(AuraFlowTokens.GlassSurface)
                        .border(1.dp, AuraFlowTokens.GlassBorder, CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.playlist_cancel_action),
                        style = MaterialTheme.typography.labelMedium,
                        color = AuraFlowTokens.TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(AuraFlowTokens.BrandGradientBrush)
                        .clickable {
                            val trimmed = name.trim()
                            if (trimmed.isEmpty()) {
                                showError = true
                            } else {
                                onCreate(trimmed, selectedTrackIds.toList())
                            }
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.playlist_create_action),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailOverlay(
    playlist: PlaylistItem,
    allTracks: List<MediaItem>,
    onPlayTrack: (MediaItem) -> Unit,
    onAddNewClick: () -> Unit,
    onRemoveTrack: (Long) -> Unit,
    onDeletePlaylist: () -> Unit,
    onBack: () -> Unit
) {
    val tracks = remember(playlist, allTracks) {
        playlist.trackIds.mapNotNull { id -> allTracks.firstOrNull { it.id == id } }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.offset(x = (-12).dp)
                    ) {
                        Icon(
                            imageVector = FluxIcons.arrowLeft(FluxIconStyle.LINE),
                            contentDescription = "Back",
                            tint = AuraFlowTokens.TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    // Add new & Delete playlist icons (borderless, matching top-bar icon convention)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.offset(x = 8.dp)
                    ) {
                        IconButton(onClick = onAddNewClick) {
                            Icon(
                                imageVector = FluxIcons.plus(FluxIconStyle.LINE),
                                contentDescription = stringResource(R.string.playlist_add_new),
                                tint = AuraFlowTokens.TextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(onClick = onDeletePlaylist) {
                            Icon(
                                imageVector = FluxIcons.delete(FluxIconStyle.LINE),
                                contentDescription = stringResource(R.string.playlist_delete_action),
                                tint = AuraFlowTokens.SemanticError,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.displaySmall,
                    color = AuraFlowTokens.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                val countLabel = if (tracks.size == 1) "1 track" else "${tracks.size} tracks"
                val subtitleText = if (tracks.isNotEmpty()) {
                    "$countLabel · ${stringResource(R.string.playlist_swipe_hint)}"
                } else {
                    countLabel
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = AuraFlowTokens.TextSecondary
                )
                // 28dp + 12dp LazyColumn spacedBy = 40dp total gap from app bar to content
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        if (tracks.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuraIllustration(
                        type = AuraIllustrationType.PLAYLISTS_EMPTY,
                        modifier = Modifier.size(width = 180.dp, height = 128.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "This playlist has no tracks yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuraFlowTokens.TextSecondary
                    )
                }
            }
        } else {
            items(tracks, key = { it.id }) { track ->
                SwipeToRevealDeleteTrackRow(
                    item = track,
                    onClick = { onPlayTrack(track) },
                    onDeleteTrack = { onRemoveTrack(track.id) }
                )
            }
        }
    }
}

/**
 * Swipe horizontally left on a playlist track card to smoothly reveal the Delete action.
 */
@Composable
private fun SwipeToRevealDeleteTrackRow(
    item: MediaItem,
    onClick: () -> Unit,
    onDeleteTrack: () -> Unit
) {
    AuraSwipeRevealDeleteRow(
        key = item.id,
        onDelete = onDeleteTrack,
        deleteContentDescription = stringResource(R.string.playlist_remove_track)
    ) { isSwipedOpen, closeSwipe ->
        MediaCollectionRow(
            item = item,
            onClick = {
                if (isSwipedOpen) closeSwipe() else onClick()
            }
        )
    }
}

/**
 * Full-screen alphabetical track picker with search by track title, opened from Playlist Detail.
 */
@Composable
private fun AddTracksOverlay(
    playlist: PlaylistItem,
    allTracks: List<MediaItem>,
    onAddTracks: (List<Long>) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTrackIds by remember { mutableStateOf(setOf<Long>()) }
    val existingIds = remember(playlist) { playlist.trackIds.toSet() }

    val availableTracks = remember(allTracks, existingIds) {
        allTracks
            .filterNot { it.id in existingIds }
            .sortedBy { it.title.lowercase() }
    }
    val filteredTracks = remember(availableTracks, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) availableTracks
        else availableTracks.filter { it.title.contains(q, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header + Search Bar + Section Title pinned cleanly above the alphabetical list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.offset(x = (-12).dp)
            ) {
                Icon(
                    imageVector = FluxIcons.arrowLeft(FluxIconStyle.LINE),
                    contentDescription = "Back",
                    tint = AuraFlowTokens.TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.playlist_add_new),
                style = MaterialTheme.typography.displaySmall,
                color = AuraFlowTokens.TextPrimary
            )
            // 40dp gap from app bar to search content
            Spacer(modifier = Modifier.height(AuraFlowTokens.AppBarContentSpacing))
            AuraSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.playlist_search_placeholder)
            )
            Spacer(modifier = Modifier.height(AuraFlowTokens.SectionTitleSpacing))
            AuraSectionHeader(title = stringResource(R.string.playlist_tracks_can_choose))
        }

        // Alphabetical Track List (excluding tracks already in playlist)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredTracks.isEmpty()) {
                item {
                    val noMoreAvailable = availableTracks.isEmpty()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AuraIllustration(
                            type = if (noMoreAvailable) AuraIllustrationType.SUCCESS else AuraIllustrationType.EMPTY_SEARCH,
                            modifier = Modifier.size(width = 180.dp, height = 128.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(
                                if (noMoreAvailable) R.string.playlist_all_tracks_added
                                else R.string.playlist_search_empty
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AuraFlowTokens.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredTracks, key = { it.id }) { track ->
                    val isSelected = track.id in selectedTrackIds
                    AuraRadioOptionCard(
                        title = track.title,
                        description = "${track.artist} · ${track.formatBadge}",
                        selected = isSelected,
                        onClick = {
                            selectedTrackIds = if (isSelected) {
                                selectedTrackIds - track.id
                            } else {
                                selectedTrackIds + track.id
                            }
                        }
                    )
                }
            }
        }

        // Bottom Sticky Action Bar when 1+ new tracks are selected
        AnimatedVisibility(visible = selectedTrackIds.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AuraFlowTokens.BackgroundOled.copy(alpha = 0.92f))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(AuraFlowTokens.BrandGradientBrush)
                        .clickable { onAddTracks(selectedTrackIds.toList()) }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val count = selectedTrackIds.size
                    Text(
                        text = if (count == 1) "Add 1 track to ${playlist.name}" else "Add $count tracks to ${playlist.name}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun formatTrackTime(durationMs: Long): String {
    val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0L) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NowPlayingOverlay(
    item: MediaItem,
    artwork: ImageBitmap?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    orderMode: PlaybackOrderMode,
    queueLabel: String,
    queueTracks: List<MediaItem>,
    playlists: List<PlaylistItem>,
    sleepTimerEnabled: Boolean,
    sleepTimerMinutes: Int,
    selectedEqPreset: EqPreset,
    eqBands: List<Float>,
    progress: Float,
    playbackError: String?,
    videoMode: VideoDisplayMode,
    onVideoModeChange: (VideoDisplayMode) -> Unit,
    onAttachVideoSurface: (Surface?) -> Unit,
    onProgressChange: (Float) -> Unit,
    onPlayPauseToggle: () -> Unit,
    onCycleOrderMode: () -> Unit,
    onSelectQueueTrack: (MediaItem) -> Unit,
    onSleepTimerToggle: (Boolean) -> Unit,
    onSleepTimerMinutesChange: (Int) -> Unit,
    onSelectEqPreset: (EqPreset) -> Unit,
    onEqBandChange: (Int, Float) -> Unit,
    onToggleFavorite: () -> Unit,
    onAddTrackToPlaylist: (Long) -> Unit,
    onCreatePlaylistFromPlayer: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRewind10s: () -> Unit,
    onForward10s: () -> Unit,
    onEnterPipMode: () -> Unit,
    onEnterFullScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showGraphicEqSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    val isVideoPlayerMode = item.supportsVideoToggle && videoMode == VideoDisplayMode.VIDEO
    val elapsedMs = (progress.coerceIn(0f, 1f) * item.durationMs).toLong()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.offset(x = (-12).dp)
            ) {
                Icon(
                    imageVector = FluxIcons.chevronDown(FluxIconStyle.LINE),
                    contentDescription = "Collapse",
                    tint = AuraFlowTokens.TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Strictly show Audio | Video toggle ONLY for Video files; no folder path text
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (item.supportsVideoToggle) {
                    AudioVideoModeToggle(
                        mode = videoMode,
                        onModeChange = onVideoModeChange,
                        audioLabel = stringResource(R.string.mode_audio),
                        videoLabel = stringResource(R.string.mode_video)
                    )
                }
            }

            // Favorite (white when not added, red solid when favorited) + More (vertical 3 dots)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset(x = 12.dp)
            ) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = FluxIcons.favorite(
                            if (isFavorite) FluxIconStyle.SOLID else FluxIconStyle.LINE
                        ),
                        contentDescription = "Favorite",
                        tint = if (isFavorite) AuraFlowTokens.SemanticError else AuraFlowTokens.TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Box {
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(
                            imageVector = FluxIcons.moreVertical(FluxIconStyle.LINE),
                            contentDescription = "More options",
                            tint = AuraFlowTokens.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    AuraMoreMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        AuraMoreMenuItem(
                            icon = FluxIcons.plus(FluxIconStyle.LINE),
                            label = stringResource(R.string.player_add_to_playlist),
                            onClick = {
                                showMoreMenu = false
                                showAddToPlaylistSheet = true
                            }
                        )
                        AuraMoreMenuItem(
                            icon = FluxIcons.sleepTimer(FluxIconStyle.LINE),
                            label = stringResource(R.string.sleep_timer_title),
                            iconTint = if (sleepTimerEnabled) LocalAuraPalette.current.accent else AuraFlowTokens.TextPrimary,
                            trailingBadge = if (sleepTimerEnabled) "${sleepTimerMinutes}m" else null,
                            onClick = {
                                showMoreMenu = false
                                showSleepTimerSheet = true
                            }
                        )
                        AuraMoreMenuItem(
                            icon = FluxIcons.equalizer(FluxIconStyle.LINE),
                            label = stringResource(R.string.graphic_eq_title),
                            iconTint = if (selectedEqPreset != EqPreset.CUSTOM || eqBands.any { it != 0f }) {
                                LocalAuraPalette.current.accent
                            } else {
                                AuraFlowTokens.TextPrimary
                            },
                            onClick = {
                                showMoreMenu = false
                                showGraphicEqSheet = true
                            }
                        )
                    }
                }
            }
        }

        // 40dp gap from AppBar down to centered track info
        Spacer(modifier = Modifier.height(40.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                color = AuraFlowTokens.TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                Text(
                    text = item.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuraFlowTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AuraFormatBadge(
                    text = if (item.supportsVideoToggle && videoMode == VideoDisplayMode.AUDIO_ONLY) "AUDIO SAVER" else item.formatBadge,
                    tone = if (item.type == MediaType.AUDIO || videoMode == VideoDisplayMode.AUDIO_ONLY) AuraBadgeTone.LOSSLESS else AuraBadgeTone.VIDEO
                )
            }
        }

        // 32dp gap between track info block and Visualizer + Spinning CD (5% larger)
        Spacer(modifier = Modifier.height(32.dp))

        if (item.supportsVideoToggle && videoMode == VideoDisplayMode.VIDEO) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(AuraFlowTokens.RadiusCard))
                    .background(Color.Black)
                    .border(1.dp, AuraFlowTokens.GlassBorderStrong, RoundedCornerShape(AuraFlowTokens.RadiusCard)),
                contentAlignment = Alignment.Center
            ) {
                VideoTextureSurface(
                    onAttachVideoSurface = onAttachVideoSurface,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            SpinningCdWithVisualizer(
                isPlaying = isPlaying,
                stageSize = 269.dp, // 256dp + 5%
                discSize = 187.dp,  // 178dp + 5%
                artwork = artwork
            )
        }

        if (playbackError != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = playbackError,
                style = MaterialTheme.typography.labelSmall,
                color = AuraFlowTokens.SemanticError,
                textAlign = TextAlign.Center
            )
        }

        // Lyric area in the space below Visualizer & Spinning CD (24dp top & bottom padding, centered)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (item.lyrics.isNotEmpty() && (!item.supportsVideoToggle || videoMode == VideoDisplayMode.AUDIO_ONLY)) {
                val activeLyricIndex = (progress.coerceIn(0f, 0.999f) * item.lyrics.size)
                    .toInt()
                    .coerceIn(0, item.lyrics.lastIndex)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    item.lyrics.getOrNull(activeLyricIndex - 1)?.let { prevLine ->
                        Text(
                            text = prevLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextTertiary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = item.lyrics[activeLyricIndex],
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = AuraFlowTokens.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    item.lyrics.getOrNull(activeLyricIndex + 1)?.let { nextLine ->
                        Text(
                            text = nextLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Elapsed time (top-left) and total duration (top-right) directly above waveform
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatTrackTime(elapsedMs),
                style = MaterialTheme.typography.labelMedium,
                color = AuraFlowTokens.TextSecondary
            )
            Text(
                text = formatTrackTime(item.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = AuraFlowTokens.TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        RoundedWaveformScrubber(
            progress = progress,
            onProgressChange = onProgressChange
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isVideoPlayerMode) {
                // Video Player controls: [PiP Mode] [Rewind 10s] [Play/Pause] [Forward 10s] [Full Screen]
                IconButton(onClick = onEnterPipMode) {
                    Icon(
                        imageVector = FluxIcons.pipMode(FluxIconStyle.LINE),
                        contentDescription = stringResource(R.string.player_pip_mode),
                        tint = AuraFlowTokens.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(onClick = onRewind10s) {
                    Icon(
                        imageVector = FluxIcons.rewind10(FluxIconStyle.LINE),
                        contentDescription = stringResource(R.string.player_rewind_10s),
                        tint = AuraFlowTokens.TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                // Audio Player: Left of Skip Prev: Repeat All -> Repeat One -> Shuffle cycling button
                val orderIcon = when (orderMode) {
                    PlaybackOrderMode.REPEAT_ALL -> FluxIcons.repeatAll(FluxIconStyle.LINE)
                    PlaybackOrderMode.REPEAT_ONE -> FluxIcons.repeatOne(FluxIconStyle.LINE)
                    PlaybackOrderMode.SHUFFLE -> FluxIcons.shuffle(FluxIconStyle.LINE)
                }
                val orderContentDesc = when (orderMode) {
                    PlaybackOrderMode.REPEAT_ALL -> stringResource(R.string.player_repeat_all)
                    PlaybackOrderMode.REPEAT_ONE -> stringResource(R.string.player_repeat_one)
                    PlaybackOrderMode.SHUFFLE -> stringResource(R.string.player_shuffle)
                }
                IconButton(onClick = onCycleOrderMode) {
                    Icon(
                        imageVector = orderIcon,
                        contentDescription = orderContentDesc,
                        tint = if (orderMode == PlaybackOrderMode.REPEAT_ALL) {
                            AuraFlowTokens.TextSecondary
                        } else {
                            LocalAuraPalette.current.accent
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(onClick = onPrevious) {
                    Icon(
                        imageVector = FluxIcons.skipPrevious(FluxIconStyle.SOLID),
                        contentDescription = "Previous",
                        tint = AuraFlowTokens.TextPrimary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onPlayPauseToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) FluxIcons.pause(FluxIconStyle.SOLID) else FluxIcons.play(FluxIconStyle.SOLID),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = AuraFlowTokens.BackgroundOled,
                    modifier = Modifier.size(28.dp)
                )
            }

            if (isVideoPlayerMode) {
                IconButton(onClick = onForward10s) {
                    Icon(
                        imageVector = FluxIcons.forward10(FluxIconStyle.LINE),
                        contentDescription = stringResource(R.string.player_forward_10s),
                        tint = AuraFlowTokens.TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(onClick = onEnterFullScreen) {
                    Icon(
                        imageVector = FluxIcons.fullScreen(FluxIconStyle.LINE),
                        contentDescription = stringResource(R.string.player_full_screen),
                        tint = AuraFlowTokens.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = FluxIcons.skipNext(FluxIconStyle.SOLID),
                        contentDescription = "Next",
                        tint = AuraFlowTokens.TextPrimary
                    )
                }

                // Right of Skip Next: Playing Queue (Folder / Playlist) bottom sheet trigger
                IconButton(onClick = { showQueueSheet = true }) {
                    Icon(
                        imageVector = FluxIcons.queueList(FluxIconStyle.LINE),
                        contentDescription = stringResource(R.string.player_queue_title),
                        tint = AuraFlowTokens.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Raised waveform + playback controls upward by 24dp (12dp + 24dp = 36dp)
        Spacer(modifier = Modifier.height(36.dp))
    }

    if (showQueueSheet) {
        AuraBottomSheet(onDismissRequest = { showQueueSheet = false }) {
            val accent = LocalAuraPalette.current.accent
            val countText = if (queueTracks.size == 1) "1 track" else "${queueTracks.size} tracks"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.player_queue_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = AuraFlowTokens.TextPrimary
                    )
                    Text(
                        text = "$queueLabel · $countText",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuraFlowTokens.TextSecondary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    queueTracks.forEach { queueTrack ->
                        val isCurrent = queueTrack.id == item.id
                        val queueThumb = rememberMediaArtwork(queueTrack, sizePx = 160)?.bitmap
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(AuraFlowTokens.RadiusCard))
                                .background(
                                    if (isCurrent) accent.copy(alpha = 0.14f)
                                    else AuraFlowTokens.GlassSurface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isCurrent) accent.copy(alpha = 0.65f) else AuraFlowTokens.GlassBorder,
                                    shape = RoundedCornerShape(AuraFlowTokens.RadiusCard)
                                )
                                .clickable {
                                    onSelectQueueTrack(queueTrack)
                                    showQueueSheet = false
                                }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (queueTrack.type == MediaType.AUDIO) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.sweepGradient(
                                                    listOf(
                                                        AuraFlowTokens.BrandCobalt,
                                                        Color(queueTrack.seedColorArgb),
                                                        AuraFlowTokens.BrandViolet,
                                                        AuraFlowTokens.BrandCobalt
                                                    )
                                                )
                                            )
                                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (queueThumb != null) {
                                            Image(
                                                bitmap = queueThumb,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(AuraFlowTokens.BackgroundOled)
                                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 56.dp, height = 36.dp)
                                            .clip(RoundedCornerShape(AuraFlowTokens.RadiusVideoThumb))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(queueTrack.seedColorArgb).copy(alpha = 0.65f), AuraFlowTokens.SurfaceCard)
                                                )
                                            )
                                            .border(1.dp, AuraFlowTokens.GlassBorder, RoundedCornerShape(AuraFlowTokens.RadiusVideoThumb)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (queueThumb != null) {
                                            Image(
                                                bitmap = queueThumb,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.24f))
                                            )
                                        }
                                        Icon(
                                            imageVector = FluxIcons.play(FluxIconStyle.SOLID),
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = queueTrack.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isCurrent) accent else AuraFlowTokens.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isCurrent) {
                                            "${queueTrack.artist} · ${stringResource(R.string.player_now_playing_label)}"
                                        } else {
                                            "${queueTrack.artist} · ${formatTrackTime(queueTrack.durationMs)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isCurrent) accent.copy(alpha = 0.9f) else AuraFlowTokens.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                AuraFormatBadge(
                                    text = queueTrack.formatBadge,
                                    tone = if (queueTrack.type == MediaType.AUDIO) AuraBadgeTone.LOSSLESS else AuraBadgeTone.VIDEO
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSleepTimerSheet) {
        AuraBottomSheet(onDismissRequest = { showSleepTimerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sleep_timer_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = AuraFlowTokens.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.sleep_timer_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    AuraToggleSwitch(
                        checked = sleepTimerEnabled,
                        onCheckedChange = onSleepTimerToggle
                    )
                }

                AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.sleep_timer_fade_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = AuraFlowTokens.TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (sleepTimerMinutes == 1) "1 min" else "$sleepTimerMinutes mins",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sleepTimerEnabled) LocalAuraPalette.current.accent else AuraFlowTokens.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        AuraSlider(
                            value = sleepTimerMinutes.toFloat(),
                            onValueChange = {
                                if (!sleepTimerEnabled) onSleepTimerToggle(true)
                                onSleepTimerMinutesChange(it.roundToInt())
                            },
                            valueRange = 1f..90f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "1 min",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuraFlowTokens.TextTertiary
                            )
                            Text(
                                text = "90 mins",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuraFlowTokens.TextTertiary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddToPlaylistSheet) {
        AuraBottomSheet(onDismissRequest = { showAddToPlaylistSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.player_add_to_playlist),
                        style = MaterialTheme.typography.headlineSmall,
                        color = AuraFlowTokens.TextPrimary
                    )
                    Text(
                        text = "${item.title} · ${item.artist}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuraFlowTokens.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (playlists.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AuraIllustration(
                            type = AuraIllustrationType.PLAYLISTS_EMPTY,
                            modifier = Modifier.size(width = 160.dp, height = 114.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.playlists_empty_message),
                            style = MaterialTheme.typography.bodySmall,
                            color = AuraFlowTokens.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(AuraFlowTokens.BrandGradientBrush)
                                .clickable {
                                    showAddToPlaylistSheet = false
                                    onCreatePlaylistFromPlayer()
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.create_playlist),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    val accent = LocalAuraPalette.current.accent
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        playlists.forEach { playlist ->
                            val alreadyInPlaylist = item.id in playlist.trackIds
                            val isFavPlaylist = playlist.name.equals(FAVORITE_PLAYLIST_NAME, ignoreCase = true)
                            val countText = if (playlist.trackIds.size == 1) "1 track" else "${playlist.trackIds.size} tracks"
                            val subtitleText = if (alreadyInPlaylist) {
                                "$countText · ${stringResource(R.string.playlist_already_added)}"
                            } else {
                                countText
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(AuraFlowTokens.RadiusCard))
                                    .background(
                                        if (alreadyInPlaylist) accent.copy(alpha = 0.14f)
                                        else AuraFlowTokens.GlassSurface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (alreadyInPlaylist) accent.copy(alpha = 0.65f) else AuraFlowTokens.GlassBorder,
                                        shape = RoundedCornerShape(AuraFlowTokens.RadiusCard)
                                    )
                                    .clickable {
                                        onAddTrackToPlaylist(playlist.id)
                                        showAddToPlaylistSheet = false
                                    }
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AuraFlowTokens.BrandGradientBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isFavPlaylist) {
                                                FluxIcons.favorite(FluxIconStyle.SOLID)
                                            } else {
                                                FluxIcons.playlist(FluxIconStyle.SOLID)
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = playlist.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AuraFlowTokens.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = subtitleText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (alreadyInPlaylist) accent else AuraFlowTokens.TextSecondary
                                        )
                                    }
                                    if (!alreadyInPlaylist) {
                                        Icon(
                                            imageVector = FluxIcons.plus(FluxIconStyle.LINE),
                                            contentDescription = null,
                                            tint = AuraFlowTokens.TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGraphicEqSheet) {
        AuraBottomSheet(onDismissRequest = { showGraphicEqSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.graphic_eq_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AuraFlowTokens.TextPrimary
                )

                AuraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Block 1: Presets (3-column illustrated grid, synced with Settings)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.eq_presets_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = AuraFlowTokens.TextPrimary
                            )
                            EqPresetGrid(
                                selectedPreset = selectedEqPreset,
                                onSelectPreset = onSelectEqPreset
                            )
                        }

                        // Divider between Presets and Equalizer blocks
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(AuraFlowTokens.GlassBorder)
                        )

                        // Block 2: 10-Band Equalizer (100%, 50%, 0, -50%, -100%)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.eq_equalizer_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = AuraFlowTokens.TextPrimary
                            )
                            TenBandGraphicEqualizer(
                                bands = eqBands,
                                onBandChange = onEqBandChange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoTextureSurface(
    onAttachVideoSurface: (Surface?) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            TextureView(ctx).apply {
                var activeSurface: Surface? = null
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        activeSurface?.release()
                        val surface = Surface(surfaceTexture)
                        activeSurface = surface
                        onAttachVideoSurface(surface)
                    }

                    override fun onSurfaceTextureSizeChanged(
                        surfaceTexture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) = Unit

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        onAttachVideoSurface(null)
                        activeSurface?.release()
                        activeSurface = null
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun FullScreenVideoOverlay(
    item: MediaItem,
    isPlaying: Boolean,
    progress: Float,
    onAttachVideoSurface: (Surface?) -> Unit,
    onProgressChange: (Float) -> Unit,
    onPlayPauseToggle: () -> Unit,
    onRewind10s: () -> Unit,
    onForward10s: () -> Unit,
    onEnterPipMode: () -> Unit,
    onExitFullScreen: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val elapsedMs = (progress.coerceIn(0f, 1f) * item.durationMs).toLong()
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }

    BackHandler {
        onExitFullScreen()
    }

    // Enter landscape immersive full-screen & restore cleanly on exit
    DisposableEffect(context, view) {
        val activity = context as? Activity
        val window = activity?.window
        val previousOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = previousOrientation
        }
    }

    // Auto-hide full-screen controls after 3.5 seconds while playing
    LaunchedEffect(controlsVisible, isPlaying, interactionTick) {
        if (controlsVisible && isPlaying) {
            delay(3500L)
            controlsVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable {
                controlsVisible = !controlsVisible
                interactionTick += 1
            },
        contentAlignment = Alignment.Center
    ) {
        VideoTextureSurface(
            onAttachVideoSurface = onAttachVideoSurface,
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(16f / 9f, matchHeightConstraintsFirst = true)
        )

        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
                    .padding(horizontal = 28.dp, vertical = 20.dp)
            ) {
                // Top Bar: Back (Exit Full Screen) + Title + PiP Mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = onExitFullScreen) {
                        Icon(
                            imageVector = FluxIcons.arrowLeft(FluxIconStyle.LINE),
                            contentDescription = stringResource(R.string.player_exit_full_screen),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onEnterPipMode) {
                        Icon(
                            imageVector = FluxIcons.pipMode(FluxIconStyle.LINE),
                            contentDescription = stringResource(R.string.player_pip_mode),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Center Transport: Rewind 10s · Play/Pause · Forward 10s
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    IconButton(
                        onClick = {
                            interactionTick += 1
                            onRewind10s()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = FluxIcons.rewind10(FluxIconStyle.LINE),
                            contentDescription = stringResource(R.string.player_rewind_10s),
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                interactionTick += 1
                                onPlayPauseToggle()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) FluxIcons.pause(FluxIconStyle.SOLID) else FluxIcons.play(FluxIconStyle.SOLID),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = AuraFlowTokens.BackgroundOled,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            interactionTick += 1
                            onForward10s()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = FluxIcons.forward10(FluxIconStyle.LINE),
                            contentDescription = stringResource(R.string.player_forward_10s),
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Bottom Bar: Time + Scrubber + Exit Full Screen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = formatTrackTime(elapsedMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            RoundedWaveformScrubber(
                                progress = progress,
                                onProgressChange = {
                                    interactionTick += 1
                                    onProgressChange(it)
                                }
                            )
                        }
                        Text(
                            text = formatTrackTime(item.durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        IconButton(onClick = onExitFullScreen) {
                            Icon(
                                imageVector = FluxIcons.exitFullScreen(FluxIconStyle.LINE),
                                contentDescription = stringResource(R.string.player_exit_full_screen),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FluxBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val accent = LocalAuraPalette.current.accent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AuraFlowTokens.BackgroundOled.copy(alpha = 0.90f))
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AuraFlowTokens.GlassBorder)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                Triple(MainTab.LIBRARY, stringResource(R.string.tab_library), FluxIcons::library),
                Triple(MainTab.FOLDERS, stringResource(R.string.tab_folders), FluxIcons::folder),
                Triple(MainTab.PLAYLISTS, stringResource(R.string.tab_playlists), FluxIcons::playlist)
            ).forEach { (tab, label, iconFactory) ->
                val selected = currentTab == tab
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = iconFactory(if (selected) FluxIconStyle.SOLID else FluxIconStyle.LINE),
                        contentDescription = label,
                        tint = if (selected) accent else AuraFlowTokens.TextTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) accent else AuraFlowTokens.TextTertiary
                    )
                }
            }
        }
    }
}
