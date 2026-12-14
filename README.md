# Oxygen Experience

An Android 10-compatible starter launcher inspired by OnePlus OxygenOS, with translucent glass-style app menus and app information screens.

## Build APK on GitHub
1. Create a new empty GitHub repository.
2. Upload the contents of this ZIP to the repository root.
3. Open **Actions** and run **Build Oxygen Experience APK**, or push to `main`.
4. Download `oxygen-experience-debug-apk` from the workflow run's Artifacts section.
5. Install `app-debug.apk` on the Galaxy J8.

## Local build
Requires JDK 17, Android SDK platform 35, and Gradle 8.9:
```bash
gradle assembleDebug
```

## Current implementation
- Launcher activity with HOME intent support.
- Lists launchable apps.
- Tap an icon to launch the app.
- Long-press an icon for a glass-style menu.
- Custom App Info page with links to Android's native app settings.
- Settings and App Lock setup UI.

## Important limitations
This is a starter project, not a complete OxygenOS replacement.
- An ordinary APK cannot replace Samsung SystemUI or fully replace the notification shade.
- The App Lock page is currently a UI/setup preview; it does not intercept launches of other apps.
- The lock screen shown by Android remains the device's secure native lock screen.
- Background blur is approximated with translucent layered surfaces for Android 10 and low-RAM compatibility.
- Some app actions are delegated to native Android settings.

## Compatibility
Designed for Android 8.0+ and targeted at Android 9 compatibility behavior; built against Android SDK 35.
