# Agent instructions

## Project
- Single-module Java Android app (`com.peining.peip9001`), **PEI-P9001 Controller**, for controlling media playback and inspecting Bluetooth devices (classic + BLE GATT) of the Peining PEI-P9001 earbuds.
- Remote: `https://github.com/adrianrb/MyBTAudioController.git` (branch `main`). Push with the Windows Git client (`C:\Desenv\git\cmd\git.exe`), which uses the Windows credential helper.
- Current version: stored in `version.txt` as SemVer `X.Y.Z` (initial release `1.0.0`). Gradle validates the format and derives `versionName = X.Y.Z` and `versionCode = X*10000 + Y*100 + Z`.

## Build and validation
- Build the APK with `./gradlew assembleDebug` (`gradlew.bat assembleDebug` on Windows). Output: `build/outputs/apk/debug/PEIP9001Controller-debug.apk`.
- Run lint with `./gradlew lintDebug`.
- Run all JVM unit tests with `./gradlew testDebugUnitTest`; run one test with `./gradlew testDebugUnitTest --tests 'fully.qualified.TestClass.testMethod'`. Tests combine pure JUnit (`MainActivityLogicTest`) with Robolectric/Mockito (`MainActivityRobolectricTest`, `MainActivityRobolectricSmokeTest`).
- Run instrumentation tests on a connected, unlocked Android device with `./gradlew connectedDebugAndroidTest` (`src/androidTest`, AndroidX Test + Espresso + UIAutomator). These tests may enable Bluetooth and change volume; they save and restore device state where practical.
- Windows toolchain verified on this host: `JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7`, Android SDK `C:\Desenv\Android\Sdk` (`local.properties` is machine-specific and ignored). Include `%JAVA_HOME%\bin` in `PATH`. AGP installs Android SDK Platform 37 when needed.
- If Gradle dependency downloads fail certificate validation on this host, set `JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT"` to use the Windows certificate store.

## Versioning and commits
- `version.txt` is the single source of truth. After each successful build, increment the patch number (`Z`) before committing the next delivered build (`gradlew.bat bumpVersion` updates `version.txt`).
- Docs are bilingual: English is the default (`README.md`, `docs/NAME.md`, `RELEASE_X.Y.Z.md`) and Brazilian Portuguese uses the `.pt-BR.md` suffix (`README.pt-BR.md`, `docs/NAME.pt-BR.md`, `RELEASE_X.Y.Z.pt-BR.md`). Keep both versions in sync.
- Do not bump or commit after a failed build; fix and rebuild the same increment.

## Architecture and conventions
- Java is under `src/main/java`, manifest under `src/main/AndroidManifest.xml`, and resources are in root `res/`; Gradle `sourceSets` intentionally maps these locations.
- `MainActivity` handles media-key/volume controls, classic and BLE discovery, and BLE GATT inspection. Keep UI strings in `res/values/strings.xml` (currently Brazilian Portuguese).
- The app reads and monitors GATT characteristics but does not write characteristic values. PEI-P9001 proprietary command UUIDs/payloads are unverified; do not invent them. Only the standard CCCD (`0x2902`) is written to enable notifications/indications.
- The supplied PEI-P9001 MAC (`41:42:FF:2E:10:54`) is only highlighted in scan results.
- Media controls send standard Android media keys and adjust `STREAM_MUSIC`; they do not depend on BLE GATT.
- Discovery permissions differ before and after Android 12: Android 8–11 requests fine location; Android 12+ requests Bluetooth Scan and Connect.

Keep `.github/copilot-instructions.md` aligned with these verified project conventions.
