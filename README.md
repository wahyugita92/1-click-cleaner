# 1 Click Cleaner

A lightweight native Android starter project focused on safe storage cleanup.

## Platform
- Kotlin / Android Native
- Minimum Android: 8.1 (API 27)
- Target SDK: 28 for the initial legacy-device prototype
- No root, ADB, ads, analytics, storage permissions, or internet permission

## Safety
This app does **not** delete app data, user files, photos, videos, documents, databases, or settings. Android does not expose a public API for an ordinary third-party app to silently clear every other app's private cache. The initial version therefore opens Android's own storage settings rather than attempting unsafe file deletion.

## Build
Open this project in Android Studio with JDK 17 and Android SDK Platform 35 installed. Allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Status
Version 0.1.0: initial UI and safe handoff to Android storage settings. Cache scanning and any further cleanup workflow must be implemented only where supported by public Android APIs.
