# 1 Click Cleaner

A lightweight Android storage inspection app focused on safe, user-controlled cleanup.

## Platform
- Kotlin / Android Native
- Minimum Android: 8.1 (API 27)
- Target SDK: 28 for the legacy-device prototype
- No root, ADB, ads, analytics, broad storage permission, or internet permission

## New in 0.11.0: folder scanner and duplicate review
- Lets the user select a folder using Android's Storage Access Framework.
- Reads the selected folder tree and reports its file/folder counts and measurable total size.
- Lists up to 50 largest files to help identify what is consuming space.
- Scans up to 10,000 entries per run to avoid unbounded scans.
- Uses only the folder access explicitly granted by the user; no broad storage permission is requested.
- Detects exact duplicate files by SHA-256 content hash (files of equal size are compared first).
- Shows duplicate groups and keeps the first listed copy as the retained original.
- Allows the user to tick extra copies and delete only those selected, after a confirmation dialog and only when the selected folder provider grants write access.
- Large files are not automatically classified as junk; nothing is deleted without explicit selection and confirmation.

## Important Android 8.1 limitation
Android 8.1 does not expose a public API for an ordinary third-party app to silently clear every other app's private cache. This app cannot promise one-tap clearing of all app caches. The system storage screen can be opened for manual review, but it is not an automatic cache-clearing API.

## Safety and privacy
The scanner accesses only the folder the user selects in Android's folder picker. It does not access accounts, login data, app-private data, or unselected folders. It never deletes photos, videos, downloads, documents, or other personal files. The existing one-tap cache action remains limited to this app's own cache folders.

The optional **Paling sering (7 hari)** sort uses Android UsageStatsManager. To show this ranking, the user must manually enable this app under Android's Usage Access settings. Usage summaries are used for sorting only.

## Version 0.11.0
- Adds a folder scanner with largest-file listing and SHA-256 duplicate detection.
- Adds optional, user-selected duplicate deletion with explicit confirmation.
- Keeps existing installed-app list, search, and sort modes.
- Keeps own-app cache cleanup separate from scanning.

## Build
Open this project in Android Studio with JDK 17 and Android SDK Platform 35 installed. Allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`
