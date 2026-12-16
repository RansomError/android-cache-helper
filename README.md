# Android Cache Helper

Small Android utility that clears **its own app cache** and opens Android's system storage screen on launch.

## Important Android limitation

A regular third-party Android app cannot silently clear the private cache of every other installed app. Android isolates app data. This utility therefore takes you to the system storage settings, where you can review storage and perform the actions Android exposes.

## Download

After the GitHub Actions build completes, download the latest debug APK from [Releases](https://github.com/RansomError/android-cache-helper/releases/latest).

## Build locally

Requires JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.
