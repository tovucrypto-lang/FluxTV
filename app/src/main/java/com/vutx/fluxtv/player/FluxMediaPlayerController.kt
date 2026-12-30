package com.vutx.fluxtv.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import android.view.Surface
import com.vutx.fluxtv.core.model.MediaItem
import com.vutx.fluxtv.core.model.MediaType
import kotlin.math.roundToInt

/**
 * Local offline Audio & Video playback controller backed by Android MediaPlayer
 * and hardware AudioEffect DSP (Equalizer + BassBoost).
 * Supports seamless Audio <-> Video surface attachment/detachment for local video files.
 */
class FluxMediaPlayerController(
    private val context: Context,
    private val onPrepared: (durationMs: Long) -> Unit,
    private val onCompletion: () -> Unit,
    private val onError: (String) -> Unit
) {
    private var mediaPlayer: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private var bassBoostEffect: BassBoost? = null

    private var currentUri: String? = null
    private var isPrepared: Boolean = false
    private var pendingAutoPlay: Boolean = false
    private var pendingSeekMs: Long = 0L
    private var currentSurface: Surface? = null
    private var currentVolume: Float = 1f
    private var currentEqBands: List<Float> = List(10) { 0f }
    private var currentBassLevel: Float = 0f

    fun loadAndPlay(
        item: MediaItem,
        autoPlay: Boolean = true,
        initialPositionMs: Long = 0L
    ) {
        if (currentUri == item.contentUri && mediaPlayer != null && isPrepared) {
            if (initialPositionMs > 0L) {
                seekTo(initialPositionMs)
            }
            if (autoPlay && mediaPlayer?.isPlaying == false) {
                runCatching { mediaPlayer?.start() }
            }
            return
        }

        releasePlayerOnly()
        currentUri = item.contentUri
        isPrepared = false
        pendingAutoPlay = autoPlay
        pendingSeekMs = initialPositionMs.coerceAtLeast(0L)

        val mp = MediaPlayer()
        mediaPlayer = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(
                        if (item.type == MediaType.VIDEO) AudioAttributes.CONTENT_TYPE_MOVIE
                        else AudioAttributes.CONTENT_TYPE_MUSIC
                    )
                    .build()
            )
            mp.setDataSource(context, Uri.parse(item.contentUri))
            if (item.type == MediaType.VIDEO) {
                runCatching { mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT) }
                val surf = currentSurface
                if (surf != null && surf.isValid) {
                    runCatching { mp.setSurface(surf) }
                }
            }
            mp.setOnPreparedListener { player ->
                isPrepared = true
                runCatching { player.setVolume(currentVolume, currentVolume) }
                attachAudioEffects(player.audioSessionId)
                val dur = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                if (pendingSeekMs > 0L && dur > 0L) {
                    val safeSeek = pendingSeekMs.coerceIn(0L, (dur - 500L).coerceAtLeast(0L))
                    runCatching { player.seekTo(safeSeek.toInt()) }
                }
                pendingSeekMs = 0L
                onPrepared(dur)
                if (pendingAutoPlay) {
                    runCatching { player.start() }
                }
            }
            mp.setOnCompletionListener {
                onCompletion()
            }
            mp.setOnErrorListener { _, what, extra ->
                isPrepared = false
                onError("Unable to play file (code $what/$extra)")
                true
            }
            mp.prepareAsync()
        } catch (t: Throwable) {
            isPrepared = false
            onError(t.localizedMessage ?: "Unable to open media file")
        }
    }

    fun attachVideoSurface(surface: Surface?) {
        currentSurface = surface
        val mp = mediaPlayer ?: return
        runCatching {
            if (surface != null && surface.isValid) {
                mp.setSurface(surface)
            } else {
                mp.setSurface(null)
            }
        }
    }

    fun play() {
        pendingAutoPlay = true
        val mp = mediaPlayer ?: return
        if (isPrepared && !mp.isPlaying) {
            runCatching { mp.start() }
        }
    }

    fun pause() {
        pendingAutoPlay = false
        val mp = mediaPlayer ?: return
        if (isPrepared && mp.isPlaying) {
            runCatching { mp.pause() }
        }
    }

    fun isLoadedFor(contentUri: String): Boolean =
        currentUri == contentUri && mediaPlayer != null && isPrepared

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer
        if (mp != null && isPrepared) {
            runCatching {
                val maxDur = mp.duration.coerceAtLeast(0)
                mp.seekTo(positionMs.toInt().coerceIn(0, maxDur))
            }
        } else {
            pendingSeekMs = positionMs.coerceAtLeast(0L)
        }
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(currentVolume, currentVolume) }
    }

    fun currentPositionMs(): Long {
        val mp = mediaPlayer ?: return 0L
        if (!isPrepared) return 0L
        return runCatching { mp.currentPosition.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
    }

    fun durationMs(): Long {
        val mp = mediaPlayer ?: return 0L
        if (!isPrepared) return 0L
        return runCatching { mp.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
    }

    fun isActuallyPlaying(): Boolean {
        val mp = mediaPlayer ?: return false
        if (!isPrepared) return false
        return runCatching { mp.isPlaying }.getOrDefault(false)
    }

    fun updateEqualizerBands(bands: List<Float>) {
        currentEqBands = bands
        applyEqualizerBands()
    }

    fun updateBassBoost(strengthFraction: Float) {
        currentBassLevel = strengthFraction.coerceIn(0f, 1f)
        applyBassBoost()
    }

    private fun attachAudioEffects(audioSessionId: Int) {
        releaseEffects()
        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
            applyEqualizerBands()
        }
        runCatching {
            bassBoostEffect = BassBoost(0, audioSessionId).apply { enabled = true }
            applyBassBoost()
        }
    }

    private fun applyEqualizerBands() {
        val eq = equalizer ?: return
        runCatching {
            val numBands = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            val minLevel = range[0].toInt()
            val maxLevel = range[1].toInt()
            for (b in 0 until numBands) {
                val srcIndex = if (numBands == 1) 0 else {
                    ((b.toFloat() / (numBands - 1)) * (currentEqBands.size - 1)).roundToInt()
                }.coerceIn(0, currentEqBands.lastIndex)
                val normalized = currentEqBands[srcIndex].coerceIn(-1f, 1f)
                val targetLevel = if (normalized >= 0f) {
                    (normalized * maxLevel).roundToInt()
                } else {
                    (-normalized * minLevel).roundToInt()
                }.coerceIn(minLevel, maxLevel).toShort()
                eq.setBandLevel(b.toShort(), targetLevel)
            }
        }
    }

    private fun applyBassBoost() {
        val bb = bassBoostEffect ?: return
        runCatching {
            if (bb.strengthSupported) {
                bb.setStrength((currentBassLevel * 1000f).roundToInt().coerceIn(0, 1000).toShort())
            }
        }
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        equalizer = null
        runCatching { bassBoostEffect?.release() }
        bassBoostEffect = null
    }

    private fun releasePlayerOnly() {
        releaseEffects()
        runCatching {
            mediaPlayer?.setSurface(null)
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        isPrepared = false
    }

    fun release() {
        releasePlayerOnly()
        currentSurface = null
        currentUri = null
    }
}
