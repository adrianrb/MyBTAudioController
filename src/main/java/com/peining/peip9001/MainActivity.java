package com.peining.peip9001;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothStatusCodes;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final int REQUEST_PERMISSIONS = 100;
    private static final int REQUEST_ENABLE_BLUETOOTH = 101;
    private static final long SCAN_DURATION_MS = 12_000L;
    private static final String TARGET_DEVICE_ADDRESS = "41:42:FF:2E:10:54";
    private static final UUID CLIENT_CHARACTERISTIC_CONFIG =
            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_SERVICE =
            UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_LEVEL =
            UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");

    private static final class DeviceInfo {
        private final String address;
        private BluetoothDevice device;
        private String name;
        private boolean foundByBle;
        private boolean foundByClassic;
        private boolean paired;
        private Integer rssi;
        private Button button;

        private DeviceInfo(String address, BluetoothDevice device) {
            this.address = address;
            this.device = device;
        }
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, DeviceInfo> discoveredDevices = new LinkedHashMap<>();
    private final Map<BluetoothGattCharacteristic, TextView> characteristicValues = new LinkedHashMap<>();

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothGatt bluetoothGatt;
    private BluetoothLeScanner bleScanner;
    private AudioManager audioManager;

    private TextView statusText;
    private TextView connectionText;
    private TextView batteryText;
    private LinearLayout deviceList;
    private LinearLayout gattList;
    private Button scanButton;
    private boolean scanning;
    private boolean bleScanning;
    private boolean classicScanning;
    private boolean discoveryReceiverRegistered;

    private final Runnable stopScanTask = this::stopScan;

    private final ScanCallback scanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            BluetoothDevice device = result.getDevice();
            String name = result.getScanRecord() == null
                    ? null
                    : result.getScanRecord().getDeviceName();
            runOnUiThread(() -> addDevice(device, true, false, result.getRssi(), name));
        }

        @Override
        public void onScanFailed(int errorCode) {
            runOnUiThread(() -> {
                bleScanning = false;
                if (classicScanning) {
                    setStatus(getString(R.string.scanning_classic));
                } else {
                    setStatus(getString(R.string.scan_failed, errorCode));
                    finishScanIfDone();
                }
            });
        }
    };

    private final BroadcastReceiver classicDiscoveryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = getBluetoothDevice(intent);
                if (device != null) {
                    int rssi = intent.getShortExtra(
                            BluetoothDevice.EXTRA_RSSI,
                            Short.MIN_VALUE);
                    addDevice(device, false, true, rssi, null);
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                classicScanning = false;
                finishScanIfDone();
            }
        }
    };

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            runOnUiThread(() -> {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    connectionText.setText(getString(R.string.gatt_connection_error, status));
                    closeGatt();
                    return;
                }

                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    connectionText.setText(R.string.connected_discovering);
                    try {
                        if (!hasRequiredPermissions()) {
                            connectionText.setText(R.string.permission_required);
                        } else if (!gatt.discoverServices()) {
                            connectionText.setText(R.string.gatt_discovery_start_failed);
                        }
                    } catch (SecurityException exception) {
                        connectionText.setText(R.string.permission_required);
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    connectionText.setText(R.string.disconnected);
                    batteryText.setText(R.string.battery_unknown);
                    gattList.removeAllViews();
                    characteristicValues.clear();
                    closeGatt();
                }
            });
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            runOnUiThread(() -> {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    connectionText.setText(getString(R.string.gatt_discovery_error, status));
                    return;
                }
                connectionText.setText(R.string.connected);
                showGattServices(gatt);
                readBatteryLevel(gatt);
            });
        }

        @Override
        public void onCharacteristicRead(
                BluetoothGatt gatt,
                BluetoothGattCharacteristic characteristic,
                int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                byte[] value = characteristic.getValue();
                runOnUiThread(() -> updateCharacteristicValue(characteristic, value));
            } else {
                runOnUiThread(() -> setStatus(getString(R.string.read_failed, status)));
            }
        }

        @Override
        public void onCharacteristicRead(
                BluetoothGatt gatt,
                BluetoothGattCharacteristic characteristic,
                byte[] value,
                int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                runOnUiThread(() -> updateCharacteristicValue(characteristic, value));
            } else {
                runOnUiThread(() -> setStatus(getString(R.string.read_failed, status)));
            }
        }

        @Override
        public void onCharacteristicChanged(
                BluetoothGatt gatt,
                BluetoothGattCharacteristic characteristic) {
            byte[] value = characteristic.getValue();
            runOnUiThread(() -> updateCharacteristicValue(characteristic, value));
        }

        @Override
        public void onCharacteristicChanged(
                BluetoothGatt gatt,
                BluetoothGattCharacteristic characteristic,
                byte[] value) {
            runOnUiThread(() -> updateCharacteristicValue(characteristic, value));
        }

        @Override
        public void onDescriptorWrite(
                BluetoothGatt gatt,
                BluetoothGattDescriptor descriptor,
                int status) {
            runOnUiThread(() -> setStatus(
                    status == BluetoothGatt.GATT_SUCCESS
                            ? getString(R.string.notifications_enabled)
                            : getString(R.string.notification_setup_failed, status)));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status_text);
        connectionText = findViewById(R.id.connection_text);
        batteryText = findViewById(R.id.battery_text);
        deviceList = findViewById(R.id.device_list);
        gattList = findViewById(R.id.gatt_list);
        scanButton = findViewById(R.id.scan_button);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        BluetoothManager bluetoothManager =
                (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        if (bluetoothManager != null) {
            bluetoothAdapter = bluetoothManager.getAdapter();
        }

        findViewById(R.id.scan_button).setOnClickListener(view -> onScanPressed());
        findViewById(R.id.disconnect_button).setOnClickListener(view -> disconnect());
        findViewById(R.id.bluetooth_settings_button).setOnClickListener(
                view -> openBluetoothSettings());
        findViewById(R.id.volume_down_button).setOnClickListener(view -> adjustMediaVolume(false));
        findViewById(R.id.volume_up_button).setOnClickListener(view -> adjustMediaVolume(true));
        findViewById(R.id.play_pause_button).setOnClickListener(
                view -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        findViewById(R.id.previous_button).setOnClickListener(
                view -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        findViewById(R.id.next_button).setOnClickListener(
                view -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT));

        if (bluetoothAdapter == null) {
            setStatus(getString(R.string.bluetooth_not_supported));
            scanButton.setEnabled(false);
        }
    }

    private void onScanPressed() {
        if (scanning) {
            stopScan();
            return;
        }
        if (!hasRequiredPermissions()) {
            requestRequiredPermissions();
            return;
        }
        if (bluetoothAdapter == null) {
            setStatus(getString(R.string.bluetooth_not_supported));
            return;
        }
        if (!bluetoothAdapter.isEnabled()) {
            try {
                startActivityForResult(
                        new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),
                        REQUEST_ENABLE_BLUETOOTH);
            } catch (SecurityException exception) {
                setStatus(getString(R.string.permission_required));
            }
            return;
        }
        startScan();
    }

    private boolean hasRequiredPermissions() {
        for (String permission : requiredPermissions()) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private String[] requiredPermissions() {
        return requiredPermissionsForSdk(Build.VERSION.SDK_INT);
    }

    static String[] requiredPermissionsForSdk(int sdkInt) {
        if (sdkInt >= Build.VERSION_CODES.S) {
            return new String[] {
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
            };
        }
        return new String[] { Manifest.permission.ACCESS_FINE_LOCATION };
    }

    private void requestRequiredPermissions() {
        requestPermissions(requiredPermissions(), REQUEST_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_PERMISSIONS) {
            return;
        }
        if (hasRequiredPermissions()) {
            onScanPressed();
        } else {
            setStatus(getString(R.string.permission_required));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BLUETOOTH) {
            if (resultCode == RESULT_OK) {
                startScan();
            } else {
                setStatus(getString(R.string.bluetooth_disabled));
            }
        }
    }

    private void startScan() {
        if (!hasRequiredPermissions()) {
            requestRequiredPermissions();
            return;
        }

        discoveredDevices.clear();
        deviceList.removeAllViews();
        scanning = true;
        try {
            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            for (BluetoothDevice device : pairedDevices) {
                addDevice(device, false, false, null, null);
            }
        } catch (SecurityException exception) {
            setStatus(getString(R.string.permission_required));
        }

        bleScanning = false;
        classicScanning = false;
        try {
            registerClassicDiscoveryReceiver();
            classicScanning = bluetoothAdapter.startDiscovery();
        } catch (SecurityException exception) {
            setStatus(getString(R.string.permission_required));
        }

        try {
            bleScanner = bluetoothAdapter.getBluetoothLeScanner();
            if (bleScanner != null) {
                bleScanner.startScan(scanCallback);
                bleScanning = true;
            }
        } catch (SecurityException | IllegalStateException exception) {
            bleScanner = null;
        }

        if (!classicScanning && !bleScanning) {
            scanning = false;
            unregisterClassicDiscoveryReceiver();
            scanButton.setText(R.string.scan);
            setStatus(getString(R.string.scanner_unavailable));
            return;
        }

        scanButton.setText(R.string.stop_scan);
        setStatus(getString(
                classicScanning && bleScanning
                        ? R.string.scanning_all
                        : classicScanning ? R.string.scanning_classic : R.string.scanning_ble));
        mainHandler.removeCallbacks(stopScanTask);
        mainHandler.postDelayed(stopScanTask, SCAN_DURATION_MS);
    }

    private void stopScan() {
        mainHandler.removeCallbacks(stopScanTask);
        if (bleScanning && bleScanner != null) {
            try {
                bleScanner.stopScan(scanCallback);
            } catch (SecurityException exception) {
                setStatus(getString(R.string.permission_required));
            }
        }
        bleScanning = false;
        if (classicScanning && bluetoothAdapter != null) {
            try {
                bluetoothAdapter.cancelDiscovery();
            } catch (SecurityException exception) {
                setStatus(getString(R.string.permission_required));
            }
        }
        classicScanning = false;
        scanning = false;
        unregisterClassicDiscoveryReceiver();
        if (scanButton != null) {
            scanButton.setText(R.string.scan);
        }
        updateScanSummary();
    }

    private void finishScanIfDone() {
        if (scanning && !bleScanning && !classicScanning) {
            scanning = false;
            mainHandler.removeCallbacks(stopScanTask);
            unregisterClassicDiscoveryReceiver();
            scanButton.setText(R.string.scan);
            updateScanSummary();
        }
    }

    private void updateScanSummary() {
        if (discoveredDevices.isEmpty()) {
            setStatus(getString(R.string.no_devices_found));
        } else {
            int count = discoveredDevices.size();
            setStatus(getResources().getQuantityString(
                    R.plurals.devices_found,
                    count,
                    count));
        }
    }

    private void registerClassicDiscoveryReceiver() {
        if (discoveryReceiverRegistered) {
            return;
        }
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                    classicDiscoveryReceiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(classicDiscoveryReceiver, filter);
        }
        discoveryReceiverRegistered = true;
    }

    private void unregisterClassicDiscoveryReceiver() {
        if (discoveryReceiverRegistered) {
            unregisterReceiver(classicDiscoveryReceiver);
            discoveryReceiverRegistered = false;
        }
    }

    private BluetoothDevice getBluetoothDevice(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(
                    BluetoothDevice.EXTRA_DEVICE,
                    BluetoothDevice.class);
        }
        return intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
    }

    private void addDevice(
            BluetoothDevice device,
            boolean foundByBle,
            boolean foundByClassic,
            Integer rssi,
            String advertisedName) {
        if (!scanning || device == null) {
            return;
        }
        String address;
        try {
            address = device.getAddress();
        } catch (SecurityException exception) {
            setStatus(getString(R.string.permission_required));
            return;
        }
        DeviceInfo info = discoveredDevices.get(address);
        boolean isNew = info == null;
        if (isNew) {
            info = new DeviceInfo(address, device);
            discoveredDevices.put(address, info);
        } else {
            info.device = device;
        }
        boolean changed = isNew;
        if (foundByBle && !info.foundByBle) {
            info.foundByBle = true;
            changed = true;
        }
        if (foundByClassic && !info.foundByClassic) {
            info.foundByClassic = true;
            changed = true;
        }

        boolean paired;
        try {
            paired = device.getBondState() == BluetoothDevice.BOND_BONDED;
        } catch (SecurityException exception) {
            paired = false;
        }
        if (paired != info.paired) {
            info.paired = paired;
            changed = true;
        }

        String name = advertisedName;
        if (name == null || name.trim().isEmpty()) {
            try {
                name = device.getName();
            } catch (SecurityException exception) {
                name = null;
            }
        }
        if (name != null && !name.trim().isEmpty() && !name.equals(info.name)) {
            info.name = name;
            changed = true;
        }
        if (rssi != null && rssi != Short.MIN_VALUE
                && (info.rssi == null || Math.abs(info.rssi - rssi) >= 5)) {
            info.rssi = rssi;
            changed = true;
        }
        if (changed) {
            renderDevice(info);
        }
    }

    private void renderDevice(DeviceInfo info) {
        String name = info.name == null
                ? getString(R.string.unnamed_device)
                : info.name;
        if (TARGET_DEVICE_ADDRESS.equalsIgnoreCase(info.address)) {
            name = getString(R.string.target_device_name, name);
        }

        String radioType;
        if (info.foundByBle && info.foundByClassic) {
            radioType = getString(R.string.device_type_both);
        } else if (info.foundByBle) {
            radioType = getString(R.string.device_type_ble);
        } else if (info.foundByClassic) {
            radioType = getString(R.string.device_type_classic);
        } else {
            radioType = getString(R.string.device_type_paired);
        }
        String pairedState = getString(
                info.paired ? R.string.device_paired : R.string.device_not_paired);
        String signal = info.rssi == null
                ? ""
                : getString(R.string.signal_strength, info.rssi);
        String label = getString(
                R.string.device_details,
                name,
                info.address,
                radioType,
                pairedState,
                signal);

        if (info.button == null) {
            info.button = new Button(this);
            info.button.setAllCaps(false);
            info.button.setOnClickListener(view -> onDeviceSelected(info));
            int position = TARGET_DEVICE_ADDRESS.equalsIgnoreCase(info.address) ? 0 : -1;
            deviceList.addView(info.button, position);
        }
        info.button.setText(label);
    }

    private void onDeviceSelected(DeviceInfo info) {
        stopScan();
        if (info.foundByBle) {
            connectToDevice(info.device);
        } else if (info.paired) {
            connectionText.setText(R.string.classic_device_paired);
            setStatus(getString(R.string.classic_media_controls_ready, info.name));
        } else {
            try {
                boolean pairingStarted = info.device.createBond();
                setStatus(getString(
                        pairingStarted
                                ? R.string.pairing_requested
                                : R.string.pairing_not_started,
                        info.name));
            } catch (SecurityException exception) {
                setStatus(getString(R.string.permission_required));
            }
        }
    }

    private void openBluetoothSettings() {
        stopScan();
        startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
    }

    private void connectToDevice(BluetoothDevice device) {
        stopScan();
        closeGatt();
        if (!hasRequiredPermissions()) {
            requestRequiredPermissions();
            return;
        }
        try {
            connectionText.setText(R.string.connecting);
            gattList.removeAllViews();
            characteristicValues.clear();
            bluetoothGatt = device.connectGatt(
                    this,
                    false,
                    gattCallback,
                    BluetoothDevice.TRANSPORT_LE);
            if (bluetoothGatt == null) {
                connectionText.setText(R.string.connection_start_failed);
            }
        } catch (SecurityException exception) {
            connectionText.setText(R.string.permission_required);
        }
    }

    private void disconnect() {
        closeGatt();
        connectionText.setText(R.string.disconnected);
        batteryText.setText(R.string.battery_unknown);
        gattList.removeAllViews();
        characteristicValues.clear();
    }

    private void closeGatt() {
        if (bluetoothGatt == null) {
            return;
        }
        try {
            bluetoothGatt.disconnect();
            bluetoothGatt.close();
        } catch (SecurityException exception) {
            setStatus(getString(R.string.permission_required));
        } finally {
            bluetoothGatt = null;
        }
    }

    private void showGattServices(BluetoothGatt gatt) {
        gattList.removeAllViews();
        characteristicValues.clear();

        List<BluetoothGattService> services = gatt.getServices();
        if (services.isEmpty()) {
            addMessage(gattList, getString(R.string.no_gatt_services));
            return;
        }

        for (BluetoothGattService service : services) {
            TextView serviceTitle = new TextView(this);
            serviceTitle.setText(getString(R.string.service_uuid, service.getUuid()));
            serviceTitle.setTextAppearance(this, android.R.style.TextAppearance_Material_Subhead);
            serviceTitle.setPadding(0, dp(14), 0, dp(4));
            gattList.addView(serviceTitle);

            for (BluetoothGattCharacteristic characteristic : service.getCharacteristics()) {
                addCharacteristic(gatt, characteristic);
            }
        }
    }

    private void addCharacteristic(
            BluetoothGatt gatt,
            BluetoothGattCharacteristic characteristic) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(8), dp(6), dp(8), dp(8));

        TextView details = new TextView(this);
        details.setText(getString(
                R.string.characteristic_details,
                characteristic.getUuid(),
                propertyNames(characteristic.getProperties())));
        row.addView(details);

        TextView value = new TextView(this);
        value.setText(R.string.value_not_read);
        row.addView(value);
        characteristicValues.put(characteristic, value);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        if (hasProperty(characteristic, BluetoothGattCharacteristic.PROPERTY_READ)) {
            Button readButton = new Button(this);
            readButton.setAllCaps(false);
            readButton.setText(R.string.read);
            readButton.setOnClickListener(view -> readCharacteristic(gatt, characteristic));
            actions.addView(readButton);
        }
        if (hasProperty(characteristic, BluetoothGattCharacteristic.PROPERTY_NOTIFY)
                || hasProperty(characteristic, BluetoothGattCharacteristic.PROPERTY_INDICATE)) {
            Button notifyButton = new Button(this);
            notifyButton.setAllCaps(false);
            notifyButton.setText(R.string.enable_notifications);
            notifyButton.setOnClickListener(
                    view -> enableNotifications(gatt, characteristic));
            actions.addView(notifyButton);
        }
        if (actions.getChildCount() > 0) {
            row.addView(actions);
        }

        View divider = new View(this);
        divider.setBackgroundColor(getColor(R.color.divider));
        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        gattList.addView(row);
        gattList.addView(divider, dividerParams);
    }

    private void readBatteryLevel(BluetoothGatt gatt) {
        BluetoothGattService service = gatt.getService(BATTERY_SERVICE);
        BluetoothGattCharacteristic characteristic =
                service == null ? null : service.getCharacteristic(BATTERY_LEVEL);
        if (characteristic != null
                && hasProperty(characteristic, BluetoothGattCharacteristic.PROPERTY_READ)) {
            readCharacteristic(gatt, characteristic);
        } else {
            batteryText.setText(R.string.battery_unavailable);
        }
    }

    private void readCharacteristic(
            BluetoothGatt gatt,
            BluetoothGattCharacteristic characteristic) {
        try {
            if (!gatt.readCharacteristic(characteristic)) {
                setStatus(getString(R.string.operation_rejected, -1));
            }
        } catch (SecurityException exception) {
            setStatus(getString(R.string.permission_required));
        }
    }

    private void enableNotifications(
            BluetoothGatt gatt,
            BluetoothGattCharacteristic characteristic) {
        BluetoothGattDescriptor descriptor =
                characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG);
        if (descriptor == null) {
            setStatus(getString(R.string.notifications_unavailable));
            return;
        }

        boolean indicate = hasProperty(
                characteristic,
                BluetoothGattCharacteristic.PROPERTY_INDICATE)
                && !hasProperty(characteristic, BluetoothGattCharacteristic.PROPERTY_NOTIFY);
        byte[] descriptorValue = indicate
                ? BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                : BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE;
        try {
            if (!gatt.setCharacteristicNotification(characteristic, true)) {
                setStatus(getString(R.string.notifications_unavailable));
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                int result = gatt.writeDescriptor(descriptor, descriptorValue);
                if (result != BluetoothStatusCodes.SUCCESS) {
                    setStatus(getString(R.string.operation_rejected, result));
                }
            } else {
                descriptor.setValue(descriptorValue);
                if (!gatt.writeDescriptor(descriptor)) {
                    setStatus(getString(R.string.notifications_unavailable));
                }
            }
        } catch (SecurityException exception) {
            setStatus(getString(R.string.permission_required));
        }
    }

    private void updateCharacteristicValue(
            BluetoothGattCharacteristic characteristic,
            byte[] value) {
        TextView valueView = characteristicValues.get(characteristic);
        if (valueView != null) {
            valueView.setText(getString(R.string.characteristic_value, bytesToHex(value)));
        }
        if (BATTERY_LEVEL.equals(characteristic.getUuid()) && value != null && value.length > 0) {
            int percentage = value[0] & 0xff;
            batteryText.setText(getString(R.string.battery_level, percentage));
        }
    }

    private void adjustMediaVolume(boolean increase) {
        if (audioManager == null) {
            return;
        }
        audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                increase ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI);
    }

    private void dispatchMediaKey(int keyCode) {
        if (audioManager == null) {
            return;
        }
        long now = System.currentTimeMillis();
        audioManager.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
        audioManager.dispatchMediaKeyEvent(new KeyEvent(
                now,
                System.currentTimeMillis(),
                KeyEvent.ACTION_UP,
                keyCode,
                0));
    }

    private void addMessage(LinearLayout parent, String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setPadding(0, dp(8), 0, dp(8));
        parent.addView(text);
    }

    private void setStatus(String message) {
        if (statusText != null) {
            statusText.setText(message);
        }
    }

    private static boolean hasProperty(
            BluetoothGattCharacteristic characteristic,
            int property) {
        return (characteristic.getProperties() & property) != 0;
    }

    static String propertyNames(int properties) {
        List<String> names = new ArrayList<>();
        if ((properties & BluetoothGattCharacteristic.PROPERTY_READ) != 0) names.add("READ");
        if ((properties & BluetoothGattCharacteristic.PROPERTY_WRITE) != 0) names.add("WRITE");
        if ((properties & BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
            names.add("WRITE_NO_RESPONSE");
        }
        if ((properties & BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0) names.add("NOTIFY");
        if ((properties & BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0) names.add("INDICATE");
        if ((properties & BluetoothGattCharacteristic.PROPERTY_BROADCAST) != 0) {
            names.add("BROADCAST");
        }
        if ((properties & BluetoothGattCharacteristic.PROPERTY_SIGNED_WRITE) != 0) {
            names.add("SIGNED_WRITE");
        }
        return names.isEmpty() ? "—" : String.join(", ", names);
    }

    static String bytesToHex(byte[] value) {
        if (value == null || value.length == 0) {
            return "—";
        }
        StringBuilder text = new StringBuilder();
        for (byte item : value) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(String.format("%02X", item & 0xff));
        }
        return text.toString();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacks(stopScanTask);
        if (scanning) {
            stopScan();
        }
        unregisterClassicDiscoveryReceiver();
        closeGatt();
        super.onDestroy();
    }
}
