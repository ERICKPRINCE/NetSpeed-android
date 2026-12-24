# NetSpeed Android

NetSpeed is a lightweight Android network-speed monitor. The project is maintained directly on the **main** branch.

## Current version

**1.7.1** (version code 10), based on the v1.5.0 main-branch baseline.

## What's new in 1.7.1

- Optional status-bar icon-colour matching using Android's screenshot API on Android 11+.
- The pinned speed indicator hides when the status bar is hidden (for example, full-screen apps).
- Text size can follow the status-bar clock and be adjusted with smaller/larger controls.
- Diagnostics now report clock size, full-screen state, icon-colour state, and screenshot errors.
- Existing floating indicator, live speed readout, traffic totals, graph, and diagnostics export are retained.

## Build

The main-branch GitHub Actions workflow builds a debug APK with JDK 17 and Android SDK Platform 35. It uploads the APK, SHA-256 checksum, and complete Android Studio source as one artifact.

## Accessibility and privacy

The optional Accessibility Service is off by default and requires the user's manual approval in Android Settings. Colour matching is a separate opt-in setting and requires Android 11 or later. When enabled, Android supplies a temporary screenshot; NetSpeed samples pixels in the status-bar area in memory and releases the bitmap. The image is not saved or transmitted. The app does not request INTERNET permission.

## Signing safety

The release keystore in the original source archive was exposed and must not be reused. Debug builds use Android's standard debug signing. Generate a new private release key before preparing a distributable release and keep it outside source control.
