# FluxTV — Đặc tả Kỹ thuật Chi tiết (Technical Design Document)

> **Phiên bản tài liệu:** 1.0  
> **Tài liệu tham chiếu:** `Fluxtv_Product&ArchitectureSpecification.md`  
> **Nền tảng mục tiêu:** Android Native (Kotlin · Jetpack Compose · AndroidX Media3)  
> **Phạm vi SDK:** `minSdk = 29` (Android 10) · `targetSdk = 35` (Android 15) · `compileSdk = 35`  
> **Kênh phân phối:** Google Play Store compliant (Scoped Storage + Zero-Network Privacy)

---

## 1. Tổng quan Hệ thống & Ràng buộc Kiến trúc

### 1.1. Ngăn xếp công nghệ chuẩn (Tech Stack)
| Thành phần | Công nghệ / Thư viện | Ghi chú kỹ thuật |
|---|---|---|
| **Ngôn ngữ & Concurrency** | Kotlin 2.1+, Coroutines, `StateFlow` / `SharedFlow` | Bật Kotlin K2 compiler & Strict explicit API ở các module `:core:*`. |
| **Giao diện (UI)** | Jetpack Compose (BOM mới nhất), Material 3, Compose Canvas | Thiết kế theo hệ thống token **Aura Flow** (OLED `#08090C`), Edge-to-Edge toàn màn hình. |
| **Media Engine** | AndroidX Media3 (`ExoPlayer`, `MediaSessionService`, `MediaController`) + `media3-decoder-ffmpeg` | Hợp nhất Audio/Video trên một pipeline duy nhất; tự biên dịch `.so` FFmpeg cho Audio codecs. |
| **Lưu trữ cục bộ** | Room Database (kèm FTS4/FTS5) + Preferences/Proto DataStore | Room lưu chỉ mục media, playlist, smart resume, waveform cache; DataStore lưu cấu hình nhẹ. |
| **Hình ảnh & Thumbnail** | Coil 3 (không dùng module `coil-network`) | Tải ảnh bìa nhúng, thumbnail video tại mốc 15%–20%, lưu cache LRU trên bộ nhớ trong. |
| **Màu sắc thích ứng** | `androidx.palette:palette-ktx` | Rút màu ảnh bìa trên `Dispatchers.Default` kèm thuật toán kẹp độ bão hòa & độ sáng WCAG AA. |
| **Tag & Metadata Native** | TagLib (biên dịch JNI qua NDK) | Đọc/ghi ID3v2, Vorbis Comments, MP4 atoms, ReplayGain tags, bit depth & sample rate. |
| **Widgets Android** | Jetpack Glance (`glance-appwidget`) + Media3 `MediaNotificationProvider` | Lock Screen dùng System Media Controls chuẩn OS; Home Widgets dùng Glance với waveform tĩnh theo tiến trình. |
| **Dependency Injection** | Hilt (Dagger) | Tích hợp trực tiếp với `ViewModel`, `WorkManager` và `MediaSessionService`. |
| **Tác vụ nền** | AndroidX `WorkManager` | Quét thư viện tăng dần, phân tích biên độ waveform cho tệp dài. |

### 1.2. Cam kết Quyền riêng tư & Ma trận Phân quyền (Privacy & Permissions)

**Nguyên tắc Zero-Network:** Ứng dụng **tuyệt đối không khai báo** `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` và **không khai báo** `RECORD_AUDIO` (tránh gây hiểu nhầm thu âm khi vẽ sóng âm 360°).

| Quyền Android | Phạm vi API | Mục đích sử dụng | Ghi chú tuân thủ Play Store |
|---|---|---|---|
| `READ_MEDIA_AUDIO` | API 33+ | Quét và phát tệp âm thanh qua `MediaStore` | Quyền chuẩn cho ứng dụng nghe nhạc. |
| `READ_MEDIA_VIDEO` | API 33+ | Quét và phát tệp video qua `MediaStore` | Quyền chuẩn cho ứng dụng phát video. |
| `READ_EXTERNAL_STORAGE` | API 29–32 (`maxSdkVersion="32"`) | Quét tệp Audio/Video trên Android 10–12 | Tự động bỏ qua từ Android 13 trở lên. |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | API 29+ / 34+ | Duy trì `FluxMediaService` phát nhạc nền & khóa màn hình | Khai báo `foregroundServiceType="mediaPlayback"`. |
| `POST_NOTIFICATIONS` | API 33+ | Hiển thị Media Controls & thông báo điều khiển | Yêu cầu nhẹ nhàng khi người dùng bắt đầu phát. |
| `WAKE_LOCK` | API 29+ | Giữ CPU tỉnh nhẹ khi phát audio tắt màn hình | Quản lý tự động bởi ExoPlayer (`C.WAKE_MODE_LOCAL`). |
| *(Không xin quyền hệ thống)* SAF (`ACTION_OPEN_DOCUMENT_TREE`) | API 29+ | Người dùng chủ động chọn thư mục để tự động nạp `.lrc`, `.srt`, `.vtt`, `.m3u8` | Lưu quyền bền vững bằng `takePersistableUriPermission`. |

---

## 2. Kiến trúc Ứng dụng & Cấu trúc Gradle Multi-Module

Ứng dụng áp dụng **Clean Architecture** kết hợp **Unidirectional Data Flow (UDF)**, phân tách rõ lớp UI, Domain và Data để dễ mở rộng, tối ưu thời gian biên dịch và cô lập hoàn toàn Media Engine khỏi vòng đời Activity.

```mermaid
flowchart TD
    app[":app (MainActivity, NavHost, DI Root, PiP)"]

    subgraph Features["Feature Modules (UI + ViewModel)"]
        f_lib[":feature:library"]
        f_fold[":feature:folders"]
        f_play[":feature:playlists"]
        f_player[":feature:player"]
        f_queue[":feature:queue"]
        f_set[":feature:settings"]
        f_widget[":feature:widget"]
    end

    subgraph Core["Core Modules"]
        c_ds[":core:designsystem"]
        c_media[":core:media"]
        c_storage[":core:storage"]
        c_db[":core:database"]
        c_pref[":core:datastore"]
        c_model[":core:model"]
    end

    app --> f_lib
    app --> f_fold
    app --> f_play
    app --> f_player
    app --> f_queue
    app --> f_set
    app --> f_widget

    f_lib --> c_ds
    f_lib --> c_media
    f_lib --> c_db
    f_fold --> c_ds
    f_fold --> c_media
    f_fold --> c_storage
    f_play --> c_ds
    f_play --> c_db
    f_play --> c_storage
    f_player --> c_ds
    f_player --> c_media
    f_player --> c_storage
    f_queue --> c_ds
    f_queue --> c_media
    f_set --> c_ds
    f_set --> c_pref
    f_set --> c_storage
    f_widget --> c_media
    f_widget --> c_db

    c_media --> c_db
    c_media --> c_pref
    c_media --> c_model
    c_storage --> c_db
    c_storage --> c_pref
    c_storage --> c_model
    c_db --> c_model
    c_pref --> c_model
    c_ds --> c_model
```

### Trách nhiệm từng lớp kiến trúc
* **`:app`**: Chứa `SingleActivity` cấu hình `enableEdgeToEdge()`, điều hướng 3 tab đáy (`Library`, `Folders`, `Playlists`), lớp phủ `Floating Aura Mini-Player`, sheet toàn màn hình `Now Playing Overlay` và xử lý vòng đời Picture-in-Picture (`onUserLeaveHint` / `onPictureInPictureModeChanged`).
* **`:core:model`**: Pure Kotlin module (không phụ thuộc Android SDK) định nghĩa các thực thể bất biến (`MediaItem`, `MediaType`, `FolderNode`, `Playlist`, `PlaybackSnapshot`, `AudioDspConfig`, `AbLoopState`, `LyricLine`, `SubtitleCue`, `WaveformData`).
* **`:core:media`**: Đóng gói `FluxMediaService` (`MediaSessionService`), `ExoPlayer`, FFmpeg audio extension, toàn bộ chuỗi DSP `AudioProcessor`, bộ đếm `SleepTimer`, bộ điều phối `AbLoop`, và `PlaybackController` (giao tiếp hai chiều với UI thông qua `MediaController` + `StateFlow`).
* **`:core:storage`**: Quản lý quét `MediaStore` tăng dần, cây thư mục `RELATIVE_PATH`, quản lý quyền SAF cho `.lrc`/`.srt`/`.vtt`/`.m3u8`, đọc/ghi metadata bằng TagLib JNI, trích xuất thumbnail video và `WaveformAnalysisWorker`.
* **`:core:database` & `:core:datastore`**: Lưu trữ bền vững trên thiết bị, FTS tìm kiếm không dấu, cài đặt *Keep Library Tidy* và cấu hình giao diện.
* **`:core:designsystem`**: Chứa hệ thống màu **Aura Flow**, thuật toán kẹp màu Palette WCAG AA, các thành phần Compose Canvas (đĩa CD xoay, vòng sóng 360°, thanh scrubber sóng âm bo tròn đầu) và tiện ích rung phản hồi (*Haptic*).

---

## 3. Thiết kế Media Engine & Pipeline Xử lý Âm thanh / Hình ảnh (`:core:media`)

### 3.1. Kiến trúc Unified Audio & Video Pipeline

`FluxMediaService` kế thừa `MediaSessionService` của AndroidX Media3 và duy trì **một thể hiện `ExoPlayer` duy nhất** cho cả tệp Audio và Video.

#### Cấu hình bộ giải mã (Decoders)
* **Audio:** Dùng `DefaultRenderersFactory` với `EXTENSION_RENDERER_MODE_PREFER` kết hợp `media3-decoder-ffmpeg` biên dịch riêng qua NDK (chỉ bật các audio decoder cần thiết: `flac`, `alac`, `wmav1`, `wmav2`, `wmapro`, `mp3`, `aac`, `vorbis`, `opus`, `pcm_*`, `ac3`, `eac3` để tối ưu kích thước APK).
* **Video:** Sử dụng bộ giải mã phần cứng `MediaCodec` của hệ thống (`H.264/AVC`, `H.265/HEVC`, `VP9`, `AV1`, `MPEG-4`) kết hợp container extractors mặc định của Media3 (`MP4`, `MKV`, `WEBM`, `MOV`, `AVI`, `3GP`).

#### Cơ chế chuyển đổi mượt `Audio ↔ Video` (Chỉ áp dụng cho tệp Video)
Để chuyển đổi giữa chế độ xem Video (`16:9`) và chế độ nghe Audio (đĩa CD + tắt màn hình tiết kiệm pin) mà **không reload nguồn phát và không khựng âm thanh**:

```mermaid
sequenceDiagram
    participant UI as NowPlayingScreen
    participant Ctrl as PlaybackController
    participant Player as ExoPlayer
    participant Dec as Hardware VideoDecoder

    Note over UI,Dec: Người dùng đang xem tệp Video (MP4/MKV)
    UI->>Ctrl: toggleVideoMode(enabled = false)
    Ctrl->>Player: clearVideoSurface()
    Ctrl->>Player: setTrackTypeDisabled(TRACK_TYPE_VIDEO, true)
    Player->>Dec: Giải phóng Video Decoder (giữ nguyên Audio Clock)
    Ctrl-->>UI: Emit mode = AUDIO_ONLY (hiển thị Đĩa CD)

    Note over UI,Dec: Người dùng gạt lại sang chế độ Video
    UI->>Ctrl: toggleVideoMode(enabled = true)
    Ctrl->>Player: setTrackTypeDisabled(TRACK_TYPE_VIDEO, false)
    UI->>Player: Gắn SurfaceView mới (setVideoSurfaceView)
    Player->>Dec: Khởi tạo lại Video Decoder đồng bộ theo Audio Clock
    Ctrl-->>UI: Emit mode = VIDEO (hiển thị khung 16:9)
```

* **Quy tắc giao diện cứng:** Nếu `currentMedia.type == MediaType.AUDIO`, trạng thái `supportsVideoToggle = false` → nút gạt `Audio | Video` và nút PiP **không bao giờ được render**.
* **Picture-in-Picture (PiP):** Chỉ kích hoạt tự động (`setAutoEnterEnabled(true)` trên API 31+ hoặc `enterPictureInPictureMode` trong `onUserLeaveHint` trên API 29–30) khi đồng thời thỏa 3 điều kiện: `isPlaying == true`, `currentMedia.type == VIDEO`, và `videoMode == VIDEO`. Khi người dùng chuyển sang `AUDIO_ONLY`, PiP lập tức bị vô hiệu để bấm Home sẽ thu gọn về phát nền thuần túy.

### 3.2. Chuỗi xử lý DSP & Visualizer không cần quyền `RECORD_AUDIO`

Thay vì dùng `android.media.audiofx.Equalizer` (thường chỉ có 5 băng tần và phụ thuộc hãng máy) hoặc `android.media.audiofx.Visualizer` (đòi hỏi quyền `RECORD_AUDIO`), FluxTV chèn chuỗi **custom `AudioProcessor`** trực tiếp vào `DefaultAudioSink` của ExoPlayer:

```mermaid
flowchart LR
    Dec["Audio Decoder (PCM 16/32-bit Float)"]
    RG["1. ReplayGainProcessor (Track / Album Gain + Preamp)"]
    EQ["2. TenBandEqProcessor (10 Biquad Peaking + Low-Shelf Bass Boost)"]
    Lim["3. SoftLimiterProcessor (Chống clipping > 0 dBFS)"]
    FFT["4. VisualizerTapProcessor (Lock-free Ring Buffer -> FFT 64-bin)"]
    Sonic["5. SonicAudioProcessor (Speed 0.5x-2.5x giữ cao độ)"]
    Sink["DefaultAudioSink (AudioTrack Output)"]

    Dec --> RG --> EQ --> Lim --> FFT --> Sonic --> Sink
```

* **10-Band Equalizer & Bass Boost:** Cài đặt 10 bộ lọc Biquad IIR (tâm tần số: `31Hz`, `62Hz`, `125Hz`, `250Hz`, `500Hz`, `1kHz`, `2kHz`, `4kHz`, `8kHz`, `16kHz`, dải `-12 dB .. +12 dB`) cùng bộ lọc Low-Shelf tại `80Hz` cho Bass Boost, tính toán trên mẫu dấu phẩy động `Float32` (`C.ENCODING_PCM_FLOAT`) để tránh méo lượng tử.
* **ReplayGain / Loudness Normalization:**
  * Ưu tiên đọc thẻ `REPLAYGAIN_TRACK_GAIN` / `REPLAYGAIN_ALBUM_GAIN` và `REPLAYGAIN_TRACK_PEAK` từ metadata của tệp.
  * Với tệp Video hoặc tệp Audio không có thẻ ReplayGain: hỗ trợ chế độ chuẩn hóa độ ồn mặc định (`fallbackPreampDb`) kết hợp limiter mềm, giúp mức âm lượng đồng đều khi phát lẫn lộn nhạc và video.
* **VisualizerTapProcessor (Cho vòng sóng âm 360°):**
  * Chỉ sao chép buffer PCM vào một vòng đệm không khóa (*lock-free ring buffer*) khi cờ `isVisualizerObserved == true` (tức người dùng đang mở màn hình `Now Playing` và màn hình đang bật). Khi thu nhỏ hoặc khóa máy, processor bỏ qua hoàn toàn (zero overhead).
  * Tính FFT (Radix-2, kích thước cửa sổ `1024` mẫu, cửa sổ Hann) trên một luồng nhẹ và phát mảng 48–64 thanh chuẩn hóa (`0f..1f`, đã làm mượt bằng bộ lọc EMA *attack/decay*) về Compose Canvas ở 60Hz.

### 3.3. Các tính năng phát chuyên sâu

| Tính năng | Cơ chế triển khai kỹ thuật |
|---|---|
| **Gapless Playback** | Kích hoạt mặc định qua hàng đợi liên tục của `ExoPlayer`; đọc thông số `encoderDelay` và `encoderPadding` từ MP3/AAC/FLAC/Opus. |
| **Smart Resume** | Kích hoạt với tệp có `durationMs >= resumeThresholdMs` (mặc định `900_000 ms` = 15 phút). Ghi `resumePositionMs` vào Room mỗi 5 giây khi đang phát, khi pause, khi chuyển bài và trong `onTaskRemoved()`. Tự động đặt lại `0` khi tiến độ đạt `>= 97%` hoặc thời lượng còn lại `< 15 giây`. |
| **Lặp đoạn A–B (`A–B Loop`)** | Máy trạng thái `OFF → POINT_A_SET(aMs) → LOOPING(aMs, bMs)`. Sử dụng `exoPlayer.createMessage(...)` gắn lịch kích hoạt chính xác tại mốc `positionMs = bMs` (kèm cờ `deleteAfterDelivery = false`) để gọi `seekTo(aMs)` ngay trên playback looper, đảm bảo độ chính xác cao hơn polling từ UI. |
| **Hẹn giờ tắt (Sleep Timer)** | Bộ đếm chạy độc lập bên trong `FluxMediaService`. Trong 15 giây cuối, áp dụng đường cong giảm âm lượng logarit từ `1.0f → 0.0f` (bước 250ms), gọi `pause()`, sau đó khôi phục `player.volume = 1.0f` và lưu vị trí *Smart Resume*. |
| **Quản lý Hàng đợi (`Play Queue`)** | Đồng bộ trực tiếp với timeline của `ExoPlayer` (`addMediaItem`, `moveMediaItem`, `removeMediaItem`). Hỗ trợ *Play Next*, *Add to Queue*, kéo-thả sắp xếp và lưu snapshot hàng đợi (`queue_state`) vào Room để khôi phục nguyên trạng sau khi khởi động lại ứng dụng. |
| **Crossfade (0–12s)** *(Phase 2)* | Triển khai bằng bộ điều phối Dual-ExoPlayer trong `FluxMediaService` (chỉ áp dụng khi phát Audio liên tiếp, tự động tắt nếu đang phát Video hoặc người dùng bật ưu tiên Gapless trong cùng album). |

---

## 4. Kiến trúc Lưu trữ, Quét Thư viện & Scoped Storage (`:core:storage` & `:core:database`)

### 4.1. Quét MediaStore tăng dần & Cây thư mục (`Folder-First`)
1. **Nguồn dữ liệu:** Truy vấn song song `MediaStore.Audio.Media.EXTERNAL_CONTENT_URI` và `MediaStore.Video.Media.EXTERNAL_CONTENT_URI` trên tất cả volume trả về từ `MediaStore.getExternalVolumeNames(context)` (bao gồm bộ nhớ trong `external_primary` và thẻ SD).
2. **Quét tăng dần (Incremental Sync):**
   * So sánh cặp `(mediaStoreId, dateModified, size)` giữa kết quả `MediaStore` và bảng `media_items` trong Room.
   * Chỉ gọi TagLib đọc sâu metadata (bit depth, sample rate, ReplayGain, embedded cover flag) cho các tệp **mới thêm** hoặc **vừa chỉnh sửa**, đồng thời dọn các bản ghi đã bị xóa khỏi thiết bị.
   * Đăng ký `ContentObserver` (debounce 1.5 giây) để tự động đồng bộ lại khi người dùng chép/xóa tệp từ trình quản lý tệp khác.
3. **Cấu trúc Thư mục thực tế:**
   * Xây dựng đường dẫn từ `VOLUME_NAME` + `RELATIVE_PATH` (luôn khả dụng từ Android 10 / API 29). Ví dụ: `Internal Storage › Music › Lossless › Acoustic`.
   * Lưu cấu hình ẩn/hiện thư mục trong `folder_preferences` (mặc định ẩn các đường dẫn chứa `Notifications/`, `Ringtones/`, `Alarms/`, `Android/media/`).
   * Áp dụng lọc thời lượng tối thiểu (`minAudioDurationMs`, mặc định `30_000 ms`, chỉ áp dụng cho Audio hoặc tùy chọn cho cả Video) trực tiếp ở câu truy vấn SQL của Room.

### 4.2. Truy cập tệp `.lrc`, `.srt`, `.vtt`, `.m3u8` bằng SAF (Chuẩn Play Store)

Do Android 10+ Scoped Storage không cho phép `MediaStore` nhìn thấy tệp văn bản nằm cạnh tệp nhạc/video:
1. **Chế độ tự động (Khuyến nghị):** Trong *Settings* hoặc khi người dùng mở tab *Lyrics / Subtitles* lần đầu, ứng dụng gợi ý cấp quyền đọc thư mục chứa nhạc/video qua `Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)` và lưu bền vững bằng `contentResolver.takePersistableUriPermission(treeUri, FLAG_GRANT_READ_URI_PERMISSION or FLAG_GRANT_WRITE_URI_PERMISSION)`.
2. **Lập chỉ mục nhanh tệp phụ:** Khi có quyền cây SAF, một worker nền ánh xạ `(relativePath, baseFileName) → documentUri` cho các đuôi `.lrc`, `.srt`, `.vtt`, `.m3u`, `.m3u8` vào bảng `sidecar_files` của Room. Khi mở bài hát/video, việc tìm tệp lời hoặc phụ đề cùng tên tốn `< 2ms` (không cần duyệt lại `DocumentFile` chậm chạp).
3. **Chế độ thủ công (Không cần cấp quyền thư mục):** Người dùng luôn có thể chọn lẻ một tệp `.lrc`, `.srt`, `.vtt` hoặc nhập `.m3u8` qua `ACTION_OPEN_DOCUMENT`, và xuất `.m3u8` (mã hóa UTF-8, đường dẫn tương đối) qua `ACTION_CREATE_DOCUMENT`.
4. **Hỗ trợ định dạng lời & phụ đề:**
   * `.lrc`: Hỗ trợ định dạng chuẩn `[mm:ss.xx]`, nhiều timestamp trên một dòng, thẻ `[offset:±ms]`, và nhúng sẵn trong thẻ `USLT`/`SYLT`/`LYRICS` của tệp nhạc.
   * `.srt` / `.vtt`: Tích hợp trực tiếp với `MediaItem.SubtitleConfiguration` của Media3 để render phụ đề đồng bộ trên khung hình Video (hỗ trợ tùy chỉnh cỡ chữ và nền mờ).

### 4.3. Đọc & Chỉnh sửa Metadata gốc (`TagLib JNI` + `createWriteRequest`)

* **Đọc Metadata:** Dùng **TagLib** (biên dịch C++ qua NDK) đọc trực tiếp từ file descriptor (`contentResolver.openFileDescriptor(uri, "r")`), giúp tránh sao chép tệp ra bộ nhớ tạm và hỗ trợ trọn vẹn `MP3 (ID3v2.3/2.4)`, `FLAC (Vorbis)`, `M4A/ALAC (MP4 atoms)`, `WAV`, `OGG`, `OPUS`, `WMA`.
* **Luồng ghi Metadata an toàn trên Android 10–15:**
  1. Kiểm tra quyền ghi với `contentUri`:
     * **API 30+ (Android 11+):** Tạo `PendingIntent` qua `MediaStore.createWriteRequest(contentResolver, listOf(uri))` và chạy bằng `ActivityResultContracts.StartIntentSenderForResult()`.
     * **API 29 (Android 10):** Thử mở ghi; nếu ném `RecoverableSecurityException`, phóng `userAction.actionIntent.intentSender` để xin xác nhận người dùng.
  2. Sao chép tệp gốc sang tệp tạm an toàn trong `context.cacheDir/tag_edit/`, dùng TagLib ghi tiêu đề, nghệ sĩ, album và ảnh bìa mới lên tệp tạm, kiểm tra tính toàn vẹn (*verify header*), sau đó ghi đè lại vào `ParcelFileDescriptor` (`"rwt"`) của tệp gốc.
  3. Xóa tệp tạm, gọi cập nhật lại chỉ mục `MediaStore` và cập nhật tức thì bảng `media_items` + làm mới cache ảnh Coil.

### 4.4. Trích xuất Thumbnail Video & Phân tích Waveform

* **Video Thumbnail (mốc 15%–20%):**
  * Cài đặt custom `VideoThumbnailFetcher` trong **Coil 3**.
  * Gọi `MediaMetadataRetriever.getFrameAtTime(durationUs * 18 / 100, OPTION_CLOSEST_SYNC)` (có `getScaledFrameAtTime` trên API 27+ với cạnh tối đa `512px` để tiết kiệm RAM).
  * Kiểm tra độ sáng trung bình trên bản thu nhỏ `16×16`: nếu khung hình quá tối (luma `< 15`), tự động thử lại tại mốc `30%`.
  * Lưu vào Disk Cache riêng biệt của Coil (giới hạn `150 MB`, chính sách LRU).
* **Waveform Scrubber Data (Thanh tua sóng âm bo tròn đầu):**
  * Khi người dùng phát một tệp (hoặc chạy nền với mức ưu tiên thấp), `WaveformExtractor` giải mã rút gọn âm thanh bằng `MediaExtractor` + `MediaCodec` (lấy mẫu theo bước nhảy *stride* để một tệp `FLAC` 5 phút chỉ mất `~150–300ms` phân tích).
  * Nén kết quả thành đúng **120 cột** biên độ chuẩn hóa `0..100` (`ByteArray` chỉ tốn `120 bytes` / bài) lưu trong bảng `waveform_cache` kèm `dateModified`. Trong lúc chờ phân tích lần đầu, thanh scrubber hiển thị sóng giữ chỗ mềm mại rồi chuyển mượt sang sóng thật.

### 4.5. Thiết kế Cơ sở dữ liệu Room (`FluxDatabase`)

```mermaid
erDiagram
    media_items ||--o| waveform_cache : "has cached waveform"
    media_items ||--o{ playlist_entries : "belongs to"
    playlists ||--o{ playlist_entries : "contains"
    media_items ||--o{ playback_history : "logs play"
    media_items ||--o| sidecar_files : "matches .lrc/.srt"

    media_items {
        long media_store_id PK
        string content_uri
        string media_type "AUDIO | VIDEO"
        string title
        string artist
        string album
        string normalized_search_text "Khong dau TV"
        string volume_name
        string relative_path
        string file_name
        string mime_type
        string format_badge "FLAC 24-BIT | MP4 1080P"
        long duration_ms
        long size_bytes
        long date_modified
        int sample_rate
        int bit_depth
        int video_width
        int video_height
        float replay_gain_track_db
        float replay_gain_album_db
        long resume_position_ms
        boolean is_favorite
        int play_count
        long last_played_at
    }

    folder_preferences {
        string folder_key PK "volume + relative_path"
        boolean is_hidden
        boolean is_pinned
    }

    playlists {
        long playlist_id PK
        string name
        long created_at
        long updated_at
        string source_m3u_uri
    }

    playlist_entries {
        long entry_id PK
        long playlist_id FK
        long media_store_id FK
        int sort_order
        long added_at
    }

    waveform_cache {
        long media_store_id PK
        long date_modified
        blob amplitudes_120 "120 bytes (0..100)"
    }

    sidecar_files {
        string lookup_key PK "relative_path + basename + ext"
        string extension "lrc | srt | vtt"
        string document_uri
    }

    saf_folder_grants {
        string tree_uri PK
        string mapped_relative_path
        long granted_at
    }

    queue_state {
        int position_index PK
        long media_store_id
        boolean is_current
    }
```

* **Tìm kiếm tức thì không dấu tiếng Việt:** Cột `normalized_search_text` được tiền xử lý khi ghi vào Room (`Normalizer.normalize(text, Form.NFD)` loại bỏ dấu thanh/mũ, chuyển `đ/Đ → d`, viết thường, gộp `title + artist + album + format_badge + relative_path`) và đánh chỉ mục bằng bảng ảo `media_items_fts` (`@Fts4`) để truy vấn mượt trên thư viện > 10.000 tệp.

---

## 5. Thiết kế Giao diện Aura Flow, Đồ họa & Đa ngôn ngữ (`:core:designsystem`)

### 5.1. Hệ thống Token Màu sắc & Tài sản Thương hiệu
* **Nền OLED & Kính mờ:**
  * `BackgroundOled = #08090C`
  * `SurfaceElevated = #11141C`
  * `GlassSurface = #FFFFFF` độ mờ `8%` + viền `1dp` `#FFFFFF` độ mờ `14%` (dùng `Modifier.blur()` trên Android 12+ và gradient bán trong suốt fallback gọn nhẹ trên Android 10–11 để tránh giật lag).
  * `BrandGradient = [#0863F2 (0%) → #1FA0EF (48.6%) → #7D0FF0 (100%)]` (định nghĩa chuẩn vector từ `Logo/FluxTX_Logo_White&FullAura.py`).
  * `TextPrimary = #F5F7FA`, `TextSecondary = #9EA6B8`.
* **Quy chuẩn tài sản vector trong `Logo/` trước khi đưa vào `res/`:**
  * Logo khóa ngang chính thức có 2 biến thể vector thuần: `fluxtv-logo-full-aura.svg` (Full Aura Gradient) và `fluxtv-logo-all-white.svg` (All-White `#FFFFFF` trên nền trong suốt).
  * Biểu tượng Minimal Modular `F` chuẩn lưới `1024×1024` (`fluxtv-icon-aura.svg` và `fluxtv-icon-white.svg`) sẵn sàng nhập trực tiếp thành Android Vector Drawable (`.xml`) cho **Adaptive Icon** (`ic_launcher_foreground.xml`, `ic_launcher_background.xml` màu `#08090C`, `ic_launcher_monochrome.xml` từ `fluxtv-icon-white.svg` cho Android 13+ Themed Icons).
  * `Vutx_Logo.svg` sử dụng nền gradient Aura (`#0863F2 → #1FA0EF → #7D0FF0`) với vòng tròn viền và monogram màu trắng `#FFFFFF`, hài hòa trực tiếp trên nền tối OLED `#08090C` của màn hình *About FluxTV*.
* **Hệ thống Biểu tượng (`Iconography`) & Hình ảnh Minh họa (`Aura Illustrations`):**
  * **Icons (2 biến thể trên lưới `24×24dp`):** **Line (`stroke = 2dp`, `StrokeCap.Round`, `StrokeJoin.Round`)** cho trạng thái tĩnh, thanh công cụ và điều hướng không chọn; **Solid** cho tab đang hoạt động, nút yêu thích đã đánh dấu và cụm điều khiển phát chính.
  * **Illustrations (6 trạng thái chuẩn OLED kính mờ):** `Empty Search Result`, `Folder Empty`, `Playlists Empty`, `File Error`, `Save Confirm` (trước khi gọi `MediaStore.createWriteRequest`), và `Success` — lưu dưới dạng Android Vector Drawable / Compose Canvas trong `:core:designsystem` với ánh sáng ngữ nghĩa dịu mắt.

### 5.2. Thuật toán Quầng sáng Aura & Chuẩn Tương phản WCAG AA
```kotlin
// Quy trình rút & kẹp màu thích ứng từ ảnh bìa (chạy trên Dispatchers.Default)
val rawSwatch = palette.vibrantSwatch ?: palette.dominantSwatch ?: defaultBrandColor
val hsl = FloatArray(3).also { ColorUtils.colorToHSL(rawSwatch.rgb, it) }

hsl[1] = hsl[1].coerceAtMost(0.65f)       // Kẹp độ bão hòa <= 65%
hsl[2] = hsl[2].coerceIn(0.18f, 0.35f)    // Kẹp độ sáng trong [18%, 35%]

val clampedAuraColor = ColorUtils.HSLToColor(hsl)
// Kiểm tra bảo vệ bổ sung: đảm bảo tỷ lệ tương phản với chữ trắng #FFFFFF >= 4.5:1
val safeAuraColor = ensureMinContrastWithWhite(clampedAuraColor, minRatio = 4.5)
```
* Quầng sáng hiển thị bằng `RadialGradient` phủ lên nền `#08090C` với hệ số alpha nhân theo thanh chỉnh **Cường độ ánh sáng Aura** (`0%–100%`) trong Cài đặt, chuyển màu giữa các bài hát bằng `animateColorAsState(tween(600))`.

### 5.3. Tối ưu Đồ họa 60/120fps trên Compose Canvas
Để đạt khung hình mượt mà và không làm nóng máy, mọi yếu tố động trên màn hình `Now Playing` **không được kích hoạt Compose Recomposition ở mỗi frame**:
* **Đĩa CD xoay:** Lưu góc xoay trong `Animatable` / state đọc trực tiếp bên trong `Modifier.graphicsLayer { rotationZ = angle }` (chỉ kích hoạt giai đoạn Draw/GPU layer, bỏ qua Composition và Layout). Vẽ lớp rãnh đĩa đồng tâm, ánh phản quang chéo và trục kính mờ ở tâm bằng `drawWithCache`.
* **Vòng sóng âm 360°:** Đọc trực tiếp mảng `FloatArray` (đã cập nhật từ `VisualizerTapProcessor`) bên trong `Canvas` bằng `drawLine(..., cap = StrokeCap.Round)` quay đều theo tọa độ cực quanh đĩa CD.
* **Thanh tua Waveform bo tròn đầu:** Vẽ 120 cột `StrokeCap.Round` bằng `Canvas`; phân tách màu cột đã phát (gradient Aura) và chưa phát (trắng mờ `22%`). Khi người dùng kéo ngón tay (`pointerInput`), kích hoạt `HapticFeedbackConstants.CLOCK_TICK` mỗi khi con trỏ trượt sang cột mới.

### 5.4. Full-Screen Edge-to-Edge & Cử chỉ Video
* `MainActivity` gọi `enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(TRANSPARENT))`.
* Mọi màn hình danh sách tự áp dụng `WindowInsets.statusBars`, `WindowInsets.navigationBars` và `WindowInsets.displayCutout` dưới dạng padding nội dung để giao diện tràn viền hoàn toàn nhưng không bị che nút bấm.
* Khi chuyển sang xem Video toàn màn hình xoay ngang: ẩn cả status bar và navigation bar bằng `WindowInsetsControllerCompat` (`BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`).
* Cử chỉ màn hình Video: vuốt dọc nửa trái (chỉnh độ sáng `window.attributes.screenBrightness`), vuốt dọc nửa phải (chỉnh âm lượng `AudioManager.STREAM_MUSIC`), chạm đúp trái/phải (`±10s` kèm phản hồi thị giác), chạm đơn (ẩn/hiện thanh điều khiển sau 3 giây).

### 5.5. Đa ngôn ngữ tức thì (`English` mặc định ↔ `Tiếng Việt`)
* Khai báo mặc định chuỗi tài nguyên tại `res/values/strings.xml` (**English**) và bản dịch đầy đủ tại `res/values-vi/strings.xml` (**Tiếng Việt**).
* Bật `android:autoStoreLocales="true"` qua `AppLocalesMetadataHolderService` trong `AndroidManifest.xml` (hỗ trợ ngược về Android 10–12).
* Khi người dùng chuyển ngôn ngữ trong *Settings*, gọi `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))` → hệ thống cập nhật tức thì giao diện mà không cần tắt mở lại ứng dụng và đồng bộ trực tiếp với mục *App Language* trong Cài đặt hệ thống từ Android 13+.

---

## 6. Hệ thống Lock Screen & Home Screen Widgets (`:feature:widget`)

### 6.1. Lock Screen & System Media Controls (Chuẩn Android OS)
* Sử dụng `MediaSession` kết hợp `DefaultMediaNotificationProvider` tùy biến của AndroidX Media3.
* **Nút điều khiển hiển thị:** Cung cấp cụm chuẩn `Previous`, `Play/Pause`, `Next` cùng custom session command cho nút **Favorite (Yêu thích)** để hiển thị ngay trên thanh điều khiển màn hình khóa và trung tâm thông báo Android 13+.
* **Đồng bộ trạng thái Bluetooth & Ảnh bìa:** Gắn ảnh bìa tối ưu độ phân giải (`512×512`) qua `MediaMetadata.Builder().setArtworkData(...)`; Android SystemUI tự động hiển thị nút chuyển thiết bị đầu ra (*Output Switcher* / trạng thái tai nghe Bluetooth) và thanh tiến độ sóng đặc trưng của hệ điều hành.

### 6.2. Home Screen Player Widgets (`4×1 Compact` & `4×2 Expanded` — Jetpack Glance)
Do giới hạn `RemoteViews` của Android không hỗ trợ hoạt ảnh 60fps liên tục trên màn hình chính, các Home Widget được thiết kế tối ưu pin và sắc nét:
* **Mô hình cập nhật hướng sự kiện (Event-Driven):**
  * Cập nhật tức thì khi: đổi bài, thay đổi trạng thái `Play/Pause`, bấm `Favorite`, hoặc đổi cấu hình Aura.
  * Cập nhật tiến độ sóng âm theo nhịp nhẹ (mỗi 5–10 giây) **chỉ khi** `isPlaying == true` và `PowerManager.isInteractive == true` (tự động dừng hoàn toàn khi tắt màn hình).
* **Render đồ họa sắc nét:**
  * Đĩa CD mini bo tròn (tĩnh), nền kính mờ có quầng Aura dịu nhẹ và thanh sóng âm bo tròn đầu (`pill-shaped`) hiển thị **tiến trình phát tĩnh** được vẽ ra `Bitmap` kích thước gọn trên nền trước khi gắn vào `GlanceImage`, bảo đảm giao diện đồng nhất trên mọi Launcher (Pixel, One UI, HyperOS).
  * **4×1 Compact:** Đĩa CD mini · Tên bài & nghệ sĩ · Thanh sóng tiến trình gọn · `Play/Pause` · `Next`.
  * **4×2 Expanded:** Đĩa CD kèm vòng viền nhịp tĩnh · Nhãn chất lượng (`FLAC 24-BIT` / `MP4 1080P`) · Nút `Favorite` · Thanh sóng âm bo tròn đầu · Cụm `Previous` · `Play/Pause` · `Next`.
* **Xử lý tương tác:** Mọi nút bấm dùng `ActionCallback` gửi lệnh trực tiếp tới `FluxMediaService` thông qua `MediaController` hoặc PendingIntent của `MediaButtonReceiver`, **không mở Activity** trừ khi người dùng chạm vào khu vực ảnh bìa/tiêu đề.

---

## 7. Kiểm soát Chất lượng, Hiệu năng & Bảo chứng Quyền riêng tư

### 7.1. Kiểm tra tự động Zero-Network trong CI/CD
Bổ sung một Gradle verification task (`verifyPrivacyManifest`) chạy trên `mergedManifest.xml` của bản build Release:
* **Fail build ngay lập tức** nếu tồn tại bất kỳ quyền cấm nào (`INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `AD_ID`).
* Áp dụng `<uses-permission android:name="android.permission.INTERNET" tools:node="remove" />` phòng vệ cho các dependency bắc cầu (nếu có).

### 7.2. Chỉ tiêu Hiệu năng mục tiêu (Performance Budgets)
| Hạng mục | Chỉ tiêu mục tiêu | Giải pháp đạt chuẩn |
|---|---|---|
| **Cold Start → Library sẵn sàng** | `< 500 ms` | Đọc dữ liệu ngay từ Room cache; quét MediaStore tăng dần chạy nền sau frame đầu tiên. |
| **Cuộn danh sách 10.000 mục** | 60/120 fps (`0% jank`) | Paging 3 + Room + Coil memory/disk cache + stable keys trong `LazyColumn`. |
| **Chuyển `Video ↔ Audio`** | `< 50 ms`, không khựng tiếng | Giữ nguyên `ExoPlayer` instance và audio clock; chỉ tắt/bật `TRACK_TYPE_VIDEO` + surface. |
| **Quét thư viện tăng dần (5.000 tệp)** | `< 1.5 giây` | Truy vấn projection tối giản, diff theo `dateModified` + `size`, giao dịch batch trong Room. |
| **Tiêu thụ pin khi phát nền tắt màn hình** | Tương đương trình phát gốc | Tắt `VisualizerTapProcessor`, dừng cập nhật Glance widget khi tắt màn hình, giải phóng video decoder. |

### 7.3. Chiến lược Kiểm thử (Testing Strategy)
* **Unit Tests (`:core:*`):**
  * Kiểm thử chuẩn hóa tìm kiếm tiếng Việt không dấu (`Đêm nay` ↔ `dem nay`).
  * Kiểm thử bộ lọc *Keep Library Tidy* (thư mục ẩn, ngưỡng thời lượng ngắn).
  * Kiểm thử thuật toán kẹp màu Palette HSL đảm bảo tương phản WCAG AA `≥ 4.5:1`.
  * Kiểm thử máy trạng thái `A–B Loop`, `Smart Resume` (ngưỡng 15 phút & reset tại 97%) và bộ parser `.lrc` / `.srt` / `.vtt` / `.m3u8`.
  * Kiểm thử toán học bộ lọc Biquad 10-band EQ và ReplayGain limiter (đảm bảo không NaN/overflow).
* **Instrumented & UI Tests (`androidTest`):**
  * Kiểm thử Room migrations & truy vấn FTS4.
  * Kiểm thử vòng đời `FluxMediaService` (chuyển đổi `Audio ↔ Video`, Audio Focus khi có cuộc gọi đến, ngắt kết nối tai nghe Bluetooth `ACTION_AUDIO_BECOMING_NOISY` tự động pause).
  * Compose UI tests xác minh nút gạt `Audio | Video` **chỉ xuất hiện với Video**, không xuất hiện với Audio; kiểm thử đổi ngôn ngữ tức thì `EN ↔ VI`.

---

## 8. Lộ trình Triển khai Đề xuất (Implementation Roadmap)

| Giai đoạn | Mục tiêu chính | Đầu ra kiểm chứng được |
|---|---|---|
| **Phase 1: Core Foundation & Unified Player (MVP)** | Khởi tạo dự án multi-module, Room DB, MediaStore incremental scanner, Folder-First + Tidy Library, `FluxMediaService` (ExoPlayer + FFmpeg audio), chuyển mượt `Audio ↔ Video`, PiP, Play Queue, Edge-to-Edge 3 tab + Mini-Player. | Cài đặt APK chạy mượt trên Android 10–15, phát đủ định dạng Audio/Video, tắt màn hình nghe tiếp Video không khựng tiếng, Zero-Network pass CI. |
| **Phase 2: Aura Flow Visuals, DSP & Lyrics/Subtitles** | Hoàn thiện Design System Aura Flow + WCAG AA Palette, đĩa CD xoay + vòng sóng âm 360° (`VisualizerTapProcessor`), thanh Waveform Scrubber + Haptics, 10-Band EQ + Bass Boost + ReplayGain, Smart Resume, A–B Loop, Sleep Timer, SAF nạp `.lrc`/`.srt`/`.vtt`. | Trải nghiệm nghe/xem hoàn chỉnh đúng bản sắc thị giác Aura Flow, chạy ổn định 60/120fps, không cần quyền `RECORD_AUDIO`. |
| **Phase 3: Tag Editor, Playlists, Widgets & Localization** | Tích hợp TagLib JNI + `createWriteRequest` sửa Metadata gốc, Playlists thông minh + Nhập/Xuất `.m3u8`, Lock Screen Media Controls tùy biến action Favorite, Home Widgets Glance (`4×1`, `4×2`), màn hình *About FluxTV* và chuyển ngôn ngữ tức thì `EN ↔ VI`. | Đạt đủ 100% tính năng theo bản đặc tả sản phẩm, sẵn sàng kiểm thử beta. |
| **Phase 4: Crossfade & Production Polish** | Bổ sung Crossfade (0–12s) cho Audio, tối ưu Baseline Profiles (R8/ART) giảm thời gian khởi động, kiểm thử tương thích sâu trên thiết bị thực (Samsung, Pixel, Xiaomi) và hoàn thiện hồ sơ Play Store. | Bản phát hành v1.0 đạt toàn bộ chỉ tiêu hiệu năng & ổn định sản xuất. |
