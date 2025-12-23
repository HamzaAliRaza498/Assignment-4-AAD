# Assignment 4 — Product Browser (Hamza Ali Raza)

An Android application developed by **Hamza Ali Raza** that demonstrates core Android development concepts through a simple “product browser” use case: authentication flag + splash routing, REST API integration, offline-first persistence with SQLite, RecyclerView UI, menus/navigation, WebView, and lifecycle/state handling.


This repository is a standard Gradle Android project (`:app` module) built with the Android Gradle Plugin and Kotlin DSL.

## Contents

- [Project highlights](#project-highlights)
- [Screens & user flow](#screens--user-flow)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Build & run](#build--run)
- [Testing](#testing)
- [Key implementation notes](#key-implementation-notes)
- [Troubleshooting](#troubleshooting)
- [License](#license)

## Project highlights

### Functional features

- **Splash entry** that routes users based on a persisted login flag.
- **Login screen** (name input) that stores user state in `SharedPreferences`.
- **Product list** (RecyclerView) fetched from the DummyJSON API.
- **Offline support** by caching products in **SQLite** and loading from the database when network is unavailable.
- **CRUD operations**: add, edit, and delete products locally.
- **Search/filter** for products.
- **Menus**
  - Options menu (global actions like theme/logout/refresh)
  - Context menu (per-item actions on long press)
  - Popup menu (detail actions like share/edit/open web)
- **WebView** screen for in-app browsing.
- **Theme switching** (Light / Dark / Custom) with persistence.
- **Lifecycle/state** handling (rotation-safe state, avoids unnecessary refetches).

### Non-functional highlights

- Clean separation into packages: `activities`, `adapters`, `database`, `models`, `network`, `utils`.
- Uses a **Gradle Version Catalog** (`gradle/libs.versions.toml`) to manage dependencies.

## Screens & user flow

1. **SplashActivity**
   - Applies the saved theme
   - Checks login state
2. **LoginActivity** (first run or after logout)
   - Saves user name + `isLoggedIn` flag
3. **MainActivity**
   - Displays the product list (RecyclerView)
   - Pull-to-refresh
   - Search and menus
4. **ProductDetailActivity**
   - Shows full details
   - Popup menu actions
5. **AddEditProductActivity**
   - Form with input validation
   - Writes to SQLite
6. **WebViewActivity**
   - Loads product content/URL inside the app

Entry point is declared in `app/src/main/AndroidManifest.xml`.

## Tech stack

- **Language**: Java
- **Build**: Gradle (Kotlin DSL)
- **Android**:
  - `minSdk`: 24
  - `targetSdk`: 34
  - `compileSdk`: 34
  - Java compatibility: 11 (`sourceCompatibility`/`targetCompatibility`)
- **Networking**: Retrofit + Gson
- **Image loading**: Glide
- **UI**: AndroidX, Material Components, RecyclerView, SwipeRefreshLayout
- **Persistence**: SQLite (via `SQLiteOpenHelper` + DAO)

> Dependency versions are defined in `gradle/libs.versions.toml`.

## Project structure

Top-level:

- `app/` — Android application module
- `gradle/libs.versions.toml` — dependency versions and aliases
- `build.gradle.kts`, `settings.gradle.kts` — Gradle configuration
- `gradlew`, `gradlew.bat` — Gradle wrapper scripts

Main source set (`app/src/main/java/com/example/assignment4`):

- `activities/`
  - `SplashActivity.java`
  - `LoginActivity.java`
  - `ProductDetailActivity.java`
  - `AddEditProductActivity.java`
  - `WebViewActivity.java`
- `MainActivity.java` — product list screen
- `adapters/`
  - `ProductAdapter.java`
- `database/`
  - `DatabaseHelper.java`
  - `ProductDAO.java`
- `models/`
  - `Product.java`
- `network/`
  - `ApiClient.java`
  - `ApiService.java`
- `utils/`
  - `PreferenceManager.java`
  - `ThemeManager.java`

Tests:

- Unit tests: `app/src/test/java/com/example/assignment4/ProductBrowserUnitTest.java`
- Instrumented tests: `app/src/androidTest/java/com/example/assignment4/ProductBrowserInstrumentedTest.java`

## Build & run

### Prerequisites

- **Android Studio** (recommended)
- **JDK 11+** (Android Studio’s embedded JDK is fine)
- Android SDK with API 24+ available
- Internet access (first sync + initial API fetch)

### Recommended: build/run in Android Studio

1. Open Android Studio.
2. **Open** this repository folder (`assignment4`).
3. Wait for **Gradle Sync** to finish.
4. Build: **Build → Make Project**.
5. Run: select an emulator or device and press **Run**.

### Command line build (optional)

This repo includes the Gradle wrapper. On some Windows/JDK setups, CLI builds may behave differently than Android Studio due to environment configuration.

If you want to try it anyway:

- `gradlew.bat assembleDebug`
- `gradlew.bat test`

## Testing

### Unit tests (local JVM)

Run from Android Studio:
- Right-click `ProductBrowserUnitTest.java` → **Run**

Or (optional) command-line:
- `gradlew.bat test`

Report (when run):
- `app/build/reports/tests/testDebugUnitTest/index.html`

### Instrumented tests (device/emulator)

Run from Android Studio:
- Right-click `ProductBrowserInstrumentedTest.java` → **Run**

Or (optional) command-line:
- `gradlew.bat connectedAndroidTest`

Report (when run):
- `app/build/reports/androidTests/connected/index.html`

### Manual test checklist (high-value scenarios)

- Splash → Login routing works as expected on first run
- Login validation (empty / < 3 chars)
- Products load from API and render in RecyclerView
- Offline mode loads cached products from SQLite
- Add/Edit/Delete product updates the list and persists
- Search filters results
- Context menu actions work on long-press
- Popup menu actions work on details screen
- WebView loads correctly
- Rotation does not crash and state remains consistent
- Theme switch persists after restart

## Key implementation notes

- **API**: DummyJSON Products endpoint (see `ApiService.java`).
- **Persistence**: `DatabaseHelper` defines schema; `ProductDAO` wraps CRUD and search.
- **Theme persistence**: `ThemeManager` + `PreferenceManager` store and apply the selected theme.

## Troubleshooting

### “Cannot resolve symbol R” / resources not generated

- In Android Studio: **Build → Clean Project**, then **Build → Rebuild Project**.
- If still broken: **File → Invalidate Caches / Restart**.

### Gradle sync fails / dependency resolution issues

- Ensure internet is available.
- Try **File → Sync Project with Gradle Files**.
- Verify Android SDK + build tools are installed via **Tools → SDK Manager**.

### API fetch fails / no products displayed

- Confirm the API is reachable: https://dummyjson.com/products
- Check Logcat for Retrofit errors.
- Pull-to-refresh in the product list.

## License

This project is provided for academic use as part of an assignment. If you need a specific license added (MIT/Apache-2.0), add a `LICENSE` file before publishing publicly.
