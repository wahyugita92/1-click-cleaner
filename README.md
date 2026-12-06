# 1 Click Cleaner

A lightweight native Android app focused on safe storage inspection and system-guided cleanup.

## Platform
- Kotlin / Android Native
- Minimum Android: 8.1 (API 27)
- Target SDK: 28 for the initial legacy-device prototype
- No root, ADB, ads, analytics, storage permissions, or internet permission

## Safety
This app does **not** delete app data, user files, photos, videos, documents, databases, or settings. Android does not expose a public API for an ordinary third-party app to silently clear every other app's private cache.

## Version 0.6.0
- Reads total, used, and available capacity reported for the internal data partition using Android's StatFs API.
- Refreshes storage figures when the app returns to the foreground.
- Lists installed user apps (system apps are excluded) using PackageManager.
- Provides instant search to filter apps by name.
- Displays each app's launcher icon beside its name.
- Supports sorting the app list by name A–Z or Z–A; search results follow the selected order.
- Tapping an app row opens its official Android App info screen so the user can inspect storage/cache options.
- Does not read individual apps' private cache sizes or clear them automatically.
- Opens Android's own storage settings for general cleanup.

## Build
Open this project in Android Studio with JDK 17 and Android SDK Platform 35 installed. Allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`
