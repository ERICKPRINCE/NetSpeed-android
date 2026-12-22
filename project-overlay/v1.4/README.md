# NetSpeed Android

NetSpeed is a lightweight Android network-speed monitor.

## Current version

Version 1.4.0 (version code 5). The project is maintained directly on the `main` branch.

## Features

- Live download and upload speed in the foreground notification.
- Optional floating speed indicator with top-right pinned mode.
- Horizontal and vertical position adjustment for the pinned indicator.
- Position compensation for selected additional system icons (mute/vibrate, Do Not Disturb, alarm, Bluetooth, VPN).
- Wallpaper-aware pinned text colour and outline.
- 60-second speed graph and daily traffic totals.
- Local diagnostics export with pin position and extra-icon information.
- No INTERNET permission and no third-party libraries.

## Build

The main-branch GitHub Actions workflow builds a debug APK with JDK 17 and Android SDK Platform 35. The generated artifact contains the debug APK, checksum, and complete Android Studio source.

For local builds, extract the complete source artifact and run:

```bash
./gradlew assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Signing safety

The old release signing key was exposed in an earlier public source archive and must not be reused. Current debug builds use Android's standard debug signing. Create a new private release key before preparing a distributable release, and keep it outside source control.
