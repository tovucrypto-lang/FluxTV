# FluxTV — Đặc tả Sản phẩm & Kiến trúc Ứng dụng

> **Ngôn ngữ thị giác:** Aura Flow (Adaptive Ambient Dark · OLED `#08090C`)  
> **Nền tảng:** Android Native (Kotlin · Jetpack Compose · Media3)  
> **Ngôn ngữ mặc định:** Tiếng Anh (English) — hỗ trợ chuyển đổi linh hoạt sang Tiếng Việt

---

## 1. Định vị Sản phẩm & Chân dung Người dùng

### Định vị cốt lõi
**FluxTV** là ứng dụng phát nhạc và video cá nhân trên Android, hoạt động hoàn toàn trên thiết bị mà không cần kết nối mạng. Ứng dụng hợp nhất toàn bộ tệp âm thanh (Audio) và tệp hình ảnh (Video) trong bộ nhớ máy vào một không gian thưởng thức liền mạch, dịu êm và riêng tư tuyệt đối.

### Triết lý Sản phẩm (Product Pillars)
* **Riêng tư trọn vẹn & Không cần kết nối mạng:** Không khai báo quyền truy cập Internet, không tài khoản, không quảng cáo, không theo dõi dữ liệu; khởi động tức thì trong mọi hoàn cảnh.
* **Hợp nhất Audio & Video tự nhiên:** Xóa bỏ sự phân mảnh giữa ứng dụng nghe nhạc và trình xem video; cho phép chuyển mượt từ xem video sang nghe phần âm thanh khi tắt màn hình.
* **Sắp xếp gọn gàng theo thư mục (Folder-First):** Tôn trọng cấu trúc thư mục người dùng tự tổ chức trên bộ nhớ máy hoặc thẻ nhớ, kèm bộ lọc giúp ẩn đi các đoạn âm thanh ngắn hoặc thông báo hệ thống không mong muốn.
* **Trải nghiệm thị giác Aura Flow & Full-Screen Edge-to-Edge:** Giao diện tràn viền hoàn toàn (không bị ảnh hưởng bởi thanh trạng thái hay thanh điều hướng hệ thống), kết hợp ánh sáng khuếch tán thích ứng theo ảnh bìa, đĩa CD xoay kèm vòng sóng âm theo nhịp và các thanh sóng âm bo tròn đầu mềm mại.
* **UX Writing thân thiện, nhẹ nhàng:** Sử dụng ngôn ngữ ấm áp, tinh tế, mặc định tiếng Anh và cho phép chuyển đổi ngôn ngữ tức thì ngay trong ứng dụng.

### Nhóm người dùng mục tiêu & Kịch bản sử dụng
| Phân khúc | Loại tệp thường lưu | Nhu cầu trọng yếu |
|---|---|---|
| **Người sưu tầm & yêu âm nhạc (Collector / Audiophile)** | `FLAC`, `WAV`, `ALAC`, `MP3 320kbps`, Live Session `MP4/MKV` | Duyệt theo cấu trúc thư mục gốc, phát nối tiếp không khoảng lặng (*Gapless*), cân bằng âm lượng (*ReplayGain*), hiển thị đĩa CD và lời bài hát đồng bộ `.lrc`. |
| **Người học tập & tự rèn luyện** | Video bài giảng, Podcast, Audiobook, tệp luyện nghe ngoại ngữ | Ghi nhớ vị trí đang nghe/xem dở (*Smart Resume*), tùy chỉnh tốc độ phát (0.5x–2.5x), lặp đoạn A–B, tắt màn hình nghe tiếp phần tiếng từ video. |
| **Người di chuyển thường xuyên** | Bộ sưu tập nhạc và MV tải sẵn cho chuyến bay, lái xe, tàu hỏa | Mở ứng dụng phát ngay không phụ thuộc sóng mạng, thao tác một tay mượt mà, điều khiển tiện lợi qua Lock Screen Widget, Player Widget và tai nghe Bluetooth. |

---

## 2. Kiến trúc Tính năng Cốt lõi (Core Functional Modules)

### Module A: Trình phát Hợp nhất (Unified Audio & Video Engine)
* **Trải nghiệm Audio (Đĩa CD & Vòng sóng âm 360°):**
  * Ảnh bìa bài hát hiển thị dạng **hình tròn giống đĩa CD** xoay chậm theo trạng thái phát, đi kèm hiệu ứng rãnh đĩa, phản quang và trục kính mờ ở tâm.
  * Bao quanh đĩa CD là **vòng sóng âm 360°** chuyển động theo nhịp điệu bản nhạc, với từng thanh sóng được bo tròn đầu mềm mại.
  * Giao diện phát Audio giữ sự tối giản tuyệt đối, **không hiển thị nút chuyển đổi Audio ↔ Video**.
* **Trải nghiệm Video & Chuyển đổi mượt Audio ↔ Video:**
  * Nút gạt kính mờ `Audio | Video` **chỉ xuất hiện trên màn hình phát tệp Video**.
  * *Chế độ Video:* Hiển thị khung hình tỷ lệ `16:9` sắc nét, hỗ trợ xoay ngang toàn màn hình, cử chỉ vuốt chỉnh độ sáng/âm lượng, chạm đúp tua nhanh ±10 giây và chế độ **Picture-in-Picture (PiP)**.
  * *Chế độ Audio (khi đang phát Video):* Ngắt luồng render hình ảnh để tiết kiệm pin, chuyển sang giao diện đĩa CD gọn nhẹ và tiếp tục phát âm thanh mượt mà khi khóa màn hình.
* **Hỗ trợ định dạng rộng:**
  * *Audio:* `MP3`, `FLAC`, `WAV`, `M4A`, `AAC`, `OGG`, `OPUS`, `ALAC`, `WMA`.
  * *Video:* `MP4`, `MKV`, `WEBM`, `MOV`, `AVI`, `3GP`.
* **Điều khiển phát chuyên sâu:**
  * *Gapless Playback* (phát nối tiếp không khoảng lặng) và *Crossfade* tùy chỉnh (0–12 giây).
  * *Smart Resume:* Tự động ghi nhớ mốc thời gian dừng cho các tệp dài (mặc định ≥ 15 phút).
  * *Lặp đoạn A–B*, *Tốc độ phát* (0.5x–2.5x giữ nguyên cao độ giọng) và *Hẹn giờ tắt (Sleep Timer)* kèm giảm âm lượng dần (*fade-out*).

### Module B: Thư viện Thông minh & Sắp xếp Gọn gàng (Tidy Library)
* **Duyệt Thư mục trực quan (Folder Hierarchy):** Hỗ trợ xem cây thư mục thực tế trên bộ nhớ máy và thẻ SD; cho phép phát toàn bộ hoặc trộn bài trong từng thư mục.
* **Giữ thư viện gọn gàng (Keep Library Tidy):**
  * Cho phép chọn hiển thị hoặc ẩn từng thư mục cụ thể (ví dụ: ẩn thư mục `Notifications`, `Ringtones`, `Alarms`).
  * Thanh trượt **ẩn các đoạn âm thanh ngắn** dưới ngưỡng tùy chỉnh (mặc định `30 giây`).
* **Tìm kiếm & Phân loại nhanh:**
  * Bộ lọc nhanh ngay đầu thư viện (`All` · `Music` · `Video`).
  * Tìm kiếm tức thì không phân biệt dấu theo tên bài, nghệ sĩ, định dạng hoặc tên thư mục.
* **Danh sách phát linh hoạt (Playlists):** Hỗ trợ danh sách tự động (*Favorites*, *Most Loved*, *Recent*), tạo playlist cá nhân và nhập/xuất chuẩn mở `.m3u` / `.m3u8`.

### Module C: Metadata, Lời bài hát & Phụ đề
* **Đọc & Chỉnh sửa Metadata trên thiết bị:** Đọc thẻ ID3v2, Vorbis Comments, MP4 atoms; cho phép cập nhật tiêu đề, nghệ sĩ, album và ảnh bìa.
* **Trích xuất khung hình đại diện cho Video:** Tự động lấy thumbnail tại mốc 15%–20% thời lượng (tránh khung đen đầu video) và lưu bộ nhớ đệm để cuộn danh sách mượt mà.
* **Lời bài hát & Phụ đề:** Hỗ trợ đọc tệp `.lrc` đồng bộ thời gian (chạm vào câu hát để tua tới đúng vị trí) và nạp phụ đề `.srt` / `.vtt` khi xem video.

### Module D: Xử lý Âm thanh (DSP), Sóng âm & Hệ thống Widget
* **Thanh tua Sóng âm bo tròn đầu (Rounded-Cap Waveform Scrubber):** Toàn bộ các cột sóng trên thanh tua bài và trên widget được thiết kế bo tròn hai đầu (`pill-shaped`), phản hồi rung nhẹ (*Haptic Tick*) khi kéo tua.
* **Xử lý âm thanh (DSP):** Equalizer 10 dải tần, Bass Boost và **ReplayGain / Loudness Normalization** giúp đồng bộ mức âm lượng giữa tệp nhạc và tệp video.
* **Hệ thống Widget đồng bộ thời gian thực:**
  * **Lock Screen Media Widget:** Hiển thị kính mờ trên màn hình khóa kèm đĩa CD mini xoay, tên bài hát, trạng thái tai nghe Bluetooth, thanh tiến trình sóng âm bo tròn và cụm nút điều khiển (`Previous` · `Play/Pause` · `Next`).
  * **Home Screen Player Widget (4×1 Compact):** Dạng thanh viên thuốc kính mờ gọn gàng với đĩa CD mini, thanh sóng nhịp, nút Play/Pause và Next.
  * **Home Screen Player Widget (4×2 Expanded):** Thẻ bo tròn lớn hơn có đĩa CD kèm vòng nhịp, nhãn chất lượng (`FLAC 24-BIT`), nút yêu thích, thanh sóng âm bo tròn và đầy đủ nút điều khiển.

### Module E: Giới thiệu Ứng dụng & Đa ngôn ngữ (About & Localization)
* **Màn hình Giới thiệu ứng dụng (About FluxTV):** Trình bày câu chuyện và triết lý ứng dụng, phiên bản hiện tại, thông tin người thiết kế và phát triển (*Tô Vũ*), cam kết quyền riêng tư, danh sách giấy phép mã nguồn mở (*Open-source Licenses*) và thông tin bản quyền (*© 2026 Tô Vũ. All rights reserved.*).
* **Chuyển đổi ngôn ngữ tức thì:** Mặc định hiển thị **Tiếng Anh (English)**, cho phép chuyển nhanh sang **Tiếng Việt** trong Cài đặt mà không cần khởi động lại ứng dụng.

---

## 3. Kiến trúc Thông tin & Điều hướng (Information Architecture)

Ứng dụng sử dụng bố cục **Full-Screen Edge-to-Edge** (tràn viền hoàn toàn, không phụ thuộc system status bar và system navigation bar) với cấu trúc 3 tab chính kết hợp Mini-Player nổi:

| Khu vực | Thành phần & Chức năng chính |
|---|---|
| **Tab 1: Library (Thư viện)** | Lời chào nhẹ nhàng · Thanh tìm kiếm · Bộ lọc (`All / Music / Video`) · Mục *Pick up where you left off* cho tệp dài · Danh sách bộ sưu tập (ảnh tròn cho Audio, bo góc cho Video, kèm nhãn `FLAC`, `MP4`, `1080P`). |
| **Tab 2: Folders (Thư mục)** | Điều hướng Breadcrumb (`On this device › ...`) · Nút mở nhanh *Tidy Library* · Danh sách thư mục kèm số lượng tệp · Nút *Play All* và *Shuffle*. |
| **Tab 3: Playlists (Danh sách phát)** | 3 thẻ thông minh (*Favorites*, *Most Loved*, *Recent*) · Danh sách phát người dùng tự tạo · Nhập/Xuất `.m3u8`. |
| **Floating Aura Mini-Player** | Thanh viên thuốc kính mờ nổi phía trên thanh điều hướng đáy, tích hợp đĩa CD mini xoay, thanh tiến trình mảnh, nút Play/Pause và Next. |
| **Now Playing Overlay (Full-Screen)** | Nền `#08090C` phủ quầng sáng động theo ảnh bìa · **Với Audio:** Đĩa CD xoay + Vòng sóng âm 360° (không có nút chuyển Video) · **Với Video:** Nút gạt `Audio | Video` + Khung hình `16:9` (hoặc chuyển sang đĩa CD khi bật chế độ Audio) · Thanh tua sóng âm bo tròn đầu · Cụm điều khiển chính & thanh công cụ phụ (`Speed`, `A–B Loop`, `EQ`, `Lyrics`, `Sleep`). |
| **Settings (Cài đặt)** | Chọn ngôn ngữ (`English / Tiếng Việt`) · *Keep Library Tidy* (chọn thư mục hiển thị & ngưỡng ẩn đoạn ngắn) · Thanh chỉnh cường độ ánh sáng Aura · Mục truy cập **About FluxTV**. |
| **About FluxTV (Giới thiệu)** | Thẻ thương hiệu FluxTV · Giới thiệu ứng dụng · Thông tin phát triển & ghi nhận · Cam kết quyền riêng tư · Giấy phép mã nguồn mở · Thông tin bản quyền. |

---

## 4. Đặc tả Kỹ thuật & Cam kết Quyền riêng tư (Android Native)

| Hạng mục | Giải pháp kỹ thuật | Mục tiêu thiết kế |
|---|---|---|
| **Ngôn ngữ & UI** | Kotlin + Jetpack Compose | Xây dựng giao diện Full-Screen Edge-to-Edge (`enableEdgeToEdge()` + chế độ ẩn thanh hệ thống khi trải nghiệm toàn màn hình), hiệu ứng chuyển cảnh mượt mà. |
| **Media Engine** | AndroidX Media3 (`ExoPlayer` + `MediaSessionService`) + bộ giải mã mở rộng `FFmpeg` | Xử lý thống nhất Audio & Video trên cùng một pipeline; tách/gắn video surface tức thì khi chuyển chế độ `Audio ↔ Video` trên tệp video mà không khựng tiếng. |
| **Đồ họa & Sóng âm** | Compose `Canvas` + `Palette API` | Vẽ vòng sóng âm 360° theo nhịp quanh đĩa CD và thanh Waveform bo tròn đầu đạt 60/120fps; kẹp độ bão hòa (`≤ 65%`) và độ sáng (`18%–35%`) để chữ trắng luôn đạt chuẩn tương phản WCAG AA (`≥ 4.5:1`). |
| **Widgets Android** | Jetpack Glance (App Widgets) + Media3 `MediaNotificationProvider` | Xây dựng Lock Screen Media Widget và Home Screen Player Widgets (`4×1`, `4×2`) đồng bộ trực tiếp trạng thái phát, tiến trình và nút yêu thích. |
| **Đọc & Quản lý tệp** | `MediaStore API` + `READ_MEDIA_AUDIO` / `READ_MEDIA_VIDEO` (Android 13+) | Tuân thủ chuẩn Scoped Storage của Android, quét nhanh thư viện trên thiết bị và thẻ nhớ ngoài. |
| **Lưu trữ trên thiết bị** | Room Database + Preferences DataStore | Lưu chỉ mục metadata, vị trí *Smart Resume*, danh sách phát, cài đặt ngôn ngữ, cấu hình thư mục hiển thị và cache dữ liệu sóng âm. |
| **Cam kết Quyền riêng tư** | **Không khai báo** `INTERNET`, `ACCESS_NETWORK_STATE`; không tích hợp SDK quảng cáo hay theo dõi | Bảo vệ quyền riêng tư tuyệt đối cho người dùng, không gửi bất kỳ dữ liệu nào ra ngoài thiết bị. |