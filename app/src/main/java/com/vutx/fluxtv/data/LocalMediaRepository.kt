package com.vutx.fluxtv.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.vutx.fluxtv.core.model.FolderNode
import com.vutx.fluxtv.core.model.MediaItem
import com.vutx.fluxtv.core.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

data class DeviceMediaSnapshot(
    val items: List<MediaItem>,
    val folders: List<FolderNode>
)

/**
 * 100% Offline Scoped-Storage MediaStore scanner for Android 10+ (API 29-36).
 * Reads real local Audio and Video files from Internal Storage and SD Cards.
 */
class LocalMediaRepository(private val context: Context) {

    companion object {
        private val AURA_SEED_PALETTE = longArrayOf(
            0xFF1FA0EFL, // Flux Sky
            0xFF0863F2L, // Flux Cobalt
            0xFF7D0FF0L, // Flux Violet
            0xFF0D9488L, // Deep Teal
            0xFFEA580CL, // Warm Vinyl Amber
            0xFF059669L, // Emerald Studio
            0xFF9333EAL, // Electric Purple
            0xFFE11D48L  // Rose Velvet
        )

        fun requiredPermissions(): Array<String> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            } else {
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            }

        fun hasAudioPermission(context: Context): Boolean =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }

        fun hasVideoPermission(context: Context): Boolean =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_VIDEO
                ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                    ) == PackageManager.PERMISSION_GRANTED
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_VIDEO
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }

        fun hasAnyMediaPermission(context: Context): Boolean =
            hasAudioPermission(context) || hasVideoPermission(context)
    }

    suspend fun scanDeviceMedia(): DeviceMediaSnapshot = withContext(Dispatchers.IO) {
        val allItems = mutableListOf<MediaItem>()
        if (hasAudioPermission(context)) {
            allItems += queryAudioFiles()
        }
        if (hasVideoPermission(context)) {
            allItems += queryVideoFiles()
        }

        val sortedItems = allItems.sortedBy { it.title.lowercase(Locale.getDefault()) }
        val folders = buildFolderNodes(sortedItems)
        DeviceMediaSnapshot(items = sortedItems, folders = folders)
    }

    private fun queryAudioFiles(): List<MediaItem> {
        val result = mutableListOf<MediaItem>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.RELATIVE_PATH,
            MediaStore.Audio.Media.BUCKET_DISPLAY_NAME
        )

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val relPathCol = cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                val bucketCol = cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val mediaStoreId = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    val rawTitle = if (titleCol >= 0) cursor.getString(titleCol).orEmpty().trim() else ""
                    val title = rawTitle.ifEmpty { displayName.substringBeforeLast('.').ifEmpty { "Audio #$mediaStoreId" } }
                    val rawArtist = if (artistCol >= 0) cursor.getString(artistCol).orEmpty().trim() else ""
                    val artist = if (rawArtist.isEmpty() || rawArtist.equals("<unknown>", ignoreCase = true)) {
                        "Unknown Artist"
                    } else rawArtist
                    val album = if (albumCol >= 0) cursor.getString(albumCol).orEmpty().trim() else ""
                    val albumId = if (albumIdCol >= 0) cursor.getLong(albumIdCol).coerceAtLeast(0L) else 0L
                    val durationMs = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                    val relPathRaw = if (relPathCol >= 0) cursor.getString(relPathCol).orEmpty() else ""
                    val bucketName = if (bucketCol >= 0) cursor.getString(bucketCol).orEmpty() else ""

                    val folderKey = normalizeFolderKey(relPathRaw, bucketName, fallback = "Audio")
                    val folderDisplayName = bucketName.ifBlank { folderKey.substringAfterLast('/') }
                    val contentUri = ContentUris.withAppendedId(collection, mediaStoreId).toString()

                    // Namespace audio IDs distinctly from video IDs (positive Long)
                    val uniqueId = (mediaStoreId shl 1)

                    result += MediaItem(
                        id = uniqueId,
                        contentUri = contentUri,
                        type = MediaType.AUDIO,
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        folderPath = folderKey,
                        folderDisplayName = folderDisplayName,
                        formatBadge = buildAudioFormatBadge(displayName, mimeType),
                        durationMs = durationMs,
                        sizeBytes = sizeBytes,
                        seedColorArgb = pickSeedColor("$folderKey:$album:$title")
                    )
                }
            }
        }
        return result
    }

    private fun queryVideoFiles(): List<MediaItem> {
        val result = mutableListOf<MediaItem>()
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.ARTIST,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.RELATIVE_PATH,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        )

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Video.Media.TITLE)
                val nameCol = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
                val artistCol = cursor.getColumnIndex(MediaStore.Video.Media.ARTIST)
                val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                val mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE)
                val widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                val relPathCol = cursor.getColumnIndex(MediaStore.Video.Media.RELATIVE_PATH)
                val bucketCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val mediaStoreId = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    val rawTitle = if (titleCol >= 0) cursor.getString(titleCol).orEmpty().trim() else ""
                    val title = rawTitle.ifEmpty { displayName.substringBeforeLast('.').ifEmpty { "Video #$mediaStoreId" } }
                    val rawArtist = if (artistCol >= 0) cursor.getString(artistCol).orEmpty().trim() else ""
                    val durationMs = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                    val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                    val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                    val relPathRaw = if (relPathCol >= 0) cursor.getString(relPathCol).orEmpty() else ""
                    val bucketName = if (bucketCol >= 0) cursor.getString(bucketCol).orEmpty() else ""

                    val folderKey = normalizeFolderKey(relPathRaw, bucketName, fallback = "Videos")
                    val folderDisplayName = bucketName.ifBlank { folderKey.substringAfterLast('/') }
                    val artist = if (rawArtist.isEmpty() || rawArtist.equals("<unknown>", ignoreCase = true)) {
                        folderDisplayName
                    } else rawArtist
                    val contentUri = ContentUris.withAppendedId(collection, mediaStoreId).toString()

                    // Distinct odd ID namespace for video so Audio & Video IDs never collide
                    val uniqueId = (mediaStoreId shl 1) or 1L

                    result += MediaItem(
                        id = uniqueId,
                        contentUri = contentUri,
                        type = MediaType.VIDEO,
                        title = title,
                        artist = artist,
                        folderPath = folderKey,
                        folderDisplayName = folderDisplayName,
                        formatBadge = buildVideoFormatBadge(displayName, mimeType, width, height),
                        durationMs = durationMs,
                        sizeBytes = sizeBytes,
                        seedColorArgb = pickSeedColor("$folderKey:$title")
                    )
                }
            }
        }
        return result
    }

    private fun buildFolderNodes(items: List<MediaItem>): List<FolderNode> {
        return items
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
            .sortedBy { it.displayName.lowercase(Locale.getDefault()) }
    }

    private fun normalizeFolderKey(relativePath: String, bucketName: String, fallback: String): String {
        val cleaned = relativePath.trim().trim('/')
        if (cleaned.isNotEmpty()) return cleaned
        val cleanedBucket = bucketName.trim().trim('/')
        if (cleanedBucket.isNotEmpty()) return cleanedBucket
        return fallback
    }

    private fun buildAudioFormatBadge(displayName: String, mimeType: String): String {
        val ext = displayName.substringAfterLast('.', "").uppercase(Locale.US)
        return when {
            ext in setOf("FLAC", "ALAC", "WAV", "AIFF", "DSD", "MP3", "AAC", "M4A", "OGG", "OPUS", "WMA") -> ext
            mimeType.contains("flac", ignoreCase = true) -> "FLAC"
            mimeType.contains("opus", ignoreCase = true) -> "OPUS"
            mimeType.contains("wav", ignoreCase = true) -> "WAV"
            mimeType.contains("mp4", ignoreCase = true) || mimeType.contains("aac", ignoreCase = true) -> "M4A"
            mimeType.contains("ogg", ignoreCase = true) -> "OGG"
            mimeType.contains("mpeg", ignoreCase = true) -> "MP3"
            else -> "AUDIO"
        }
    }

    private fun buildVideoFormatBadge(displayName: String, mimeType: String, width: Int, height: Int): String {
        val ext = displayName.substringAfterLast('.', "").uppercase(Locale.US)
        val container = when {
            ext in setOf("MP4", "MKV", "WEBM", "MOV", "AVI", "M4V", "3GP", "TS") -> ext
            mimeType.contains("matroska", ignoreCase = true) -> "MKV"
            mimeType.contains("webm", ignoreCase = true) -> "WEBM"
            mimeType.contains("mp4", ignoreCase = true) -> "MP4"
            else -> "VIDEO"
        }
        val shortEdge = minOf(width, height)
        val res = when {
            shortEdge >= 2160 || maxOf(width, height) >= 3840 -> "4K"
            shortEdge >= 1440 -> "1440P"
            shortEdge >= 1080 -> "1080P"
            shortEdge >= 720 -> "720P"
            shortEdge >= 480 -> "480P"
            else -> null
        }
        return if (res != null) "$container · $res" else container
    }

    private fun pickSeedColor(seed: String): Long {
        val index = abs(seed.hashCode()) % AURA_SEED_PALETTE.size
        return AURA_SEED_PALETTE[index]
    }
}
