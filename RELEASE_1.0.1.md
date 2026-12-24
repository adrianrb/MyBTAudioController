🇺🇸 **English** | 🇧🇷 [Português (Brasil)](RELEASE_1.0.1.pt-BR.md)

# PEI-P9001 Controller 1.0.1

**Tag:** `v1.0.1`  
**Date:** 2026-12-24  
**Platform:** Android 8.0+ (API 26+, `minSdk 26`, `targetSdk 35`)  
**Build:** debug APK

Test coverage release: adds JVM unit tests and on-device instrumentation tests
for the PEI-P9001 Controller while keeping runtime behavior unchanged.

## Highlights

- **85 JVM unit tests** (`gradlew.bat testDebugUnitTest`):
  - Pure JUnit logic tests for permission selection across Android 8–11 vs
    Android 12+, GATT property names/fallbacks, and hexadecimal byte formatting.
  - 75 Robolectric + Mockito tests covering `MainActivity` UI defaults, media
    and volume controls, permission and Bluetooth state handling, classic/BLE
    scan flows, device merging/rendering, target MAC highlight, pairing/GATT
    connection, GATT services/characteristics, reads, notifications/CCCD,
    Battery Service updates, disconnection, Bluetooth settings intent, and
    lifecycle cleanup.
- **9 instrumentation tests** (`gradlew.bat connectedDebugAndroidTest`) on a
  physical Android 14 device:
  - Default UI, media buttons, volume adjustment with restore, disconnect,
    Bluetooth settings intent, permission/activity result handling, activity
    recreation, and real Bluetooth scan start/stop with state restore.
- **Test tooling** added in `build.gradle`: JUnit 4, Robolectric, Mockito,
  AndroidX Test, Espresso, and UIAutomator. No third-party runtime dependencies
  were added.
- **Testable helpers**: `MainActivity` exposes package-private static helpers
  for permission selection, GATT property names, and hex formatting.
- **Documentation** updated in English and Brazilian Portuguese, including
  build/test commands and the renamed repository URL
  (`https://github.com/adrianrb/MyBTAudioController.git`).

## Verification

```bat
gradlew.bat assembleDebug lintDebug testDebugUnitTest connectedDebugAndroidTest
```

All checks passed: 85/85 unit tests and 9/9 instrumentation tests.

## Files

- `PEIP9001Controller-debug.apk`
- SHA-256: `cd3709010dbf9761674068d51f85d403ee1e22c46cbcc6cbd28992256816f3be`

## Version

- `version.txt`: `1.0.1`
- `versionName`: `1.0.1`
- `versionCode`: `10001`

## Known limitations

- BLE is read/notification-only; the app does not write characteristic values
  or implement proprietary PEI-P9001 commands.
- App UI strings are in Brazilian Portuguese.
- The debug APK is signed with the local debug key.
- Instrumentation tests require a connected Android device with the screen
  unlocked; Bluetooth-dependent checks require a Bluetooth adapter.
- No license file is included in the repository.

## Documentation

- [README (English)](README.md) / [README (Português)](README.pt-BR.md)
- [Build](docs/BUILD.md) / [Build](docs/BUILD.pt-BR.md)
- [Architecture](docs/ARCHITECTURE.md) / [Arquitetura](docs/ARCHITECTURE.pt-BR.md)
