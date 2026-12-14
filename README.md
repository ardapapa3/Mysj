# Overlay Test (Android)

A rootless Android floating-overlay demonstration built with Kotlin and C++/JNI.
It draws two **synthetic test rectangles** so the overlay window and native rendering
path can be tested. It does not read Brawl Stars memory, capture its screen, identify
players, or provide an in-game ESP/aim/auto-click feature.

## Requirements

- Android Studio with Android SDK Platform 35
- JDK 17
- Android NDK 27.2.12479018
- CMake 3.22.1

## Build

Install Gradle 8.9 and the Android SDK/NDK listed above, then open this folder in Android Studio and sync. From a terminal with Gradle 8.9 on `PATH`, run:

```bash
gradle assembleDebug
```

The checked-in `gradlew` launcher delegates to an installed `gradle` command; the CI workflow provisions Gradle 8.9 before building.

The GitHub Actions workflow installs the Android SDK components and builds the debug
APK on every push. The artifact is `app/build/outputs/apk/debug/app-debug.apk`.

## Run

1. Install the APK on Android 8.0 or later.
2. Grant the "Display over other apps" permission.
3. Tap **Test overlay'ini başlat**.
4. Use the floating **TEST BOXES** control to show/hide the synthetic boxes; drag it to reposition.
5. The **Brawl Stars'ı aç** button only launches the game. The test boxes are not game entities.

## Native code and OpenCV

`app/src/main/cpp/native-lib.cpp` provides a JNI function that returns deterministic,
synthetic screen rectangles. The supplied `v70.888` values have not been verified
against a game binary and are intentionally not used. OpenCV is optional and is linked
when an Android OpenCV SDK is supplied via `OpenCV_DIR`.

## Push to GitHub

```bash
git init
git add .
git commit -m "Initial overlay test project"
git branch -M main
git remote add origin https://github.com/USERNAME/REPOSITORY.git
git push -u origin main
```
