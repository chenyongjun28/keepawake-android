# keepawake-android

A tiny Android utility that keeps the screen on, built for long-running
foreground pages that must not let the display sleep. The UI text is in
Chinese; the code is two Java files with no third-party dependencies.

## Features

- **Always on**: one tap starts a dim wake lock plus a small overlay chip;
  the screen stays on until you tap the chip or press Stop.
- **Timed**: repeated taps cycle 1, 2, 4, 8, 12 and 24 hours; the service
  stops itself when the timer ends.
- The overlay chip is the exit affordance while another app is in front.

## Permissions

- `SYSTEM_ALERT_WINDOW` - draw the small overlay chip (the app sends you to
  the system settings screen to grant it on first use).
- `WAKE_LOCK` - hold a dim screen wake lock.
- `FOREGROUND_SERVICE` - declared in the manifest.

There is no `INTERNET` permission, no ads code and no analytics code in
this source tree; nothing leaves the device.

## Build

Requires JDK 17 and an Android SDK with platform 34 and build-tools 34.
No Gradle: the build script calls `aapt2`, `javac`, `d8`, `zipalign` and
(optionally) `apksigner` directly.

```bash
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk17
./build.sh
```

This produces an unsigned `build/aligned.apk`. To sign with your own
keystore, also set `KEYSTORE_PATH` and `KS_PASS` in the environment and
the script writes `build/keepawake.apk`. Minimum SDK is 26, target SDK 34.

## License

MIT. See [LICENSE](LICENSE).
