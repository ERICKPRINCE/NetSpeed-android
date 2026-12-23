# NetSpeed Android

NetSpeed is a lightweight Android network-speed monitor. The project is maintained directly on the main branch.

## Current version

Version 1.5.0 (version code 6).

## Features

- Live download and upload speed in the foreground notification.
- Optional floating speed indicator with top-right pinned mode.
- Real status-bar icon position tracking through an optional, user-enabled Accessibility Service.
- Horizontal and vertical position adjustment for the pinned indicator.
- Wallpaper-aware pinned text colour and spacing compensation for selected system icons.
- 60-second speed graph, daily traffic totals, and local diagnostics export.
- No INTERNET permission and no third-party libraries.

## Build

The main-branch GitHub Actions workflow builds a debug APK with JDK 17 and Android SDK Platform 35. The artifact contains the debug APK, checksum, and complete Android Studio source.

For local builds, extract the complete source artifact and run: ./gradlew assembleDebug

## Accessibility and privacy

The optional Accessibility Service is off by default and must be enabled manually in Android Settings. It inspects only System UI status-bar window structure to locate icon bounds and view identifiers. It does not collect screen text and does not transmit screen content.

## Signing safety

The old release signing key was exposed in an earlier public source archive and must not be reused. Current debug builds use Android's standard debug signing. Create a new private release key before preparing a distributable release, and keep it outside source control.
