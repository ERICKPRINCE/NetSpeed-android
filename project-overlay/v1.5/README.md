# NetSpeed

NetSpeed is a lightweight Android network-speed monitor. It displays download and upload speed in the status-bar notification, provides an optional floating speed readout, shows a 60-second graph, and tracks measured daily traffic while the meter is running.

## Features

- Live download and upload speed readout.
- Persistent status-bar notification with selectable download, upload, or total icon mode.
- Optional draggable floating speed pill, which can be pinned at the top right beside the system icons.
- Optional Accessibility service (off by default) that reads System UI status-bar view positions and view IDs so the pinned pill can follow the real icon area. It does not collect screen text or send screen content anywhere; access must be enabled manually in Android Settings.
- Bytes/second or bits/second display.
- 60-second live graph.
- Today's total and mobile traffic counters (while the meter is enabled).
- Start-on-boot option.
- On-device diagnostics report with share and copy actions.
- No INTERNET permission and no third-party libraries.

## Build

Requirements: Android Studio or JDK 17 plus Android SDK Platform 35 and Build Tools 35.0.0.

From this directory, run: ./gradlew assembleDebug

Debug APK: app/build/outputs/apk/debug/app-debug.apk.

The included GitHub Actions workflow also builds a debug APK on pushes to the main branch or when manually dispatched.

## Release signing

The previous repository contained a release keystore and its password. That key is considered compromised and has deliberately been removed from this source package. Debug builds use the standard Android debug key. Before producing a distributable release, create a new private signing key, keep it outside source control, and configure signing through local Gradle properties or GitHub Actions secrets.

## Diagnostics

Open NetSpeed and tap Diagnostics & export. The report includes app/build information, device and Android version, permission and battery status, active network transport, traffic-counter support, counted interfaces, recent speed readings, meter settings, today's measured totals, recent app events, and (when enabled) status-bar icon tracking state and view bounds. The report is generated locally and is only shared or copied after the user taps the relevant action.

## Notes

- Minimum Android version: 8.0 (API 26).
- Target Android version: 14 (API 34).
- Traffic figures use Android TrafficStats counters (internet interfaces only on Android 12+) and represent device-wide traffic, not per-app traffic.
- Daily usage is accumulated only while the meter is enabled.
- The Accessibility Service is optional and disabled until explicitly enabled by the user in Android Accessibility settings. It is restricted to com.android.systemui windows and records visible view identifiers and position bounds, not labels or screen text.
- Some manufacturers may require battery/background activity exemptions for reliable long-running operation.
