🇺🇸 **English** | 🇧🇷 [Português (Brasil)](README.pt-BR.md)

# PEI-P9001 Controller — Documentation

Technical documentation for the PEI-P9001 Controller Android app. English is
the default language; every document has a Brazilian Portuguese counterpart.

| Document | English | Português (Brasil) |
| --- | --- | --- |
| Project overview | [README.md](../README.md) | [README.pt-BR.md](../README.pt-BR.md) |
| Architecture | [ARCHITECTURE.md](ARCHITECTURE.md) | [ARCHITECTURE.pt-BR.md](ARCHITECTURE.pt-BR.md) |
| Build and environment | [BUILD.md](BUILD.md) | [BUILD.pt-BR.md](BUILD.pt-BR.md) |
| User guide | [USER_GUIDE.md](USER_GUIDE.md) | [USER_GUIDE.pt-BR.md](USER_GUIDE.pt-BR.md) |
| BLE protocol status | [BLE_PROTOCOL.md](BLE_PROTOCOL.md) | [BLE_PROTOCOL.pt-BR.md](BLE_PROTOCOL.pt-BR.md) |
| Release process | [RELEASE_PROCESS.md](RELEASE_PROCESS.md) | [RELEASE_PROCESS.pt-BR.md](RELEASE_PROCESS.pt-BR.md) |
| Release 1.0.1 notes | [RELEASE_1.0.1.md](../RELEASE_1.0.1.md) | [RELEASE_1.0.1.pt-BR.md](../RELEASE_1.0.1.pt-BR.md) |
| Release 1.0.0 notes | [RELEASE_1.0.0.md](../RELEASE_1.0.0.md) | [RELEASE_1.0.0.pt-BR.md](../RELEASE_1.0.0.pt-BR.md) |

## Quick facts

- App: **PEI-P9001 Controller** (`com.peining.peip9001`)
- Platform: Android 8.0+ (`minSdk 26`), `targetSdk 35`, `compileSdk 37`
- Language: Java 17 source/target compatibility, single module, single activity
- Build: Gradle 9.9.4 wrapper, Android Gradle Plugin 9.5.3
- Output: `build/outputs/apk/debug/PEIP9001Controller-debug.apk`
- Version source of truth: [`version.txt`](../version.txt) — currently `1.0.1`
- Target device MAC highlighted in scan results: `41:42:FF:2E:10:54`
- No third-party runtime dependencies; uses Android platform APIs only
- Test-only dependencies: JUnit 4, Robolectric, Mockito, AndroidX Test,
  Espresso, UIAutomator
- Verification: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (85 tests),
  and `connectedDebugAndroidTest` (9 tests on an unlocked Android device)
