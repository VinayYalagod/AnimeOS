# AnimeOS for Android TV / Google TV

A native Android TV launcher-style ambient home screen prototype built with Kotlin + Jetpack Compose.

## Included
- 20 anime-series themed collection entries (original gradient artwork placeholders; no copyrighted show artwork bundled).
- Automatic atmosphere selection by local time: morning, afternoon, evening, night.
- Manual next-wallpaper and auto on/off controls.
- Current temperature and simple conditions using the free Open-Meteo geocoding + forecast APIs.
- City setting (defaults to Bengaluru).
- Android TV / Google TV launcher categories, including a HOME intent filter on compatible devices.
- Landscape, full-screen presentation and remote-friendly focusable controls.

## Open and build
1. Install Android Studio (Koala or newer) with Android SDK 35.
2. Open this folder as a project.
3. Let Gradle sync.
4. Select an Android TV / Google TV emulator or connected TV.
5. Run the `app` configuration.

To create an APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Make it your default TV home screen
The HOME intent filter allows compatible Android TV devices to list AnimeOS as a Home app. Install the APK, press Home, and choose AnimeOS / Always if the system offers the chooser. Some Google TV manufacturers restrict third-party home replacement; on those devices it can run as a normal TV app but cannot override the system launcher.

## Adding real wallpaper images
This starter uses original gradient placeholders so it does not redistribute copyrighted anime artwork. Replace each `AnimeWallpaper` entry's `colors` and `imageUrl` with artwork you own, have licensed, or have permission to use. For a production version, add an image-loading layer (for example Coil) and a wallpaper manager screen that stores image URLs or locally imported files. The series names are labels only; no official anime art or logos are included.

## Notes
- Weather needs internet access. The app requests no location permission; it looks up the city entered in Settings.
- Time changes use the TV's local system clock.
- This is a source project, not a prebuilt APK. Build the APK in Android Studio.
