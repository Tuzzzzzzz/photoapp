# AGENTS.md

## Project overview

`photoapp` is a single-module, local-first Android application for importing photos, organizing them into albums, adding per-album captions, choosing an album cover, viewing zoomable images, and sharing an image with its caption. There is no backend or remote synchronization code.

The application ID, Kotlin namespace, and root package are all `com.example.photoapp`. The user-facing name is `Photoapp`; the current version is `versionCode = 1`, `versionName = "1.0"`.

The only application module is `:app`, included from `settings.gradle.kts`. All application code is Kotlin and the UI is Jetpack Compose.

## Technology and build configuration

- Android Gradle Plugin `9.4.1`, Gradle wrapper `9.6.0`, and the Foojay toolchain resolver `1.0.0`.
- Kotlin Compose compiler plugin `2.4.10`; KSP plugin `2.3.10` for Room annotation processing.
- `compileSdk = 37`, `targetSdk = 37`, and `minSdk = 24` (Android 7.0).
- Java source and target compatibility are both Java 11. The Gradle daemon toolchain is Java 25, configured in `gradle/gradle-daemon-jvm.properties`; the IDE project also names JBR 25.
- UI: Jetpack Compose with BOM `2026.02.01`, Material 3, Material icons, and Navigation Compose `2.10.2`.
- Architecture: AndroidX `ViewModel`, coroutines, `Flow`/`StateFlow`, and lifecycle-aware Compose collection.
- Persistence: Room 3 `3.0.3` for structured data and Preferences DataStore `1.1.1` for settings.
- Images: Coil 3 `3.6.3`; full-screen zooming uses Telephoto `0.19.0`. The project also declares `net.engawapg.lib:zoomable:2.16.0`.
- Dependency repositories are declared centrally in `settings.gradle.kts`; project-level repository declarations are rejected with `FAIL_ON_PROJECT_REPOS`.
- `gradle.properties` enables Gradle configuration caching, sets a 2 GiB daemon heap and UTF-8 encoding, and selects the official Kotlin code style.

Many dependency versions live in `gradle/libs.versions.toml`, but several dependencies and versions are declared directly in `app/build.gradle.kts`, including the Room compiler, Coil, DataStore, Telephoto, and zoomable libraries. Follow the existing location when changing a dependency rather than silently creating a second source of truth.

## Repository map

```text
settings.gradle.kts                    Module inclusion, repositories, toolchain resolver
build.gradle.kts                       Root plugin declarations
app/build.gradle.kts                   Android, Compose, KSP, SDK, build types, dependencies
gradle/libs.versions.toml              Version catalog
gradle/wrapper/gradle-wrapper.properties Gradle 9.6.0 distribution and checksum
gradle/gradle-daemon-jvm.properties    Java 25 daemon toolchain
app/src/main/AndroidManifest.xml       Application, launcher activity, locale service, FileProvider
app/src/main/java/com/example/photoapp/
  MainActivity.kt                      Single activity, theme setup, bottom navigation, routes, VM creation
  PhotoApp.kt                          Lazy Room database and repository ownership
  model/                               Room database, entities, DAOs, relation types, repositories
    PhotoDatabase.kt
    photo/                             Photo entity, DAO, file-aware repository
    album/                             Album entity, cover relation, DAO, repository
    albumitem/                         Album/photo join entity, DAO, repository
  vm/                                  ViewModels and manual ViewModel factory functions
  settings/                            Preferences DataStore and locale application
  service/                             Ambient light sensor service
  ui/allphoto/                         Photo grid, import/delete flow, full-screen pager/viewer
  ui/album/                            Album list/detail, edit dialogs, picker, rows, sharing
  ui/settings/                         Theme and language controls
  ui/theme/                            Material color schemes and theme selection
  ui/common/                           Shared Compose helpers
app/src/main/res/
  values/strings.xml                   Default Russian strings
  values-en/strings.xml                English strings
  xml/file_paths.xml                   FileProvider exposure of internal photos
  xml/backup_rules.xml                 Pre-Android-12 backup rules
  xml/data_extraction_rules.xml        Android 12+ backup rules
  ...                                  Launcher assets, colors, and AppCompat theme
app/src/main/keepRules/rules.keep      Project-specific R8 keep rules
app/src/test/                          Host-side JUnit 4 tests
app/src/androidTest/                   Device/emulator instrumentation tests
```

Do not edit generated Room/KSP sources or other files under `app/build/`; regenerate them through Gradle.

## Runtime architecture

### Entry point and navigation

`PhotoApp` is the `Application` class registered in the manifest. It lazily creates the `photo.db` Room database and the photo, album, and album-item repositories. Dependency injection is manual; there is no Hilt, Dagger, or service locator framework.

`MainActivity` is the only activity. It extends `AppCompatActivity`, enables edge-to-edge display, reads the theme from `SettingsRepository`, and installs `PhotoappTheme`. `MainScreen` owns the navigation controller and creates view models with factory functions from `vm/`.

Navigation Compose routes are:

- `albums`: the start destination and album list.
- `photos`: the all-photo grid and system photo picker.
- `settings`: theme and language controls.
- `albums/{albumId}`: album detail, with a required `Long` navigation argument.

The bottom bar switches among the first three top-level destinations and uses state-saving, single-top navigation.

### Data flow and persistence

DAOs expose Room `Flow`s. ViewModels convert them to `StateFlow` with `SharingStarted.WhileSubscribed(5_000)` and initial empty/null values. Composables collect these using `collectAsStateWithLifecycle()`. Writes are launched in `viewModelScope`; photo import explicitly uses `Dispatchers.IO`, and file operations in `PhotoRepository` also use the IO dispatcher.

The Room schema is version 1 with `exportSchema = false` and contains:

- `photos`: auto-generated ID, absolute internal file path, and timestamp.
- `albums`: auto-generated ID, name, description, timestamp, and `mainPhotoId` for the cover.
- `album_items`: composite `(albumId, photoId)` key, caption, and timestamp. Foreign keys to albums and photos cascade on deletion, with indexes on both IDs.

`AlbumWithMainPhoto` and `AlbumItemWithPhoto` are Room relation projections, not database entities. `Album.mainPhotoId` is not itself declared as a foreign key: new albums use `0L`, and the detail UI uses `-1L` when toggling a cover off. Do not assume the database enforces or clears this reference. Album-item join rows, by contrast, have cascading foreign keys.

There are no migrations or destructive-migration fallback. Any schema change must deliberately update the database version and provide appropriate migration/schema handling; otherwise existing installs can fail to open the upgraded database.

### Photo lifecycle, albums, and sharing

`AllPhotoScreen` uses `ActivityResultContracts.PickMultipleVisualMedia`, limited to 100 selected images. `PhotoRepository` copies each selected URI into `filesDir/photos/` under a UUID filename, deriving its extension from the content MIME type, and stores the resulting absolute path in Room. These are app-owned copies, not persistent references to the original media-store items.

Deleting from the all-photo screen removes the database photo and its internal file; join rows cascade. Removing from an album only removes that album-item relationship and leaves the photo available in the all-photo library. Album deletion likewise does not intentionally delete the underlying photo library.

`PhotoViewerDialog` supplies a full-screen horizontal pager and Telephoto zoomable images, with neighboring-image prefetch through Coil. Album detail supports selection from existing photos, per-item descriptions, cover selection, and sharing.

Sharing creates a content URI through the non-exported `FileProvider` with authority `${applicationId}.fileprovider`, then sends `ACTION_SEND` with `FLAG_GRANT_READ_URI_PERMISSION`. `file_paths.xml` exposes only the internal `photos/` directory. Keep provider authority, storage location, and path XML consistent when changing sharing or import behavior.

### Theme and localization

Theme and language preferences use the Preferences DataStore named `settings`. Theme choices are system, light, dark, and ambient-light-based; the ambient mode switches to dark below 20 lux and otherwise uses light. Dynamic Material color is used on Android 12/API 31 and later. Locales are applied through `AppCompatDelegate.setApplicationLocales`, with automatic locale storage enabled by the manifest service metadata.

Russian is the default resource language in `res/values/strings.xml`; English is in `res/values-en/strings.xml`. Consequently Russian is also the fallback for unsupported locales. The settings UI offers system, Russian, and English. Add or update user-facing strings in both existing string files, preserve formatting arguments such as `%1$s`, and use `stringResource` rather than hard-coded UI text.

## Build, run, and static checks

Use the checked-in Gradle wrapper from the repository root. An Android SDK with platform 37 must be available; `local.properties` supplies a machine-local SDK path and is intentionally ignored by Git. Gradle may download its configured Java 25 daemon toolchain and dependencies, so initial setup can require network access.

```bash
# Compile and package a debug APK
./gradlew :app:assembleDebug

# Run host-side unit tests for all variants
./gradlew :app:test

# Run only debug host-side unit tests
./gradlew :app:testDebugUnitTest

# Run Android lint for the debug variant
./gradlew :app:lintDebug

# Install on the connected device/emulator selected by adb
./gradlew :app:installDebug

# Run instrumentation tests on a connected device/emulator
./gradlew :app:connectedDebugAndroidTest
```

The debug APK is produced under `app/build/outputs/apk/debug/`. In Android Studio, use the existing Gradle-linked `app` configuration to run on an API 24+ target. Instrumentation and installation require a running emulator or an attached device with USB debugging; host-side unit tests do not.

There is no project-specific formatting, Detekt, or ktlint command. Kotlin official style and Android lint are the configured conventions/checks.

## Testing strategy and current coverage

- Host tests use JUnit 4 (`junit:junit:4.13.2`) under `app/src/test/java`.
- Instrumentation uses `AndroidJUnitRunner`, AndroidX Test Ext JUnit, Espresso, and Compose UI Test JUnit4 under `app/src/androidTest/java`.
- Compose test manifest support and Compose tooling are debug-only dependencies.
- The current local test is only the generated arithmetic example. The current instrumented test only checks the application package name. There are no substantive repository, Room migration, ViewModel, or Compose UI tests yet, and no test fixtures/fakes are already established.
- Add host tests for logic that does not require Android runtime behavior; use instrumentation for Room, Android context/file/provider behavior, and Compose UI. Do not describe the existing template tests as feature coverage.

No CI workflow or automated test gate is present in the repository.

## Code organization and style conventions

- Follow Kotlin official style and the surrounding four-space indentation, trailing-comma usage, and Android/Compose naming. Composable functions are PascalCase; packages use the existing lowercase names (`allphoto`, `albumitem`, `vm`). Some existing files use wildcard imports, so match the local file rather than imposing a new formatter globally.
- Keep entities and DAOs in their `model/<feature>/` package, Android/file-aware behavior in repositories, asynchronous state and mutations in view models, and rendering/dialog state in `ui/`.
- Obtain the existing lazy repositories from `PhotoApp` and create view models through the established factory functions. `AlbumDetailViewModel` receives `albumId` through `SavedStateHandle`; preserve that navigation contract.
- Use `Flow` for observable persistence and lifecycle-aware collection in Compose. Keep blocking file work off the main thread and do not swallow coroutine cancellation; `PhotoRepository` explicitly rethrows `CancellationException`.
- Use stable IDs as keys in lazy Compose lists/grids. Existing transient UI state generally uses `rememberSaveable` where restoration is wanted and `remember` for purely local state.
- Keep Material 3 components and existing edge-to-edge/insets handling consistent. Experimental Material APIs are opted into locally with `@OptIn`.
- Changes to schema, routes, authority names, storage paths, preference keys, or resource locales affect behavior beyond a single function; update every corresponding contract listed above.

## Release and deployment

`app/build.gradle.kts` defines the default debug build implicitly and a release build with Android Gradle Plugin optimization enabled for the package scope `androidx.**`, `kotlin.**`, and `kotlinx.**`. Project-specific keep rules are in `app/src/main/keepRules/rules.keep`, not a root-level ProGuard file.

Release artifacts can be requested with the standard tasks:

```bash
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

No release signing configuration, keystore, Play Store publishing setup, Fastlane configuration, deployment script, or CI release pipeline is present. Do not assume these tasks produce a store-ready signed artifact. Version code/name changes are currently manual in `app/build.gradle.kts`.

## Security and user-data considerations

- The manifest declares no storage or Internet permissions. Photo access goes through Android's visual media picker; do not add broad storage permissions for that existing flow.
- Imported images, captions, the Room database, and settings are app-private user data. Internal photo files are shared externally only through the scoped `FileProvider` and a read grant. Do not export the provider or broaden its path configuration unnecessarily.
- `android:allowBackup="true"` is enabled. Both backup rule files remain essentially empty templates, so there is no explicit project-specific inclusion/exclusion policy for photos, the database, or preferences. Treat backup behavior as part of any privacy or storage-format change.
- Photo and album deletion are destructive and have confirmation dialogs. Preserve the distinction between deleting an app-owned photo and merely removing it from one album.
- Release signing secrets are not part of this repository. Keep `local.properties`, keystores, passwords, and other machine/user-specific credentials out of version control.
