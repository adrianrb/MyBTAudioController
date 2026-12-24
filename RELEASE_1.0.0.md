🇺🇸 **English** | 🇧🇷 [Português (Brasil)](RELEASE_1.0.0.pt-BR.md)

# PEI-P9001 Controller 1.0.0

**Tag:** `v1.0.0`  
**Date:** 2026-12-24  
**Platform:** Android 8.0+ (API 26+, `minSdk 26`, `targetSdk 35`)  
**Build:** debug APK

Initial release: a native Java Android controller shell for the Peining
PEI-P9001 earbuds, with Android media controls, classic/BLE discovery, and a
read-only GATT inspector.

## Highlights

- **Media controls** — previous, play/pause, next, volume down, and volume up
  using standard Android media keys and `STREAM_MUSIC` volume.
- **Classic + BLE discovery** — simultaneous 12-second scan, bonded devices
  listed immediately, radio type, pairing state, and RSSI.
- **Target device** — highlights the configured PEI-P9001 MAC
  `41:42:FF:2E:10:54` at the top of the list.
- **Classic pair/ready flow** — requests bonding for unpaired classic devices,
  confirms when a paired device is ready for media controls, and opens system
  Bluetooth settings.
- **BLE GATT inspector** — services and characteristics with UUID and
  properties, readable values in hex, notification/indication activation via
  the standard CCCD (`0x2902`), and connection/disconnection controls.
- **Standard Battery Service** — reads and displays battery percentage when the
  device exposes `0x180F` / `0x2A19`.
- **Android-aware permissions** — fine location on Android 8–11; Bluetooth Scan
  and Connect on Android 12+.
- **Bilingual documentation** — README, technical docs, and release notes in
  English (default) and Brazilian Portuguese.

## Requirements

- Android 8.0 (API 26) or newer with Bluetooth.
- For audio controls, the earbuds must be paired/connected as an Android audio
  device.

## Installation

Download `PEIP9001Controller-debug.apk` from the release assets and install it
on the phone (allow installation from the source used to transfer the file), or
build it locally with `gradlew.bat assembleDebug`.

```bat
adb install -r PEIP9001Controller-debug.apk
```

## Files

- `PEIP9001Controller-debug.apk`
- SHA-256: `f36905aa1e99631a162af43a4745eb5aab5110a04a4990eb2fdc3fdafbbd52aa`

## Version

- `version.txt`: `1.0.0`
- `versionName`: `1.0.0`
- `versionCode`: `10000`

## Known limitations

- BLE is read/notification-only. The app does not write characteristic values
  or implement PEI-P9001 proprietary commands; no verified proprietary UUIDs or
  payloads are available.
- App UI strings are currently in Brazilian Portuguese.
- The debug APK is signed with the local debug key and is not a release-signed
  build.
- No unit or instrumentation tests are present; verification is `assembleDebug`
  and `lintDebug`.
- No license file is included in the repository.

## Documentation

- [README (English)](README.md) / [README (Português)](README.pt-BR.md)
- [Architecture](docs/ARCHITECTURE.md) / [Arquitetura](docs/ARCHITECTURE.pt-BR.md)
- [Build](docs/BUILD.md) / [Build](docs/BUILD.pt-BR.md)
- [User guide](docs/USER_GUIDE.md) / [Guia do usuário](docs/USER_GUIDE.pt-BR.md)
- [BLE protocol status](docs/BLE_PROTOCOL.md) / [Status do protocolo BLE](docs/BLE_PROTOCOL.pt-BR.md)
- [Release process](docs/RELEASE_PROCESS.md) / [Processo de release](docs/RELEASE_PROCESS.pt-BR.md)
