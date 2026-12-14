# Oxygen Experience

An Android launcher inspired by the clean, rounded OxygenOS home-screen aesthetic. Built for older Android phones, including the Samsung Galaxy J8 (Android 10).

## Download

Open the repository's **Actions** tab, select the latest successful **Build Oxygen Experience APK** run, and download the `oxygen-experience-debug-apk` artifact. Extract the ZIP and install `app-debug.apk`.

A tagged release (for example `v0.2.0`) also publishes the APK under **Releases**.

## Build

The GitHub Actions workflow builds a debug APK on pushes to `main` / `master` and on manual dispatch. It uses JDK 17, Gradle 8.9, and Android SDK 35.

## Current launcher features

- HOME launcher activity; Android can offer it as the default Home app.
- Live clock and date on the home screen.
- App list with search.
- Tap an app icon to launch it.
- Long-press an app icon for the glass-style action menu.
- Working Phone, Messages, Camera, and Settings dock shortcuts when matching apps are installed.
- App information screen with links to Android's native app settings.
- Oxygen-inspired dark gradient surfaces, rounded panels, and accent styling.
- Settings screen and App Lock setup preview.

## Compatibility and limitations

- Minimum Android version: Android 8.0 (API 26); designed to run on the Galaxy J8 with Android 10.
- This is a launcher app, not OnePlus firmware and not a replacement for Samsung One UI/SystemUI.
- An ordinary app cannot replace the system notification shade or secure lock screen.
- The App Lock page is a setup preview; it does not yet enforce locks when other apps launch.
- Some app shortcuts depend on the corresponding app being installed and exposed by Android.

## Install

1. Download and extract the APK artifact from Actions.
2. Open `app-debug.apk` on the phone.
3. Approve Android's install prompt if required.
4. Press Home and choose **Oxygen Experience** as the Home app. Select Always if you want it as the default launcher.
