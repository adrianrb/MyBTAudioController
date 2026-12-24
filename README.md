🇺🇸 **English** | 🇧🇷 [Português (Brasil)](README.pt-BR.md)

# PEI-P9001 Controller

A small native Java Android app for controlling Android media playback and
inspecting Bluetooth devices, focused on the **Peining PEI-P9001** earbuds.

- Package: `com.peining.peip9001`
- Android 8.0+ (`minSdk 26`), `targetSdk 35`, `compileSdk 37`
- Current version: **1.0.1** (stored in [`version.txt`](version.txt))
- Target MAC highlighted in scan results: `41:42:FF:2E:10:54`

## Features

- **Media controls** — previous, play/pause, next, volume down, and volume up.
  The app sends standard Android media-key events and adjusts `STREAM_MUSIC`;
  these controls work once Android has connected the earbuds as an audio device.
- **Bluetooth discovery** — starts classic Bluetooth discovery and BLE scanning
  at the same time, lists already-paired devices, shows radio type, pairing
  state, and signal strength, and highlights the configured PEI-P9001 MAC.
- **Classic Bluetooth** — selecting an unpaired classic device requests bonding
  through Android; selecting a paired device reports that media controls are
  ready. A shortcut opens the system Bluetooth settings.
- **BLE GATT inspector** — connect to a BLE device, list its services and
  characteristics with properties, read readable characteristics, display raw
  values as hex, and enable notifications/indications.
- **Standard Battery Service** — when a device exposes the standard BLE Battery
  Service (`0x180F` / `0x2A19`), the app reads and displays the battery percentage.
- **Android-aware permissions** — Android 8–11 asks for fine location for BLE
  scans; Android 12+ asks for `BLUETOOTH_SCAN` and `BLUETOOTH_CONNECT`.

## Important: BLE protocol status

The app **reads and monitors** GATT characteristics but does **not write
characteristic values** and does not claim to change proprietary PEI-P9001
settings. No verified PEI-P9001 proprietary GATT UUIDs or command payloads are
available. The only GATT write performed by the app is the standard Client
Characteristic Configuration descriptor (`0x2902`) used to enable notifications
or indications.

See [docs/BLE_PROTOCOL.md](docs/BLE_PROTOCOL.md) for details.

## Requirements

- Android device running Android 8.0 (API 26) or newer with Bluetooth.
- Windows host for building (or any host with JDK 17+ and the Android SDK):
  - JDK 21 (`C:\Desenv\JDKs\jdk-21.0.7`) — verified on the project host
  - Android SDK (`C:\Desenv\Android\Sdk`)
- The repository includes the Gradle wrapper (Gradle 9.9.4) and uses Android
  Gradle Plugin 9.5.3.

## Build

From the repository root on Windows:

```bat
set JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7
set PATH=%JAVA_HOME%\bin;%PATH%
gradlew.bat assembleDebug
```

From WSL or Linux with Gradle available:

```bash
./gradlew assembleDebug
```

The debug APK is written to:

```text
build/outputs/apk/debug/PEIP9001Controller-debug.apk
```

`local.properties` is machine-specific and ignored by Git; it contains
`sdk.dir=C:\\Desenv\\Android\\Sdk` on the project host. If Gradle dependency
downloads fail certificate validation on Windows, set:

```bat
set JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT
```

More details: [docs/BUILD.md](docs/BUILD.md).

## Testing

The repository includes JVM unit tests (JUnit 4, Robolectric, Mockito) and
on-device instrumentation tests (AndroidX Test, Espresso, UIAutomator):

```bat
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest
```

`connectedDebugAndroidTest` requires a connected Android device with the screen
unlocked. The device tests may enable Bluetooth and change media volume, saving
and restoring state where practical; Bluetooth-dependent tests are skipped when
the device has no Bluetooth adapter.

## Usage

1. Install `PEIP9001Controller-debug.apk` on an Android 8.0+ phone.
2. Pair/connect the earbuds through Android Bluetooth settings so Android routes
   audio to them.
3. Use the media buttons to test previous, play/pause, next, and volume.
4. Grant the requested permission and tap **Buscar Bluetooth** (Scan Bluetooth).
   The scan runs for 12 seconds and lists paired and discovered devices.
5. Tap a classic device to request pairing or confirm it is ready; tap a BLE
   device to connect and inspect its GATT services.
6. Use **Ler** (Read) or **Ativar notificações** (Enable notifications) on
   supported characteristics; tap **Desconectar** to close the GATT connection.

The app UI strings are currently in Brazilian Portuguese
(`res/values/strings.xml`). Full instructions: [docs/USER_GUIDE.md](docs/USER_GUIDE.md).

## Versioning

[`version.txt`](version.txt) is the single source of truth in `X.Y.Z` format.
Gradle validates the format and derives:

- `versionName` = `X.Y.Z`
- `versionCode` = `X*10000 + Y*100 + Z`

Convention: after each successful build, increment `Z` before committing the
next change. The Gradle task below updates `version.txt`:

```bat
gradlew.bat bumpVersion
```

## Project structure

```text
src/main/java/com/peining/peip9001/MainActivity.java   UI, media controls, discovery, GATT
src/main/AndroidManifest.xml                           permissions and app declaration
src/test/java/com/peining/peip9001/                    JUnit, Robolectric and Mockito unit tests
src/androidTest/java/com/peining/peip9001/             AndroidX Test/Espresso instrumented tests
res/                                                   layouts, strings, colors, styles, icon
docs/                                                  bilingual technical documentation
version.txt                                            current app version (X.Y.Z)
build.gradle                                           Android config + version handling
```

## Documentation

All documentation is available in English (default) and Brazilian Portuguese:

| English | Português (Brasil) |
| --- | --- |
| [Documentation index](docs/README.md) | [Índice da documentação](docs/README.pt-BR.md) |
| [Architecture](docs/ARCHITECTURE.md) | [Arquitetura](docs/ARCHITECTURE.pt-BR.md) |
| [Build and environment](docs/BUILD.md) | [Build e ambiente](docs/BUILD.pt-BR.md) |
| [User guide](docs/USER_GUIDE.md) | [Guia do usuário](docs/USER_GUIDE.pt-BR.md) |
| [BLE protocol status](docs/BLE_PROTOCOL.md) | [Status do protocolo BLE](docs/BLE_PROTOCOL.pt-BR.md) |
| [Release process](docs/RELEASE_PROCESS.md) | [Processo de release](docs/RELEASE_PROCESS.pt-BR.md) |
| [Release 1.0.1 notes](RELEASE_1.0.1.md) | [Notas da versão 1.0.1](RELEASE_1.0.1.pt-BR.md) |
| [Release 1.0.0 notes](RELEASE_1.0.0.md) | [Notas da versão 1.0.0](RELEASE_1.0.0.pt-BR.md) |

## License

No license file is currently included in this repository. All rights are
reserved by the repository owner unless a license is added later.
