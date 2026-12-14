# Streamix - Android TV & Streaming Application

Streamix is a complete, polished, production-grade Android TV and streaming application built for browsing movies and TV shows, managing local profiles, and playing video content with Media3 ExoPlayer.

---

## Key Features & Native Playback Compliance

1. **Native Playback (Media3 ExoPlayer)**:
   - Uses `https://samplelib.com/mp4/sample-30s.mp4` as the default reference media source for testing native video playback.
   - Implements a native Android media player (`ExoPlayer`) that retrieves and plays actual MP4 video directly from the provided URL.
   - **Zero WebViews** used anywhere in the application.
   - Includes playback controls, timeline scrubbing/seeking, fullscreen, resume playback persistence (via Room database), and audio track/subtitle selection.

2. **Animated Cinematic Splash & Branding**:
   - Original 3D purple Play icon logo with orbital ring and tagline *"Your World of Entertainment"*.
   - Immersive 10-foot TV dark mode UI.

3. **Local Profile Management**:
   - Local profile creation without requiring external authentication accounts.
   - Profile selection screen displayed on launch.
   - Separate watchlists, viewing history, and preferences for each profile.

4. **TMDB API Integration**:
   - Fully integrated with real TMDB API endpoints (Trending, Popular, Top Rated, Search, Details, Credits, Similar) using Retrofit and OkHttp with secure `BuildConfig` credentials.

5. **Android TV Experience**:
   - Optimized for D-pad navigation and remote control focus states (`TvFocusHelper`).
   - 16:9 landscape layouts and TV-friendly typography.
   - Strictly enforced cinematic dark mode.

---

## Technology Stack & Dependencies

- **Language**: Java 17
- **UI Toolkit**: Android Views, ConstraintLayout, RecyclerView, Material Components, Leanback support
- **Media Playback**: `androidx.media3:media3-exoplayer:1.4.1`, `androidx.media3:media3-ui:1.4.1`
- **Networking & API**: Retrofit 2, OkHttp, Gson
- **Database & Persistence**: Android Room Database (`2.6.1`)
- **Image Loading**: Glide (`4.16.0`)

---

## Build & Installation Instructions

1. Clone or open the project in Android Studio.
2. Synchronize Gradle files (**File > Sync Project with Gradle Files**).
3. Connect an Android TV emulator (`emulator-5554`) or physical device.
4. Build and run the app:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```
