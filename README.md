# Streamix - Android TV & Streaming Application

Streamix is a complete, polished, production-grade Android TV and streaming application built for browsing movies and TV shows, managing local profiles, and playing video content with Media3 ExoPlayer.

---

## Key Features

1. **Animated Cinematic Splash & Branding**:
   - Original 3D purple Play icon logo with orbital ring and tagline *"Your World of Entertainment"*.
   - Immersive 10-foot TV dark mode UI.

2. **Local Profile Management**:
   - Local profile creation without requiring external authentication accounts.
   - Profile selection screen displayed on launch.
   - Separate watchlists, viewing history, and preferences for each profile.

3. **TMDB Integration Architecture**:
   - Ready for TMDB API integration to retrieve movie/TV metadata, posters, backdrops, ratings, release dates, cast, genres, seasons, and episodes.
   - Includes robust offline fallback mock catalog ensuring the application works completely out of the box without requiring end users to enter an API key.

4. **Comprehensive Android TV Home & Discovery**:
   - Featured banner, Continue Watching, Trending Today/This Week, Latest Movies, Popular Movies, Popular TV Shows, Ongoing Shows, Airing Today, Upcoming Movies, Top Rated, Genres, Recommendations, and My List.
   - Search with recent query chips and live filtering.
   - Detailed Movie and TV Show info screens with synopsis, cast carousels, season/episode pickers, and watchlist toggles.

5. **Native Video Playback (Media3 ExoPlayer)**:
   - Native ExoPlayer implementation using `https://samplelib.com/mp4/sample-30s.mp4` as the default reference media source for testing native playback.
   - Full playback controls: play/pause, 10-second skip, seek bar, duration counters, audio track selection, subtitle toggles, speed controls, and quality switching.
   - No WebViews used anywhere in the application.

6. **Android TV Experience**:
   - Optimized for D-pad navigation and remote control focus states (`TvFocusHelper`).
   - 16:9 landscape layouts and TV-friendly typography.
   - Strictly enforced cinematic dark mode.

---

## Technology Stack & Dependencies

- **Language**: Java 17
- **UI Toolkit**: Android Views, ConstraintLayout, RecyclerView, Material Components, Leanback support
- **Media Playback**: `androidx.media3:media3-exoplayer:1.4.1`, `androidx.media3:media3-ui:1.4.1`
- **Image Loading**: Glide (`4.16.0`)
- **Architecture**: Repository pattern (`StreamixRepository`), Local data source (`StreamixDataSource`)

---

## Prerequisites & Setup Instructions

1. **Android Studio**: Ladybug / Koala or newer with Android SDK 34+.
2. **Java Development Kit (JDK)**: JDK 17.
3. **Android TV Emulator / Device**:
   - Create an Android TV Virtual Device (API 26+) in Android Studio Device Manager.

---

## TMDB API Key Configuration Instructions for Developers

To connect Streamix to a live TMDB backend:
1. Obtain an API key from [The Movie Database (TMDB)](https://www.themoviedb.org/).
2. In your project, navigate to `StreamixRepository.java` or `StreamixDataSource.java`.
3. Provide your TMDB API key in the constant field:
   ```java
   private static final String TMDB_API_KEY = "YOUR_TMDB_API_KEY_HERE";
   ```
4. The application includes a built-in offline mock data source so that developers and reviewers can run and test the complete app instantly without configuring an API key.

---

## Build & Installation Instructions

1. Clone or open the project in Android Studio.
2. Synchronize Gradle files (**File > Sync Project with Gradle Files**).
3. Connect an Android TV emulator (`emulator-5554`) or physical Android TV device.
4. Build and run the app:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

---

## Known Limitations & Unverified Features

- **Live Remote TMDB Sync**: When operating without a live TMDB API key, the app relies on the bundled high-fidelity cinematic catalog (Dune, Interstellar, Batman, Inception, Arcane, The Last of Us, Stranger Things, etc.).
- **Google Cast**: Cast receiver discovery simulates search feedback toast messages as physical Cast hardware is not present in standard emulators.
