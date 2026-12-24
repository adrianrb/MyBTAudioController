🇺🇸 **English** | 🇧🇷 [Português (Brasil)](ARCHITECTURE.pt-BR.md)

# Architecture

PEI-P9001 Controller is a single-module, single-activity Android app written in
Java. The app has no third-party runtime dependencies; `build.gradle` declares
third-party libraries only for tests.

## Source layout

```text
src/main/java/com/peining/peip9001/MainActivity.java
    Android activity, UI binding, permissions, media keys, discovery, GATT
src/main/AndroidManifest.xml
    Features, permissions, application and launcher activity
res/layout/activity_main.xml
    ScrollView-based single-screen UI
res/values/strings.xml
    User-facing strings (currently Brazilian Portuguese)
res/values/plurals.xml
    Pluralized "devices found" message
res/values/colors.xml, res/values/styles.xml
    Colors and platform Material Light theme
res/drawable/ic_headphones.xml
    Vector launcher/app icon
src/test/java/com/peining/peip9001/
    JUnit logic tests + Robolectric/Mockito MainActivity tests
src/androidTest/java/com/peining/peip9001/
    AndroidX Test/Espresso on-device tests
```

`build.gradle` intentionally maps `src/main/java` for Java, `res/` at the
repository root for resources, and `src/main/AndroidManifest.xml` for the
manifest.

## MainActivity responsibilities

`MainActivity` extends the platform `android.app.Activity` and owns nearly all
app behavior:

1. **UI setup** — binds buttons, status text, connection text, battery text,
   device list, and GATT list from `res/layout/activity_main.xml`.
2. **Bluetooth initialization** — obtains `BluetoothAdapter` through
   `BluetoothManager`; disables scanning if the device has no Bluetooth.
3. **Permission handling** — requests the runtime permissions required by the
   Android version:
   - Android 8–11 (API 26–30): `ACCESS_FINE_LOCATION` for BLE scanning.
   - Android 12+ (API 31+): `BLUETOOTH_SCAN` (declared with
     `neverForLocation`) and `BLUETOOTH_CONNECT`.
   Legacy `BLUETOOTH` and `BLUETOOTH_ADMIN` are declared with
   `maxSdkVersion="30"`.
4. **Media controls** — calls `AudioManager.adjustStreamVolume` for volume and
   `AudioManager.dispatchMediaKeyEvent` for previous, play/pause, and next.
   These actions do not require a GATT connection.
5. **Discovery** — combines classic Bluetooth discovery
   (`BluetoothAdapter.startDiscovery`) and BLE scanning
   (`BluetoothLeScanner.startScan`), merges results by MAC address in a
   `LinkedHashMap`, includes bonded devices, and stops automatically after
   12 seconds. A `BroadcastReceiver` listens for `ACTION_FOUND` and
   `ACTION_DISCOVERY_FINISHED`; BLE results arrive through `ScanCallback`.
6. **Device list rendering** — creates one button per device showing name, MAC,
   radio type, pairing state, and RSSI when available. The configured target MAC
   (`41:42:FF:2E:10:54`) gets a prefixed name and is inserted at the top.
7. **Device selection** — BLE devices connect through `BluetoothDevice.connectGatt`
   with `TRANSPORT_LE`; unpaired classic devices call `createBond()`; paired
   classic devices show a ready message. The Bluetooth settings button opens
   `Settings.ACTION_BLUETOOTH_SETTINGS`.
8. **GATT inspection** — on service discovery, lists every service and
   characteristic with UUID and properties. Readable characteristics get a
   **Ler** button; notify/indicate characteristics get an **Ativar notificações**
   button that writes the standard CCCD (`0x2902`). Characteristic values are
   shown as uppercase hex bytes. The standard Battery Service (`0x180F`) level
   characteristic (`0x2A19`) updates the battery text as a percentage.
9. **Lifecycle cleanup** — on activity destruction it cancels callbacks, stops
   scans, unregisters the receiver, and closes the GATT connection.

## GATT callback behavior

`BluetoothGattCallback` handles both legacy and Android 13+ callback overloads:

- Connection state changes update the connection label and close GATT on error
  or disconnect.
- Service discovery success renders services and requests the battery level.
- Characteristic reads and notifications update the matching value label.
- Descriptor writes report success or an error code in the status line.

The app never writes characteristic values. See
[BLE_PROTOCOL.md](BLE_PROTOCOL.md).

## Threading

Bluetooth and GATT callbacks arrive on binder threads and post UI updates with
`runOnUiThread`. A `Handler` on the main looper schedules the 12-second scan
stop. There is no background service, worker, or persistence layer.

## Compatibility notes

- Android 13+ (`TIRAMISU`) uses the new character-value callback overloads and
  the `writeDescriptor` return code; older versions use the deprecated byte
  array paths.
- `registerReceiver` uses `Context.RECEIVER_NOT_EXPORTED` on Android 13+.
- `getParcelableExtra` uses the typed overload on Android 13+.
- Verification includes 85 JVM unit tests (`testDebugUnitTest`: pure logic plus
  Robolectric/Mockito `MainActivity` flows) and 9 instrumented tests
  (`connectedDebugAndroidTest`: UI, intents, media/volume, permissions,
  lifecycle, and real Bluetooth scan on an unlocked device), in addition to the
  Gradle build and Android lint.
- `MainActivity` exposes package-private static helpers (`requiredPermissionsForSdk`,
  `propertyNames`, `bytesToHex`) so pure JUnit tests can cover them directly.
