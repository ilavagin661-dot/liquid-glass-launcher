# Liquid Glass Launcher — starter project

Target: Android 11–12 (minSdk 30, targetSdk 32).

## Build
1. Open this folder in Android Studio (Giraffe or newer).
2. Allow Gradle sync and install the Android SDK requested by the project.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the generated APK and choose **Liquid Glass** as the Home app.

## Included in this first prototype
- HOME launcher entry point.
- Reads launchable apps and displays app icons.
- Glass-like rounded icon tiles and translucent dock.
- Long-press the home screen to open settings.
- Graphics profile selector (UI setting).
- Animation duration selector (360–2000 ms).
- Opens Android wallpaper picker.

## Not implemented yet
Lock-screen replacement, stretched lock-screen clock, PIN lock, true Dynamic Island notifications,
system Control Center, system volume overlay, Shizuku integration, icon pack editor, wallpaper
rendering engine, and actual GPU quality scaling. These require additional services, permissions,
device-specific testing and, for some functions, cannot fully replace protected Android system UI.

This is source code for a starter prototype, not a prebuilt APK. The APK is produced by Android Studio.
