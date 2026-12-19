# SimpleTune Release Notes

## [v0.2.2.4] - 2026-12-19

### ✨ UI & Media Improvements
* **Apple-Style Toggle Switch**: Replaced Material 3 switches across settings and dialogs with a custom `AppleSwitch` featuring instant press stretch, 1:1 horizontal drag with spring momentum projection, haptic feedback, RTL support, and `MaterialTheme` colors; fixed switch state and null-safety bugs in `CreatePlaylistDialog` and `LocalPlayerSettings`.
* **High-Resolution Artist Banners**: Preferred `musicVisualHeaderRenderer.thumbnail` over the smaller avatar, selected highest-resolution thumbnails by pixel area, fixed `String.resize` for `lh*.googleusercontent.com`, `yt3.googleusercontent.com`, and `yt3.ggpht.com` URLs, and updated `ArtistScreen` and `ArtistsDao` to render full-bleed `1600×1200` `ContentScale.Crop` banners without pre-cropping cached entries.

### ⏱️ Sleep Timer (#28)
* **Playback Screen Access & Live Indicator**: Added a sleep timer button directly on the player screen (tap to configure, long-press to turn off when active) along with a clickable live countdown / `End of song` badge in the timestamp row.
* **Presets, Custom Input & Turn Off**: Added `15m`, `30m`, `45m`, and `60m` quick-select chips alongside the duration slider, fixed custom numeric minute input so typed values apply immediately on `OK`, and added a `Turn off` button inside the dialog.
* **Accurate Background Countdown**: Updated `SleepTimer` to track monotonic `SystemClock.elapsedRealtime()` and handle unset/edge track durations safely.

### 🎶 Auto-Made Playlists & Podcasts (#5)
* **Fixed Auto-Made Playlists Loading**: Restored loading for **Liked songs** (`LM`), **Episodes for later** (`SE`), and **New Podcast Episodes** by removing the `playlistSetVideoId` requirement on non-editable playlists and adding `MusicMultiRowListItemRenderer` podcast episode parsing.
* **Resilient InnerTube Parsing & Retry UI**: Made optional playlist header/shelf fields nullable-safe to prevent `MissingFieldException`, supported both `musicPlaylistShelfRenderer` and `musicShelfRenderer` layouts/continuations, fixed null `playEndpoint` crashes on Play/Shuffle, and added empty-playlist and error/retry states to `OnlinePlaylistScreen`.

### 📝 Documentation
* **README Cleanup**: Removed the outdated scrobbling FAQ entry from `README.md`.

### 📦 Downloads & Version Info
* **Universal APK**: `SimpleTune-0.2.2.4-universal-release.apk`
* **Version Code**: `8`
* **Version Name**: `0.2.2.4`

---

## [v0.2.2.3] - 2026-09-01

### 🎧 Playback & Streaming Fixes
* **Resolved 403 Forbidden Errors**: Fixed streaming issues where songs stopped playing after 30 seconds due to YouTube bot detection and SABR stream cutoffs.
* **Direct Audio Stream Extraction**: Integrated `NewPipeExtractor` direct audio resolver to ensure smooth, unthrottled playback.
* **Client User-Agent & Header Alignment**: Configured custom OkHttpClient for ExoPlayer with authentic client headers (`iOS`, `Android`, `Android VR`, `VisionOS`) and appropriate `Referer`/`Origin` headers for `googlevideo.com` streams.
* **Smart Stream Refresh on Error**: Automatic retry and cache invalidation on HTTP 403, 2000, and 2004 stream errors to reload fresh URLs seamlessly without crashing or stalling.
* **Resilient Stream Expiration**: Added safe fallback expiration default (14400s) when YouTube streaming data omits the expire time.

### 🛠️ Dependencies & Build Improvements
* **NewPipeExtractor v0.26.5**: Upgraded from `v0.24.5` to `v0.26.5` with updated YouTube extraction logic.
* **Android SDK 36 Support**: Bumped `compileSdk` and `targetSdk` to API 36 (Android 15+).
* **R8 & ProGuard Optimization**: Added rules for Rhino JavaScript engine and excluded conflicting `ScriptEngineFactory` meta services to prevent build/runtime warnings.
* **Added Android InnerTube Client**: Added dedicated `ANDROID` client definition (`19.29.35`) alongside existing clients for improved fallback coverage.

### 📦 Downloads & Version Info
* **Universal APK**: `SimpleTune-0.2.2.3-universal-release.apk`
* **Version Code**: `7`
* **Version Name**: `0.2.2.3`

---

## [v0.2.2.2] - 2026-08-31

### 🔍 Search Fixes & Enhancements
* **Complete Search Results Restored**: Fixed an issue where searches would only show a single top card result instead of the complete list of matching songs, albums, and artists.
* **YouTube `itemSectionRenderer` Support**: Added parsing support for YouTube Music's individual item section renderers, ensuring all 20+ search result items are extracted and displayed.
* **Search Query Spaces (`+` Bug)**: Fixed the bug where multi-word search queries had spaces converted to `+` symbols causing endless loading.
* **Search Deserialization Safety**: Fixed "No network connection" errors caused by `kotlinx.serialization.MissingFieldException` when YouTube omits optional header, thumbnail, or navigation fields.
* **Retry & Error States**: Added user-friendly retry buttons and loading indicators for search summaries.

### 🎵 Playback & Audio Focus Stability
* **Audio Focus Crash Resolved**: Fixed app crashes occurring when another app took audio focus (e.g. phone calls, notifications, or other media players).
* **Safe Foreground Service Lifecycle**: Wrapped foreground service stops in safe detachment calls (`STOP_FOREGROUND_DETACH` / `STOP_FOREGROUND_REMOVE`).
* **Foreground Service Exception Guards**: Added protection against `ForegroundServiceStartNotAllowedException` on newer Android OS versions.
* **Broadcast Intent Safety**: Protected audio session broadcast intents from security exceptions.
* **Timeline Bounds Checks**: Added checks to prevent IndexOutOfBounds exceptions during media transitions.

### 📦 Downloads & Version Info
* **Universal APK**: `SimpleTune-0.2.2.2-universal-release.apk`
* **Version Code**: `6`
* **Version Name**: `0.2.2.2`
