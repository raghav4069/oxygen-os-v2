# Oxygen Experience 0.6.0

An Android launcher inspired by the clean, rounded OxygenOS home-screen aesthetic. Built for older Android phones, including the Samsung Galaxy J8 (Android 10).

## Version 0.6.0 — final planned milestone

- Clean home screen with a large live clock and date.
- Swipe up from the home screen to open the full app drawer.
- Swipe down in the app drawer, tap the close control, or press Back to return home.
- Animated app-drawer entrance and exit.
- App search filters the installed launcher apps as you type.
- Apps are displayed in alphabetical order.
- Four-column app grid suited to phone screens.
- Quick dock shortcuts for Phone, Messages, Camera, and Apps.
- Long-press an app for the glass-style action menu.
- App information screen with links to Android's native app settings.
- Settings screen and App Lock setup preview.

## Version history

| Version | Milestone |
|---|---|
| 0.2.0 | Reworked the home screen and introduced the swipe-up app drawer. |
| 0.3.0 | Added app search, live result count, and alphabetical sorting. |
| 0.4.0 | Added quick dock shortcuts and long-press app actions. |
| 0.5.0 | Added animated drawer transitions, swipe-down close, and Back-button handling. |
| 0.6.0 | Consolidated the launcher experience, polished the J8 layout, and prepared the final APK build. |

These are cumulative development milestones. The current source and APK are version **0.6.0**.

## Download

Open the repository's **Actions** tab, select the latest successful **Build Oxygen Experience APK** run, and download the `oxygen-experience-debug-apk` artifact. Extract the ZIP and install `app-debug.apk`.

## Build

The GitHub Actions workflow builds a debug APK on pushes to `main` / `master` and on manual dispatch. It uses JDK 17, Gradle 8.9, and Android SDK 35.

## Compatibility and limitations

- Minimum Android version: Android 8.0 (API 26); designed to run on the Galaxy J8 with Android 10.
- This is a launcher app, not OnePlus firmware and not a replacement for Samsung One UI/SystemUI.
- An ordinary app cannot replace the system notification shade or secure lock screen.
- The App Lock page is a setup preview; it does not enforce locks when other apps launch.
- Dock shortcuts depend on the corresponding app being installed and exposed by Android.

## Install

1. Download and extract the APK artifact from Actions.
2. Open `app-debug.apk` on the phone.
3. Approve Android's install prompt if required.
4. Press Home and choose **Oxygen Experience** as the Home app. Select Always if you want it as the default launcher.
