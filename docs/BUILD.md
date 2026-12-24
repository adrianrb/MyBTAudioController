🇺🇸 **English** | 🇧🇷 [Português (Brasil)](BUILD.pt-BR.md)

# Build and environment

## Toolchain

| Tool | Version / path |
| --- | --- |
| Android Gradle Plugin | 9.5.3 |
| Gradle wrapper | 9.9.4 |
| Java source/target | Java 17 |
| compileSdk / targetSdk / minSdk | 37 / 35 / 26 |
| Verified JDK on project host | `C:\Desenv\JDKs\jdk-21.0.7` |
| Android SDK on project host | `C:\Desenv\Android\Sdk` |
| Windows JDK root | `JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7` |

AGP installs Android SDK Platform 37 automatically when the SDK license is
accepted, as configured on the project host.

## Configure the Windows host

In `cmd.exe`, from the repository root:

```bat
cd /d C:\Desenv\_Projetos\Java\MyBTAudioController
set JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7
set PATH=%JAVA_HOME%\bin;%PATH%
```

If the SDK is not detected, create `local.properties` (ignored by Git):

```properties
sdk.dir=C\:\\Desenv\\Android\\Sdk
```

If Gradle dependency downloads fail certificate validation, use the Windows
certificate store:

```bat
set JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT
```

## Build commands

```bat
gradlew.bat assembleDebug
gradlew.bat lintDebug
```

From WSL/Linux with Gradle tooling available:

```bash
./gradlew assembleDebug
./gradlew lintDebug
```

Build output:

```text
build/outputs/apk/debug/PEIP9001Controller-debug.apk
```

`build/` is ignored by Git. Run JVM unit tests and on-device instrumentation
tests with:

```bat
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest
```

- `src/test` contains JUnit 4 + Robolectric + Mockito tests (pure logic and
  `MainActivity` with simulated Android framework/Bluetooth objects).
- `src/androidTest` contains AndroidX Test/Espresso/UIAutomator tests that need
  a connected Android device with the screen unlocked. Instrumentation tests
  may enable Bluetooth and change `STREAM_MUSIC` volume, restoring state where
  practical.
- Both test source sets run on this host with `gradlew.bat` and a connected
  moto g14 (Android 14) device.

## Version handling

`version.txt` at the repository root is the single source of truth in `X.Y.Z`
(SemVer) format. `build.gradle`:

1. Reads and trims `version.txt`.
2. Fails the build if the content is not `\d+\.\d+\.\d+`.
3. Sets `versionName` to the file contents.
4. Sets `versionCode` to `X*10000 + Y*100 + Z`.

After a successful build, increment the patch number (`Z`) before committing
the next delivered build. The `bumpVersion` task updates `version.txt`:

```bat
gradlew.bat bumpVersion
```

## Key Gradle configuration

- `sourceSets.main` maps `src/main/java`, root `res/`, and
  `src/main/AndroidManifest.xml`.
- `compileOptions` sets Java 17 compatibility.
- The app has no third-party runtime dependencies.
- Test-only dependencies:
  - `testImplementation`: JUnit 4.13.2, Robolectric 4.18.1, Mockito 5.25.0.
  - `androidTestImplementation`: AndroidX Test ext JUnit 1.3.0, runner/rules
    1.7.0, Espresso core/intents 3.7.0, UIAutomator 2.4.1.
- `defaultConfig.testInstrumentationRunner` is
  `androidx.test.runner.AndroidJUnitRunner`;
  `testOptions.unitTests.includeAndroidResources = true`.

## Installing on a device

With Android platform-tools available:

```bat
adb install -r build\outputs\apk\debug\PEIP9001Controller-debug.apk
```

The debug APK is signed with the local debug key, not a release key.
