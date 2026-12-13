# TripProfit

An Android app that shows a floating, read-only overlay with trip information for ride-hailing
drivers. It never taps, swipes, accepts or changes anything in other apps.

Kotlin, Jetpack Compose, Material 3, MVVM + Clean Architecture, Hilt, Room, DataStore, Flow.
minSdk 26, target and compile SDK 35.

## Build

Requirements: JDK 17 and the Android SDK (platform 35). Android Studio sets both up.

```bash
./gradlew assembleDebug          # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # install on a connected device or emulator
```

## Continuous integration

`.github/workflows/android.yml` builds the debug APK on every push and pull request and uploads it
as the **tripprofit-debug-apk** artifact (Actions tab > a run > Artifacts). If a build fails, the
Gradle reports are uploaded as **build-reports**.

## Project status

| Step | Scope | State |
|------|-------|-------|
| 1 | Project foundation | done |
| 2 | UI, architecture, navigation, theme | done |
| 3 | Read-only accessibility service, selectable driver apps | done, reviewed |
| 4 | Floating overlay (service, window, settings, Home control) | implemented, awaiting review |

Not started, by design: trip parsing, fare extraction, OCR, profit calculation. The overlay shows
dashes until a module publishes values through `OverlayDataRepository`.

## How the pieces fit

```
accessibility service ──publishes──▶ ScreenContentRepository   (reads other apps, selected apps only)
overlay service ◀──observes── OverlayDataRepository              (display text only)
```

The two modules share no code and no dependency; neither references the other. See
[docs/SUPPORTED_APPS.md](docs/SUPPORTED_APPS.md) for choosing the driver apps TripProfit may read.

## Using the overlay

1. Open **Home** and switch **Floating overlay** on. The first time, Android asks you to allow
   *Display over other apps*; allow it, return, and switch it on again.
2. Drag the card anywhere. Tap the lock to freeze it, the chevron to collapse or expand it, and the
   cross to close it.
3. **Settings > Floating overlay** controls size, transparency, starting corner, always-on-top,
   lock and remember-position.

Android requires a foreground service to show one persistent notification. That notification is
the only one the app posts.
