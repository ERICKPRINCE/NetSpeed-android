# NetSpeed Android

NetSpeed is a lightweight Android network-speed monitor.

## Working branch

The project is maintained on the `main` branch. Updated source snapshots are integrated into the build pipeline, and GitHub Actions creates a debug APK for each main-branch update.

## Features

- Live download and upload speed in the foreground notification.
- Optional floating speed indicator, including a top-right pinned mode.
- Adjustable horizontal offset for the pinned indicator.
- 60-second speed graph and daily traffic totals.
- Local diagnostics export for troubleshooting.
- No INTERNET permission and no third-party libraries.

## Build

The main-branch GitHub Actions workflow builds the complete project with JDK 17 and Android SDK Platform 35. The generated artifact contains the debug APK, checksum, and complete Android Studio source.

For local builds, extract the complete source artifact and run:

```bash
./gradlew assembleDebug
```

## Signing safety

The old release signing key was exposed in an earlier public source archive and must not be reused. Current debug builds use Android's standard debug signing. Create a new private release key before preparing a distributable release, and keep it outside source control.
