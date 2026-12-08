# Native Android Stopwatch

A simple, polished offline stopwatch built with **Kotlin** and **Jetpack Compose**. Timing uses a monotonic clock (`SystemClock.elapsedRealtime`), so accuracy does not depend on UI refresh rate and remains correct when the app is backgrounded or the screen is locked.

**Builds are intended to run entirely in AWS CodeBuild** — no local Android SDK or Android Studio is required.

## Features

- Start / Pause / Resume / Reset
- Lap recording (newest first)
- Millisecond display (`MM:SS.mmm`, or `HH:MM:SS.mmm` after 1 hour)

# Origami

Origami is a native Android walking-tour companion built with Kotlin and Jetpack Compose. The current build presents an interactive preview of a short Smithfield route, with expandable stop stories and manual visit tracking.

The route names, distance, duration, and locations are illustrative placeholders. Automatic geofence triggers and audio playback are not connected yet; the production route needs verified coordinates and recorded narration before those features can be enabled.

## Build

The project targets Android SDK 35, has a minimum Android version of 26, and uses Java 17. Builds are configured for AWS CodeBuild through `buildspec.yml`; the buildspec installs the Android command-line tools and runs the Gradle checks.

Run the unit tests and assemble a debug APK with:

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Change the application id at build time with:

```bash
./gradlew assembleDebug -PAPPLICATION_ID=com.example.origami
```

## Next implementation steps

1. Replace the sample itinerary with verified route stops and walking distances.
2. Add narration files under `app/src/main/res/raw`.
3. Implement fine and background location permission flows, geofence registration, and the foreground audio service.

## AWS CodeBuild (primary build path)

# origami-tours

# origami-tours
