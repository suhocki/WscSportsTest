# Match Scores App

A mini "scores" application designed to display match highlights as vertical stories, grouped by league. This project demonstrates modern Android development practices, including Jetpack Compose for UI, Media3 for video playback, and seamless interoperability between Compose and traditional XML layouts.

![Match Scores App Demo](demo.gif)

## 1. Project Title and Overview
The **Match Scores App** provides a streamlined experience for sports fans to catch up on game highlights. It features a league-grouped dashboard and an immersive, TikTok-style video story player for each match.

## 2. Architecture and Design Patterns
The application follows the **MVVM (Model-View-ViewModel)** architectural pattern, ensuring a clean separation of concerns and a reactive UI.

*   **Presentation Layer:**
    *   **Dashboard:** Built with **Jetpack Compose** (`ScoresScreen.kt`), managing UI state via `ScoresViewModel`.
    *   **Player:** Built with **XML** (`PlayerFragment.kt`, `VideoPageFragment.kt`) using `ViewPager2` for vertical swiping.
*   **Domain Layer:** Contains the core business logic and models (`Match.kt`, `MatchPage.kt`). It handles the transformation and filtering of data from the repository.
*   **Data Layer:** Implements the **Repository Pattern** (`WscRepositoryImpl.kt`) to fetch data from a remote API using Retrofit.

## 3. Technical Stack
*   **Language:** Kotlin
*   **UI Frameworks:** 
    *   **Jetpack Compose** (Dashboard/League List)
    *   **XML / ViewBinding** (Video Player)
*   **Networking:** Retrofit 2, OkHttp 4, and Jackson (JSON parsing).
*   **Asynchronous Operations:** Kotlin Coroutines and StateFlow.
*   **Media Handling:** **Media3 (ExoPlayer)** for high-performance video playback.
*   **Image Loading:** Coil (Compose).
*   **Dependency Injection:** **Hilt** for robust DI management.
*   **Navigation:** Android Jetpack Navigation component, facilitating navigation between Compose and XML destinations.

## 4. Data Logic and Processing
The application adheres to strict data processing rules:
*   **Filtering Logic:** Any game entry lacking a `wscGame` property or containing an empty `primeStory.pages` array is automatically filtered out in the repository layer.
*   **Score Extraction:** The "Final Score" displayed on the dashboard and player is dynamically extracted from the **last element** of the `pages` array within `wscGame.primeStory`.

## 5. Interoperability and UI Design
*   **Interoperability:** The root of the application is XML-based. The dashboard is integrated using a `ComposeView` within a Fragment, while the Stories Player remains purely XML-based to satisfy the requirement for cross-technology integration.
*   **Player Design:** Implemented as a **Vertical Player (TikTok / Reels-style)**. Users swipe vertically to move between video clips for a selected match. A progress bar indicator at the top tracks the current clip's playback.

## 6. UX and Performance Optimization
*   **Video Caching:** Implemented using **Media3 `SimpleCache`**. This ensures that video segments are stored locally, reducing bandwidth consumption and significantly decreasing latency when re-watching stories.
*   **Prefetching:** `ViewPager2` is configured with `offscreenPageLimit = 1`, allowing the next video clip to be initialized and buffered while the user is watching the current one.
*   **Lifecycle Awareness:** ExoPlayer instances are carefully managed within Fragment lifecycles to prevent memory leaks and ensure playback pauses/resumes correctly during backgrounding.
*   **Smooth Transitions:** System bar insets are handled to provide a true full-screen immersive experience in the player.

## 7. Assumptions and Constraints
*   **API Structure:** Assumes the presence of `videoUrl` and score data within the `pages` array as defined in the task.
*   **Format Support:** Videos are assumed to be in standard formats supported by Media3 (e.g., MP4/H.264).
*   **Network:** Robust error handling is included for cases where the network is unavailable or the API returns malformed data.

## 8. Setup and Execution
1.  **Minimum SDK:** 24 (Android 7.0)
2.  **Gradle Sync:** Open the project in Android Studio and perform a Gradle sync to resolve dependencies (Retrofit, Hilt, Media3, etc.).
3.  **Build:** 
    ```bash
    ./gradlew assembleDebug
    ```
4.  **Run:** Deploy the `app` module to an emulator or physical device.
