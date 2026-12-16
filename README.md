# Android Cache Helper

Android utility for storage management.

## Features

- Automatically clears the cache belonging to Cache Helper itself at launch.
- Provides an optional special-access flow for viewing app usage statistics.
- Includes an **“Очистить кеш всех приложений”** button that opens Android's application-management screen so the user can clear each app's cache manually.
- Opens Android storage settings.

## Android limitation

A normal third-party APK cannot silently clear the private cache of every other installed app. Android's `CLEAR_APP_CACHE` permission is protected with the `signature|privileged` protection level, so it is not granted to ordinary sideloaded apps.

The optional `PACKAGE_USAGE_STATS` special access is only for usage statistics. It does **not** grant cache-deletion rights. The user can enable it from the in-app button, which opens Android Settings.

To clear another app's cache, use Android Settings: Apps → choose an app → Storage → Clear cache. The exact menu labels vary by device manufacturer.

## Download

The latest successful GitHub Actions build is published here:

[Download the latest APK](https://github.com/RansomError/android-cache-helper/releases/latest/download/app-debug.apk)

Build history and logs: [GitHub Actions](https://github.com/RansomError/android-cache-helper/actions).

## Build locally

Requires JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.
