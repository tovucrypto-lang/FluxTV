package com.vutx.fluxtv.data

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.vutx.fluxtv.core.model.MediaItem
import com.vutx.fluxtv.core.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LoadedMediaArtwork(
    val bitmap: ImageBitmap,
    val androidBitmap: Bitmap,
    val dominantColorArgb: Long
)

/**
 * 100% Offline, LRU-cached per-track Audio cover art & per-file Video thumbnail loader.
 * Returns null cleanly when a track/video has no embedded art or thumbnail so callers
 * fall back to FluxTV's default Aura gradient CD / Video surface.
 */
object LocalMediaArtworkLoader {
    private val cache = object : LruCache<String, LoadedMediaArtwork>(64) {}
    private val knownMissing = mutableSetOf<String>()

    private fun cacheKey(item: MediaItem, sizePx: Int): String = "${item.contentUri}@$sizePx"

    fun peek(item: MediaItem, sizePx: Int): LoadedMediaArtwork? = cache.get(cacheKey(item, sizePx))

    suspend fun load(context: Context, item: MediaItem, sizePx: Int = 512): LoadedMediaArtwork? {
        val key = cacheKey(item, sizePx)
        cache.get(key)?.let { return it }
        if (synchronized(knownMissing) { key in knownMissing }) return null

        val loaded = withContext(Dispatchers.IO) {
            val rawBitmap = when (item.type) {
                MediaType.AUDIO -> loadAudioArtwork(context, item, sizePx)
                MediaType.VIDEO -> loadVideoThumbnail(context, item, sizePx)
            }
            rawBitmap?.let { bmp ->
                val dominant = extractDominantColorArgb(bmp)
                LoadedMediaArtwork(
                    bitmap = bmp.asImageBitmap(),
                    androidBitmap = bmp,
                    dominantColorArgb = dominant
                )
            }
        }

        if (loaded != null) {
            cache.put(key, loaded)
        } else {
            synchronized(knownMissing) {
                if (knownMissing.size > 512) knownMissing.clear()
                knownMissing.add(key)
            }
        }
        return loaded
    }

    private fun loadAudioArtwork(context: Context, item: MediaItem, sizePx: Int): Bitmap? {
        val uri = Uri.parse(item.contentUri)

        // 1. Per-track embedded cover art (ID3 APIC / FLAC PICTURE / MP4 covr / OGG Vorbis)
        extractEmbeddedAudioPicture(context, uri, sizePx)?.let { return it }

        // 2. Android 10+ MediaStore thumbnail loader (handles folder/album art safely under Scoped Storage)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
            }.getOrNull()?.let { return it }
        }

        // 3. Fallback album art URI if albumId is available
        if (item.albumId > 0L) {
            val albumArtUri = ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"),
                item.albumId
            )
            runCatching {
                context.contentResolver.openInputStream(albumArtUri)?.use { stream ->
                    decodeDownsampledBytes(stream.readBytes(), sizePx)
                }
            }.getOrNull()?.let { return it }
        }

        return null
    }

    private fun loadVideoThumbnail(context: Context, item: MediaItem, sizePx: Int): Bitmap? {
        val uri = Uri.parse(item.contentUri)

        // 1. Android 10+ hardware-accelerated video thumbnail via ContentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
            }.getOrNull()?.let { return it }
        }

        // 2. Fallback frame extraction via MediaMetadataRetriever
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val targetTimeUs = if (item.durationMs > 2_000L) 1_000_000L else 0L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    targetTimeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    sizePx,
                    sizePx
                ) ?: retriever.getScaledFrameAtTime(
                    0L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    sizePx,
                    sizePx
                )
            } else {
                retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
            }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun extractEmbeddedAudioPicture(context: Context, uri: Uri, maxDimPx: Int): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val bytes = retriever.embeddedPicture ?: return null
            decodeDownsampledBytes(bytes, maxDimPx)
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun decodeDownsampledBytes(bytes: ByteArray, maxDimPx: Int): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val outW = bounds.outWidth
        val outH = bounds.outHeight
        if (outW <= 0 || outH <= 0) return null

        var sampleSize = 1
        while (outW / sampleSize > maxDimPx * 2 || outH / sampleSize > maxDimPx * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    /**
     * Fast average/vibrant color sampler (<1ms) to feed WCAG AA AuraColorClamper.
     */
    private fun extractDominantColorArgb(bitmap: Bitmap): Long {
        val scaled = Bitmap.createScaledBitmap(bitmap, 16, 16, true)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var weightSum = 0L
        val pixels = IntArray(16 * 16)
        scaled.getPixels(pixels, 0, 16, 0, 0, 16, 16)
        if (scaled != bitmap) scaled.recycle()

        for (px in pixels) {
            val a = (px ushr 24) and 0xFF
            if (a < 128) continue
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            val maxC = maxOf(r, g, b)
            val minC = minOf(r, g, b)
            // Favor saturated pixels over pure dark/white borders
            val weight = (1 + (maxC - minC) / 16).toLong()
            rSum += r * weight
            gSum += g * weight
            bSum += b * weight
            weightSum += weight
        }
        if (weightSum == 0L) return 0xFF1FA0EFL
        val r = (rSum / weightSum).toInt().coerceIn(0, 255)
        val g = (gSum / weightSum).toInt().coerceIn(0, 255)
        val b = (bSum / weightSum).toInt().coerceIn(0, 255)
        return (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }
}

/**
 * Remember and asynchronously load per-track Audio cover art or per-file Video thumbnail.
 * Returns null when unavailable so UI renders FluxTV's default Aura gradient artwork.
 */
@Composable
fun rememberMediaArtwork(
    item: MediaItem?,
    sizePx: Int = 512
): LoadedMediaArtwork? {
    val context = LocalContext.current
    var loaded by remember(item?.contentUri, sizePx) {
        mutableStateOf(item?.let { LocalMediaArtworkLoader.peek(it, sizePx) })
    }
    LaunchedEffect(item?.contentUri, sizePx) {
        if (item == null) {
            loaded = null
        } else if (loaded == null) {
            loaded = LocalMediaArtworkLoader.load(context, item, sizePx)
        }
    }
    return loaded
}
