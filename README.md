# 1 Click Cleaner

A lightweight native Android app focused on safe storage inspection and system-guided cleanup.

## Platform
- Kotlin / Android Native
- Minimum Android: 8.1 (API 27)
- Target SDK: 28 for the initial legacy-device prototype
- No root, ADB, ads, analytics, broad storage permission, or internet permission

## Safety and privacy
This app does **not** delete app data, user files, photos, videos, documents, databases, or settings. Android does not expose a public API for an ordinary third-party app to silently clear every other app's private cache.

The optional **Paling sering (7 hari)** sort uses Android UsageStatsManager. To show this ranking, the user must manually enable this app under Android's Usage Access settings. The app reads usage-duration summaries for sorting only. If access is not granted, the app opens the system settings and keeps the app list available; no usage permission is silently enabled.

## Version 0.7.0
- Reads total, used, and available capacity reported for the internal data partition using Android's StatFs API.
- Refreshes storage figures when the app returns to the foreground.
- Lists installed user apps (system apps are excluded).
- Provides instant search to filter apps by name.
- Displays each app's launcher icon beside its name.
- Supports sorting by name A–Z, name Z–A, recently installed, or most used over the last 7 days.
- Recently installed sorting uses the install timestamp reported by Android.
- Most-used sorting is optional and requires the user to enable Usage Access in Android settings.
- Tapping an app row opens its official Android App info screen so the user can inspect storage/cache options.
- Does not read individual apps' private cache sizes or clear them automatically.
- Opens Android's own storage settings for general cleanup.

## Build
Open this project in Android Studio with JDK 17 and Android SDK Platform 35 installed. Allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`
