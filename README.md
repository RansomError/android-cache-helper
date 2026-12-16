# Android Cache Helper

Android utility for requesting Android's built-in app-cache cleanup.

## Features

- Clears Cache Helper's own cache at launch.
- Requests the special **Manage all files** access through Android Settings.
- Provides a button that launches Android's `StorageManager.ACTION_CLEAR_APP_CACHE` system confirmation.
- The system operation clears app external cache directories when the user confirms.

## Important limitation

This does not silently erase every byte used by every app. Android's system action clears app **external cache directories** and displays a system confirmation dialog. Some apps' private internal caches are not included. The app cannot bypass that Android restriction.

The special `MANAGE_EXTERNAL_STORAGE` access is enabled by the user in Android Settings. It is not a normal runtime permission dialog.

## Download

[Download the latest APK](https://github.com/RansomError/android-cache-helper/releases/latest/download/app-debug.apk)

[Build history and logs](https://github.com/RansomError/android-cache-helper/actions).

## Build locally

Requires JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.
