<p align="center">
  <img src="./Logo/fluxtv-logo-full-aura.svg" alt="FluxTV Logo" width="260" />
</p>

<h1 align="center">FluxTV</h1>

<p align="center">
  <strong>Calm, 100% Offline Unified Audio &amp; Video Player for Android</strong><br />
  Crafted with Kotlin, Jetpack Compose &amp; the <em>Aura Flow</em> OLED Design System
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Version-1.0.2-1FA0EF?style=flat-square" alt="Version 1.0.2" />
  <img src="https://img.shields.io/badge/Platform-Android%2010%2B%20(API%2029–36)-0863F2?style=flat-square" alt="Android 10+" />
  <img src="https://img.shields.io/badge/Kotlin-2.4%20%C2%B7%20Compose-7D0FF0?style=flat-square" alt="Kotlin & Jetpack Compose" />
  <img src="https://img.shields.io/badge/Privacy-100%25%20Offline%20%C2%B7%20Zero%20Network-34D399?style=flat-square" alt="Zero Network" />
</p>

---

## Overview

**FluxTV** is a local-first Android media player that unifies offline **Audio** and **Video** into one calm, OLED-native experience (`#08090C`). Designed around the **Aura Flow** visual language, FluxTV pairs adaptive WCAG AA ambient lighting with tactile playback controls, folder-first organization, and strict zero-network privacy.

---

## Highlights in v1.0.2

### Background Playback, Status Bar, Lock Screen & Home Screen Widgets (New in v1.0.2)
- **Foreground Media Service (`FluxPlaybackService`) & `MediaSession` (`FluxPlaybackManager`):** Seamless background audio playback with native Android `Notification.MediaStyle` controls on both the **Status Bar / Notification Shade** and **Lock Screen** (Previous, Play/Pause, Next, Favorite, live waveform scrubber, and Bluetooth/headset media keys).
- **Interactive Home Screen Widgets (`4×1 Compact` & `4×2 Expanded`):** Live Aura OLED widgets (`FluxCompactWidgetProvider` & `FluxExpandedWidgetProvider`) with circular CD artwork, format badge, progress bar, transport controls, Favorite toggle, Android 12+ live `previewLayout`, and cold-start playback support.
- **Full Offline State Persistence (`FluxLocalStateStore`):** Automatically persists all 13 Settings preferences and full Player/Mini-Player session state (active track, exact timestamp, active Folder/Playlist/Library queue, Repeat/Shuffle mode, and Audio/Video display mode) across app restarts and process death.

### Video Player Controls & Quick Graphic Equalizer (New in v1.0.2)
- **Dedicated Video Player Transport Row:** Replaces Audio controls with **PiP Mode** (native Android 16:9 Picture-in-Picture), **Rewind 10s**, **Play/Pause**, **Forward 10s**, and **Full Screen** (landscape immersive playback with auto-hiding HUD).
- **Player `More (⋮)` Graphic Equalizer:** Open the full 9-preset + 10-band **Graphic equalizer** BottomSheet directly from the Player, synced live with Settings and hardware DSP.

### Refined Entry Experience & Visual Polish (New in v1.0.2)
- **Library Enhancements:** Defaults to the **Music** filter tab and displays 10 curated bilingual musical greetings from [`fluxtv_10welcome.md`](./fluxtv_10welcome.md), randomized on every app launch and automatically rotated every 4 hours.
- **5.0s Kinetic Aura Splash & White-Background Launcher Icon:** Smooth 5-second choreographed splash with compact copyright typography and a crisp white-background Adaptive App Icon (`#FFFFFF`).

---

## Core Features (v1.0.0 – v1.0.1)

### Real Device Media Scanning & Local Playback
- **Scoped Storage `MediaStore` Scanner (`LocalMediaRepository`):** Automatically scans real Audio (`FLAC`, `WAV`, `MP3`, `M4A`, `OPUS`, `OGG`, ...) and Video (`MP4`, `MKV`, `WEBM`, `MOV`, ...) files across Internal Storage & SD Cards on Android 10–16, including Android 14+ partial video access (`READ_MEDIA_VISUAL_USER_SELECTED`).
- **Real Audio & Video Engine (`FluxMediaPlayerController`):** Direct `content://` playback via `MediaPlayer`, 16:9 hardware video rendering via `TextureView` (with clean Compose rounded clipping & BottomSheet layering), seamless `Audio | Video` surface detachment, live waveform seeking, hardware `Equalizer` & `BassBoost`, and real `Sleep Timer` 15s volume fade-out.
- **Per-Track Cover Art & Per-Video Thumbnails (`LocalMediaArtworkLoader`):** LRU-cached offline extraction of embedded audio cover art (ID3/FLAC/MP4) and video frame thumbnails displayed directly on the **Spinning CD**, **Mini-Player**, **Library**, **Folders**, **Playlists**, and **Playing Queue**, with dynamic WCAG AA Aura Ambient color extraction and clean fallback to FluxTV's default Aura CD when artwork is absent.

### Zero-Network Privacy by Architecture
- **No network or ad permissions:** `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `RECORD_AUDIO`, and `AD_ID` are strictly forbidden.
- **Automated CI Guardrail:** The custom Gradle task `:app:verifyPrivacyManifest` inspects the merged `AndroidManifest.xml` on every build and fails immediately if any forbidden permission is introduced.

### Unified Library, Folders & Playlists
- **Library:** Minimalist OLED entry screen with centered transparent Aura logo, calm greeting (`displayGreeting`), centered `All / Music / Video` filter pills, borderless Settings trigger, and a Floating Aura Mini-Player.
- **Folders:** Folder-first browsing with full `FolderDetailOverlay` view, relative paths, file counts, empty-folder illustration, and instant playback.
- **Playlists (Offline Persistent):**
  - Create custom playlists via `CreatePlaylistBottomSheet` with local JSON persistence (`PlaylistLocalStore`).
  - **Add new track:** Full-screen alphabetical (A → Z) track picker across all media, automatically excluding tracks already in the playlist, with real-time title search and `EMPTY_SEARCH` / `SUCCESS` states.
  - **Swipe-to-Remove:** Smooth horizontal swipe left reveals a `72dp` icon-only coral Delete action.
  - **Auto-managed `Favorite` Playlist:** Tapping the heart icon on the Player automatically adds/removes the current track from the `Favorite` playlist with full two-way sync.

### Studio-Grade Now Playing Experience
- **Adaptive Aura Ambient Background:** Clamps artwork HSL saturation (≤ 65%) and lightness (18%–35%) to guarantee WCAG AA (≥ 4.5:1) legibility for white typography.
- **Audio & Video Unified Surface:** 60fps Spinning CD with 360° rounded-cap visualizer for audio, plus seamless `Audio | Video` pill switching for video files.
- **Centered Synced Lyrics:** Clean centered lyric zone below the visualizer with active line emphasis and `24dp` vertical breathing room.
- **Tactile Waveform & 5-Control Transport:** Rounded-cap interactive waveform scrubber with top-left elapsed time and top-right total duration, `Repeat All → Repeat One → Shuffle` cycle toggle, Skip Prev/Next, Play/Pause, and a **Playing Queue BottomSheet** scoped to the active Folder, Playlist, or Library.
- **Overflow `More (⋮)` Menu:** Quick access to **Add to playlist** and **Sleep Timer** BottomSheets directly from the Player AppBar.

### Headphones, Audio Effects & Settings
- **Sleep Timer (1–90 mins):** Toggle + slim `AuraSlider` with gentle 15s fade-out hint, synced between Settings and Player.
- **Headphones & Audio Effects:**
  - **Sound Effects BottomSheet** with 5 selectable radio cards (*System Spatial Audio*, *Sound Spaces / Convolution Reverb*, *Headphone Crossfeed*, *3D Virtualizer / Stereo Widening*, *Original*).
  - **Bass Boost** & **ReplayGain Normalization**.
  - **10-Band Graphic Equalizer:** 3×3 illustrated preset grid (*Custom, Rock, Jazz, Pop, Classical, Hip Hop, Blues, Electronic, Metal*) paired with 10 vertical bands (`100% / 50% / 0 / -50% / -100%`).
- **Filter Audio Files:** Hide small files by size (`0KB – 2MB`) and short clips by length (`0 sec – 5 mins`).
- **3.0s Kinetic Aura Splash Screen:** Seamless OLED transition from Android 12+ system splash into the main shell.

---

## Aura Flow Design System

FluxTV maintains a 1:1 synchronized design system across Android Compose and a standalone offline web specification:

- **Interactive Web Spec:** Open [`DesignSystem.html`](./DesignSystem.html) locally in any browser (zero CDN dependencies, bilingual EN/VI) to test WCAG AA color clamping, 36 dual-style icons (`Line 2px` & `Solid`), 6 OLED illustrations, interactive components, and 3 Android screen prototypes.
- **Architecture & Technical Docs:**
  - [`Fluxtv_Product&ArchitectureSpecification.md`](./Fluxtv_Product&ArchitectureSpecification.md) — Product vision & architecture specification
  - [`FluxTV_TechnicalDesignDoc.md`](./FluxTV_TechnicalDesignDoc.md) — Detailed technical design document (Scoped Storage, Media3 DSP, Glance Widgets, CI Guardrails)

### `:core:designsystem` Component Catalog
| File | Key Components / Tokens |
| :--- | :--- |
| `theme/AuraFlowTokens.kt` | OLED surfaces, Full Aura brand gradient (`#0863F2` → `#1FA0EF` → `#7D0FF0`), radii, canonical spacing (`AppBarContentSpacing = 40dp`, `SectionTitleSpacing = 24dp`, `PlayerInfoToCdSpacing = 32dp`) |
| `theme/AuraColorClamper.kt` | HSL saturation/lightness clamping engine enforcing WCAG AA ≥ 4.5:1 |
| `icon/FluxIcons.kt` | 41 dual-style vector icons (`LINE` 2dp round/round & `SOLID`) including Video PiP, Rewind/Forward 10s, Full Screen |
| `illustration/AuraIllustrations.kt` | 6 OLED Canvas illustrations (`Empty Search`, `Folder Empty`, `Playlists Empty`, `File Error`, `Save Confirm`, `Success`) |
| `component/AuraSurfaces.kt` | `AuraAmbientBackground`, `AuraGlassCard`, `AuraFilterPill`, `AuraFormatBadge`, `AudioVideoModeToggle`, `AuraSlider`, `AuraToggleSwitch`, `AuraRadioOptionCard` |
| `component/AuraControls.kt` | `AuraSectionHeader`, `AuraSearchField`, `AuraBottomSheet`, `AuraMoreMenu`, `AuraMoreMenuItem`, `AuraSwipeRevealDeleteRow` |
| `component/AuraGraphicEqualizer.kt` | `EqPresetGrid` (3×3 illustrated presets) & `TenBandGraphicEqualizer` |
| `component/AuraPlayerVisuals.kt` | `SpinningCdWithVisualizer`, `RoundedWaveformScrubber`, `FloatingAuraMiniPlayer` |
| `component/AuraSplashScreen.kt` | 5.0s kinetic Full Aura splash screen with compact copyright footer |

---

## Project Structure

```text
FluxTV/
├── app/                                       # Android application module & navigation shell
│   └── src/main/java/com/vutx/fluxtv/
│       ├── MainActivity.kt                    # Edge-to-edge OLED entry activity + Android PiP support
│       ├── data/LocalMediaRepository.kt       # Scoped Storage MediaStore Audio & Video scanner
│       ├── data/LocalMediaArtworkLoader.kt    # LRU-cached per-track cover art & video thumbnail loader
│       ├── data/FluxLocalStateStore.kt        # Offline persistence for Settings, playback session & greeting rotation
│       ├── data/PlaylistLocalStore.kt         # Offline SharedPreferences JSON persistence
│       ├── player/FluxMediaPlayerController.kt# Real local Audio/Video MediaPlayer + TextureView + DSP
│       ├── player/FluxPlaybackServiceManager.kt# Process-wide playback hub & MediaSession controller
│       ├── player/FluxPlaybackService.kt      # Foreground Media Service (Status Bar & Lock Screen)
│       ├── widget/FluxWidgetProviders.kt      # 4x1 Compact & 4x2 Expanded Home Screen Widgets
│       └── ui/FluxAppShell.kt                 # Library, Folders, Playlists, Player, Full-Screen Video, Settings, Audio Effects
├── core/
│   ├── model/                                 # Pure Kotlin domain models (MediaItem, FolderNode, PlaylistItem, DSP, PlaybackOrderMode)
│   └── designsystem/                          # Reusable Aura Flow Compose Design System
├── Logo/                                      # Official FluxTV & Vutx vector SVGs & adaptive assets
├── DesignSystem.html                          # Offline interactive Design System showcase (EN / VI)
├── FluxTV_TechnicalDesignDoc.md               # Technical Design Document
└── Fluxtv_Product&ArchitectureSpecification.md
```

---

## Building Locally

### Requirements
- **Android Studio** (JDK 17+ / JBR bundled)
- **Android SDK** with `compileSdk 37.1` (targetSdk `36`, minSdk `29`)

### Build & Verify Commands
```bash
# Build debug APK
./gradlew :app:assembleDebug

# Verify Zero-Network Privacy Guardrail
./gradlew :app:verifyPrivacyManifest

# Build release APK (R8 minification & resource shrinking enabled)
./gradlew :app:assembleRelease
```

---

## Author

<p align="left">
  <img src="./Logo/Vutx_Logo.svg" alt="Tô Vũ Logo" width="40" align="left" style="margin-right:12px;" />
  <strong>Developed by Tô Vũ</strong><br />
  © 2026 Tô Vũ. All rights reserved.
</p>
