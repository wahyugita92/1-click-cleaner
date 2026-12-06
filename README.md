# 1 Click Cleaner

A lightweight native Android app focused on safe storage inspection and system-guided cleanup.

## Platform
- Kotlin / Android Native
- Minimum Android: 8.1 (API 27)
- Target SDK: 28 for the initial legacy-device prototype
- No root, ADB, ads, analytics, broad storage permission, or internet permission

## Safety and privacy
The **BERSIHKAN SEKARANG** button removes only the contents of this app's own internal and app-specific external cache folders. It does not clear other apps' private caches. Android does not expose a public API for an ordinary third-party app to silently clear every other app's cache on Android 8.1.

The app never deletes photos, videos, downloads, documents, accounts, login data, databases, settings, or other apps' data. Cache cleanup is restricted to this app's own cache directories.

The optional **Paling sering (7 hari)** sort uses Android UsageStatsManager. To show this ranking, the user must manually enable this app under Android's Usage Access settings. The app reads usage-duration summaries for sorting only.

## Version 0.8.0
- Adds a one-tap safe cleanup button for this app's own cache folders.
- Shows the amount of cache data targeted for removal in a confirmation toast.
- Refreshes the storage summary after cleanup.
- Reads total, used, and available capacity reported for the internal data partition using Android's StatFs API.
- Lists installed user apps, supports instant search, and displays launcher icons.
- Supports sorting by name A–Z, name Z–A, recently installed, or most used over the last 7 days.
- Tapping an app row opens its official Android App info screen for user-guided cache management.
- Opens Android's own storage settings for general cleanup.

## Build
Open this project in Android Studio with JDK 17 and Android SDK Platform 35 installed. Allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`
