🇺🇸 **English** | 🇧🇷 [Português (Brasil)](BLE_PROTOCOL.pt-BR.md)

# BLE protocol status

## Summary

No verified PEI-P9001 proprietary GATT UUIDs, command opcodes, payload formats,
or expected responses are currently available. The app is therefore a **GATT
inspector**, not a proprietary configuration tool.

It does **not**:

- write arbitrary characteristic values;
- send PEI-P9001 vendor commands;
- claim to change equalizer, ANC, game mode, or other earbud settings.

## What the app does

1. Connects to a selected BLE device with `BluetoothDevice.TRANSPORT_LE`.
2. Discovers and displays all GATT services and characteristics with their UUIDs
   and properties.
3. Reads readable characteristics on request and displays the raw value as
   uppercase hex bytes.
4. Subscribes to notifications or indications on supported characteristics.
   This writes only the standard **Client Characteristic Configuration
   Descriptor** (`00002902-0000-1000-8000-00805f9b34fb`), which is the standard
   BLE enable/disable mechanism.
5. If the device exposes the standard **Battery Service**
   (`0000180f-0000-1000-8000-00805f9b34fb`) with a readable **Battery Level**
   characteristic (`00002a19-0000-1000-8000-00805f9b34fb`), shows the battery
   percentage from the first byte.

Standard UUIDs used by the app:

| Purpose | UUID |
| --- | --- |
| Battery Service | `0000180f-0000-1000-8000-00805f9b34fb` |
| Battery Level | `00002a19-0000-1000-8000-00805f9b34fb` |
| Client Characteristic Configuration Descriptor | `00002902-0000-1000-8000-00805f9b34fb` |

## Target device

The supplied PEI-P9001 MAC address `41:42:FF:2E:10:54` is used only to
highlight and prioritize that device in scan results. It does not enable any
device-specific protocol.

## Adding device-specific controls

To add documented PEI-P9001 controls in the future:

1. Obtain the manufacturer's documentation or a verified capture describing the
   service/characteristic UUIDs, allowed values, write type
   (write or write-without-response), and expected responses.
2. Implement only the documented commands and error handling.
3. Update both language versions of the documentation.
4. Test on a physical PEI-P9001 and record the observed behavior.

Do not invent UUIDs, payloads, or features without verified protocol
information.
