package com.vutx.fluxtv.core.model

enum class MediaType {
    AUDIO,
    VIDEO
}

enum class VideoDisplayMode {
    VIDEO,
    AUDIO_ONLY
}

enum class LibraryFilter {
    ALL,
    MUSIC,
    VIDEO
}

enum class PlaybackOrderMode {
    REPEAT_ALL,
    REPEAT_ONE,
    SHUFFLE;

    fun next(): PlaybackOrderMode = when (this) {
        REPEAT_ALL -> REPEAT_ONE
        REPEAT_ONE -> SHUFFLE
        SHUFFLE -> REPEAT_ALL
    }
}

enum class AppLanguage(val tag: String, val displayName: String) {
    ENGLISH("en", "English"),
    VIETNAMESE("vi", "Tiếng Việt")
}

data class MediaItem(
    val id: Long,
    val contentUri: String,
    val type: MediaType,
    val title: String,
    val artist: String,
    val album: String = "",
    val albumId: Long = 0L,
    val folderPath: String = "",
    val folderDisplayName: String = "",
    val formatBadge: String = "",
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val resumePositionMs: Long = 0L,
    val isFavorite: Boolean = false,
    val seedColorArgb: Long = 0xFF1FA0EFL,
    val lyrics: List<String> = emptyList()
) {
    val supportsVideoToggle: Boolean
        get() = type == MediaType.VIDEO

    val resumeProgress: Float
        get() = if (durationMs > 0L) (resumePositionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
}

data class FolderNode(
    val key: String,
    val displayName: String,
    val relativePath: String,
    val audioCount: Int,
    val videoCount: Int,
    val isHidden: Boolean = false
) {
    val totalCount: Int get() = audioCount + videoCount
}

data class PlaylistItem(
    val id: Long,
    val name: String,
    val trackIds: List<Long> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis()
)

data class AudioDspConfig(
    val eqEnabled: Boolean = true,
    val bandGainsDb: List<Float> = List(10) { 0f },
    val bassBoostLevel: Float = 0f,
    val replayGainEnabled: Boolean = true
) {
    companion object {
        val BandLabels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
    }
}

data class TidyLibraryConfig(
    val minAudioDurationSeconds: Int = 30,
    val hiddenFolderKeys: Set<String> = setOf("Notifications/", "Ringtones/", "Alarms/")
)

enum class SoundEffectOption(
    val title: String,
    val description: String
) {
    SYSTEM_SPATIAL_AUDIO(
        title = "System Spatial Audio",
        description = "Android Spatializer API - tự động nhận diện tai nghe và thiết bị có hỗ trợ âm thanh không gian (kể cả Head Tracking - xoay đầu đổi hướng âm thanh)"
    ),
    SOUND_SPACES(
        title = "Sound Spaces / Convolution Reverb",
        description = "Giả lập không gian âm học - Mô phỏng độ vang tự nhiên của các môi trường thực tế như Intimate Studio (phòng thu ấm), Concert Hall (nhà hát), Cinema (rạp phim) hoặc Late Night Lounge (quán nhỏ yên tĩnh)"
    ),
    HEADPHONE_CROSSFEED(
        title = "Headphone Crossfeed",
        description = "Giả lập không gian loa ngoài - Trộn nhẹ một phần tín hiệu tần số thấp từ kênh trái sang phải (và ngược lại) với độ trễ tự nhiên (~0.2–0.3ms)"
    ),
    VIRTUALIZER_3D(
        title = "3D Virtualizer / Stereo Widening",
        description = "Mở rộng âm trường - Xử lý pha và độ trễ cực nhỏ (kỹ thuật Mid/Side) giúp bản nhạc stereo thông thường tách lớp nhạc cụ rõ hơn và thoáng rộng hơn khi nghe tai nghe"
    ),
    ORIGINAL(
        title = "Original",
        description = "Âm thanh tự nhiên của file nhạc"
    )
}

/**
 * 9 Graphic Equalizer presets with 10 normalized band levels in [-1.0f (-100%), +1.0f (+100%)].
 * Bands: 31Hz, 62Hz, 125Hz, 250Hz, 500Hz, 1kHz, 2kHz, 4kHz, 8kHz, 16kHz.
 */
enum class EqPreset(
    val displayName: String,
    val bands: List<Float>
) {
    CUSTOM(
        displayName = "Custom",
        bands = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
    ),
    ROCK(
        displayName = "Rock",
        bands = listOf(0.55f, 0.40f, 0.20f, -0.10f, -0.25f, -0.10f, 0.25f, 0.45f, 0.55f, 0.50f)
    ),
    JAZZ(
        displayName = "Jazz",
        bands = listOf(0.35f, 0.25f, 0.10f, 0.20f, -0.15f, -0.15f, 0.05f, 0.25f, 0.35f, 0.40f)
    ),
    POP(
        displayName = "Pop",
        bands = listOf(-0.15f, 0.20f, 0.45f, 0.50f, 0.30f, 0.0f, -0.15f, -0.10f, 0.15f, 0.25f)
    ),
    CLASSICAL(
        displayName = "Classical",
        bands = listOf(0.45f, 0.35f, 0.25f, 0.15f, -0.15f, -0.15f, 0.05f, 0.25f, 0.40f, 0.50f)
    ),
    HIP_HOP(
        displayName = "Hip Hop",
        bands = listOf(0.75f, 0.65f, 0.35f, 0.10f, -0.15f, -0.10f, 0.15f, 0.20f, 0.35f, 0.45f)
    ),
    BLUES(
        displayName = "Blues",
        bands = listOf(0.30f, 0.45f, 0.25f, 0.10f, -0.10f, 0.15f, 0.25f, 0.15f, 0.05f, -0.10f)
    ),
    ELECTRONIC(
        displayName = "Electronic",
        bands = listOf(0.65f, 0.55f, 0.25f, -0.05f, -0.20f, 0.15f, 0.10f, 0.35f, 0.55f, 0.65f)
    ),
    METAL(
        displayName = "Metal",
        bands = listOf(0.50f, 0.35f, 0.10f, -0.25f, -0.35f, -0.10f, 0.30f, 0.55f, 0.65f, 0.55f)
    )
}
