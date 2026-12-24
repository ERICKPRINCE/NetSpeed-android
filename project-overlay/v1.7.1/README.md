# NetSpeed 1.7.1

This version builds on the v1.5.0 baseline and adds:

- An optional icon-colour matching control. On Android 11 and later it uses Android's Accessibility screenshot API to sample only status-bar pixels in memory.
- Automatic hiding of the pinned speed indicator while the status bar is hidden.
- Clock-aware text sizing plus smaller/larger controls.
- Expanded diagnostics for clock size, full-screen state, icon colour, and screenshot failures.

The Accessibility service is disabled until the user enables it in Android Settings. Colour matching is separately opt-in. Screenshots are not written to storage or transmitted; the app does not request INTERNET permission.

The v1.7.1 build uses Android versionCode 10 and versionName 1.7.1. The main repository workflow builds a debug APK with the standard Android debug signing key; no release keystore is included.
