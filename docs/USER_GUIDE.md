🇺🇸 **English** | 🇧🇷 [Português (Brasil)](USER_GUIDE.pt-BR.md)

# User guide

## Requirements

- Android phone running Android 8.0 (API 26) or newer.
- Bluetooth support (classic and/or BLE).
- PEI-P9001 earbuds, or any Bluetooth device you want to scan or inspect.

## Install

Build the APK as described in [BUILD.md](BUILD.md), then install:

```bat
adb install -r build\outputs\apk\debug\PEIP9001Controller-debug.apk
```

The current app interface is in Brazilian Portuguese. Button names below are
shown as they appear in the UI.

## Connect the earbuds for audio

Pair and connect the earbuds through Android's Bluetooth settings. Android must
connect them as an audio device for the media controls to affect playback. The
app's **Configurações de Bluetooth** button opens the system Bluetooth screen.

The media controls do not depend on a BLE GATT connection:

- **Anterior** sends `KEYCODE_MEDIA_PREVIOUS`.
- **Reproduzir / pausar** sends `KEYCODE_MEDIA_PLAY_PAUSE`.
- **Próxima** sends `KEYCODE_MEDIA_NEXT`.
- **Volume −** and **Volume +** adjust the Android `STREAM_MUSIC` volume.

## Permissions

Tap **Buscar Bluetooth** and grant the requested permission:

- **Android 8–11:** fine location (`ACCESS_FINE_LOCATION`) is required by
  Android for BLE scanning.
- **Android 12+:** Bluetooth Scan and Connect (`BLUETOOTH_SCAN`,
  `BLUETOOTH_CONNECT`).

If permission is denied, the status line reports that the permission is
required. Tap the scan button again to request it.

## Scanning devices

1. Tap **Buscar Bluetooth**. If Bluetooth is off, Android asks you to enable it.
2. The app runs classic Bluetooth discovery and BLE scanning together for up to
   12 seconds. Tap **Parar busca** to stop early.
3. Already-paired devices are listed immediately. Discovered devices show their
   name (or "Dispositivo sem nome"), MAC address, radio type, pairing state,
   and RSSI when available.
4. The configured target MAC `41:42:FF:2E:10:54` is highlighted with a
   "Fone PEI-P9001 —" prefix and placed at the top of the list.
5. When the scan ends, the status line shows how many devices were found.

## Device actions

- **Unpaired classic device:** tapping it calls Android's bonding request.
  Confirm pairing in the Android dialog. If the request cannot start, use the
  system Bluetooth settings.
- **Paired classic device:** tapping it reports that the device is paired and
  the media controls are ready.
- **BLE device:** tapping it stops the scan and connects with BLE transport.
  The connection label shows **Conectando…**, then **Conectado; consultando
  serviços…**, then **Conectado**.

## GATT inspector

After connecting to a BLE device, the app lists all services and
characteristics. Each characteristic shows its UUID and properties (for example
`READ`, `NOTIFY`, `INDICATE`).

- **Ler** reads a readable characteristic and displays the value as uppercase
  hexadecimal bytes.
- **Ativar notificações** enables notifications or indications by writing the
  standard CCCD descriptor when the characteristic supports them. Incoming
  values update the displayed value automatically.
- When the device exposes the standard Battery Service, the battery line shows
  **Bateria BLE: NN%**; otherwise it reports that the standard service is not
  available.
- **Desconectar** closes the GATT connection and clears the service list.

## Limitations

- The app does not write characteristic values and cannot change proprietary
  PEI-P9001 earbud settings.
- No verified PEI-P9001 proprietary GATT UUIDs or command payloads are
  implemented.
- Classic Bluetooth discovery and BLE scanning are radio operations; results
  depend on device advertising and Android's Bluetooth stack.
- The app does not persist devices or settings between launches.
- No usage data leaves the device; the app has no network permission.
