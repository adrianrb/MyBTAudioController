# Repository instructions

## Build and validation

- Build the debug APK: `./gradlew assembleDebug` (`gradlew.bat assembleDebug` on Windows).
- Run Android lint: `./gradlew lintDebug`.
- Run all JVM unit tests: `./gradlew testDebugUnitTest`; run one test: `./gradlew testDebugUnitTest --tests 'fully.qualified.TestClass.testMethod'`.
- Run instrumentation tests: `./gradlew connectedDebugAndroidTest` on a connected, unlocked Android device (`src/androidTest`, AndroidX Test + Espresso + UIAutomator). Tests may toggle Bluetooth and volume and restore state when possible.
- Unit tests live in `src/test` (JUnit 4, Robolectric 4.18.1, Mockito 5.25.0); instrumentation tests live in `src/androidTest` (AndroidX Test 1.7.0/1.3.0, Espresso 3.7.0, UIAutomator 2.4.1).
- APK output: `build/outputs/apk/debug/PEIP9001Controller-debug.apk`.
- The app uses JDK 21 (verified at `C:\Desenv\JDKs\jdk-21.0.7`), Android Gradle Plugin 9.5.3, Gradle 9.9.4, `compileSdk 37`, `targetSdk 35`, and `minSdk 26`. The local Windows SDK path is `C:\Desenv\Android\Sdk`; `local.properties` is machine-specific and ignored. AGP installs Android SDK Platform 37 when needed.
- On the configured Windows host, `JAVA_HOME` is `C:\Desenv\JDKs\jdk-21.0.7` (the JDK root). If Gradle dependency downloads fail certificate validation, use `JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT"` to use the Windows certificate store.

## Architecture and conventions

- This is a single-module Java Android app. Gradle maps `src/main/java` for Java, `src/main/AndroidManifest.xml` for the manifest, and the repository-root `res/` directory for resources.
- `MainActivity` owns runtime permission handling, classic + BLE discovery, BLE GATT connection/display, characteristic reads/notifications, and media buttons. Keep user-facing text in `res/values/strings.xml` (currently Brazilian Portuguese).
- Media buttons send Android media-key events and adjust `STREAM_MUSIC`; they do not depend on BLE.
- BLE access is read/notification-only. The only descriptor written is the standard CCCD (`0x2902`) used to enable notifications/indications. No verified PEI-P9001 proprietary GATT command protocol is available; do not add device-specific characteristic writes or claim proprietary controls without verified protocol documentation.
- Discovery permissions differ before and after Android 12: Android 8–11 scans request fine location; Android 12+ requests Bluetooth Scan and Connect.

## Versioning, docs, and git

- `version.txt` is the single source of truth for SemVer `X.Y.Z`; Gradle validates it and derives `versionName` and `versionCode = X*10000 + Y*100 + Z`. After each successful build, increment `Z` before committing the next delivered build (`gradlew.bat bumpVersion`).
- Documentation is bilingual with English as default: `README.md` + `README.pt-BR.md`, `docs/NAME.md` + `docs/NAME.pt-BR.md`, and `RELEASE_X.Y.Z.md` + `RELEASE_X.Y.Z.pt-BR.md`. Keep both languages updated.
- Remote is `https://github.com/adrianrb/MyBTAudioController.git` (branch `main`). Use the Windows Git client (`C:\Desenv\git\cmd\git.exe`) to push with the Windows credential helper.

See `AGENTS.md` for the configured Windows paths and conventions.
