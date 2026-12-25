# NetSpeed v1.8.1 overlay

This update is applied after the v1.7.1 baseline and adds the optional on-device per-app firewall:

- Separate Wi-Fi and mobile app block lists.
- Local discard-only Android VPN service; both IPv4 and IPv6 are routed into the TUN for selected apps.
- Optional IPv4 packet-header log and Usage Access-based received-data comparison.
- Firewall diagnostics and boot-resume integration.

Integration safeguards retained or corrected in this overlay:
- The status-bar Accessibility scan clears stale icon and clock bounds.
- Temporary screenshot bitmaps and buffers are released in a guarded cleanup path.
- The received-data baseline starts when blocking begins, not 24 hours earlier.
- Apps with an explicit system-app warning are not blocked until the user confirms.

The build uses versionCode 12 and versionName 1.8.1. The repository workflow builds a debug APK on main. No release keystore is included.
