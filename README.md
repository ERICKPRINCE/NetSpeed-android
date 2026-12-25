# NetSpeed Android

NetSpeed is a lightweight Android network-speed monitor with an optional, on-device app firewall. The project is maintained directly on the **main** branch.

## Current version

**1.8.1** (version code 12), based on the v1.7.1 main-branch source.

## What's new in 1.8.1

- Optional per-app firewall with separate Wi-Fi and mobile block lists.
- Uses Android's local VPN service to route selected apps into a discard-only tunnel; other apps continue to use the regular network.
- Routes both IPv4 and IPv6 for selected apps. The optional blocking log counts IPv4 packet headers and may identify app UIDs; it does not inspect packet payloads.
- Optional received-data comparison requires the user to grant Usage access. It starts counting at the time an app is added to the active block list.
- Existing status-bar icon tracking, colour matching, clock-aware sizing, speed indicator, traffic totals, graph, and diagnostics export are retained.

## Build

The main-branch GitHub Actions workflow builds a debug APK with JDK 17 and Android SDK Platform 35. It uploads the APK, SHA-256 checksum, and complete Android Studio source as one artifact.

## Firewall permissions and behaviour

Enabling the firewall requires Android's VPN consent and replaces any other active VPN. Keep Android's **Block connections without VPN** / lockdown setting off while using this discard-only firewall, otherwise apps not on the allow-list may also lose connectivity. Apps selected for blocking are disconnected; they are not silently forwarded through another server. The firewall does not request the INTERNET permission.

System apps such as Google Play services and Download Manager are listed separately because blocking them can stop push notifications, sync, installs, or downloads. The firewall can be disabled from the NetSpeed screen at any time.

## Accessibility and privacy

The optional Accessibility Service remains off by default and requires manual approval in Android Settings. Colour matching is a separate opt-in setting and requires Android 11 or later. Android supplies a temporary screenshot; NetSpeed samples the status-bar area in memory and releases the bitmap. The screenshot is not saved or transmitted.

## Signing safety

The release keystore in the original source archive was exposed and must not be reused. Debug builds use Android's standard debug signing. Create a new private release key before preparing a distributable release and keep it outside source control.
