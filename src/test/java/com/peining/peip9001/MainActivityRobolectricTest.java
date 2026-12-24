package com.peining.peip9001;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothStatusCodes;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowLooper;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MainActivityRobolectricTest {

    private static final String TARGET_MAC = "41:42:FF:2E:10:54";
    private static final UUID CCCD = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_SERVICE =
            UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_LEVEL =
            UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");
    private static final UUID CUSTOM_SERVICE =
            UUID.fromString("12345678-1234-5678-1234-56789abcdef0");
    private static final UUID CUSTOM_CHARACTERISTIC =
            UUID.fromString("12345678-1234-5678-1234-56789abcdef1");

    private MainActivity activity;
    private AudioManager audioManager;
    private BluetoothAdapter adapter;
    private BluetoothLeScanner scanner;

    @Before
    public void setUp() {
        activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        grantPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);
        audioManager = mock(AudioManager.class);
        setField(activity, "audioManager", audioManager);
        adapter = mock(BluetoothAdapter.class);
        scanner = mock(BluetoothLeScanner.class);
        setField(activity, "bluetoothAdapter", adapter);
    }

    // ---------------------------------------------------------------- UI / media

    @Test
    public void launch_showsDefaultUiState() {
        assertEquals(activity.getString(R.string.ready), viewText(R.id.status_text));
        assertEquals(activity.getString(R.string.disconnected), viewText(R.id.connection_text));
        assertEquals(activity.getString(R.string.battery_unknown), viewText(R.id.battery_text));
        assertEquals(activity.getString(R.string.scan), button(R.id.scan_button).getText().toString());
        assertEquals(activity.getString(R.string.disconnect),
                button(R.id.disconnect_button).getText().toString());
        assertEquals(activity.getString(R.string.play_pause),
                button(R.id.play_pause_button).getText().toString());
        assertEquals(activity.getString(R.string.previous),
                button(R.id.previous_button).getText().toString());
        assertEquals(activity.getString(R.string.next),
                button(R.id.next_button).getText().toString());
        assertEquals(activity.getString(R.string.volume_down),
                button(R.id.volume_down_button).getText().toString());
        assertEquals(activity.getString(R.string.volume_up),
                button(R.id.volume_up_button).getText().toString());
        assertEquals(0, deviceList().getChildCount());
        assertEquals(0, gattList().getChildCount());
    }

    @Test
    public void mediaButtons_dispatchPreviousPlayPauseAndNextKeys() {
        button(R.id.previous_button).performClick();
        button(R.id.play_pause_button).performClick();
        button(R.id.next_button).performClick();

        ArgumentCaptor<KeyEvent> events = ArgumentCaptor.forClass(KeyEvent.class);
        verify(audioManager, times(6)).dispatchMediaKeyEvent(events.capture());

        assertKeyEvents(events.getAllValues().subList(0, 2), KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        assertKeyEvents(events.getAllValues().subList(2, 4), KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        assertKeyEvents(events.getAllValues().subList(4, 6), KeyEvent.KEYCODE_MEDIA_NEXT);
    }

    private static void assertKeyEvents(java.util.List<KeyEvent> events, int keyCode) {
        assertEquals(2, events.size());
        assertEquals(keyCode, events.get(0).getKeyCode());
        assertEquals(KeyEvent.ACTION_DOWN, events.get(0).getAction());
        assertEquals(keyCode, events.get(1).getKeyCode());
        assertEquals(KeyEvent.ACTION_UP, events.get(1).getAction());
        assertTrue(events.get(0).getDownTime() <= events.get(0).getEventTime());
        assertTrue(events.get(1).getEventTime() >= events.get(0).getEventTime());
    }

    @Test
    public void volumeButtons_adjustStreamMusic() {
        button(R.id.volume_down_button).performClick();
        button(R.id.volume_up_button).performClick();

        verify(audioManager).adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI);
        verify(audioManager).adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_RAISE,
                AudioManager.FLAG_SHOW_UI);
    }

    @Test
    public void mediaAndVolumeButtons_withNullAudioManager_doNotCrash() {
        setField(activity, "audioManager", null);

        button(R.id.previous_button).performClick();
        button(R.id.play_pause_button).performClick();
        button(R.id.next_button).performClick();
        button(R.id.volume_down_button).performClick();
        button(R.id.volume_up_button).performClick();

        assertEquals(activity.getString(R.string.ready), viewText(R.id.status_text));
    }

    // ------------------------------------------------------------ permissions

    @Test
    public void scanWithoutPermissions_requestsRequiredPermissions() {
        denyPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);

        button(R.id.scan_button).performClick();

        ShadowActivity.PermissionsRequest request =
                Shadows.shadowOf(activity).getLastRequestedPermission();
        assertNotNull(request);
        assertEquals(100, request.requestCode);
        assertTrue(Arrays.asList(request.requestedPermissions)
                .contains(Manifest.permission.BLUETOOTH_SCAN));
        assertTrue(Arrays.asList(request.requestedPermissions)
                .contains(Manifest.permission.BLUETOOTH_CONNECT));
        verify(adapter, never()).startDiscovery();
        verify(scanner, never()).startScan(any(ScanCallback.class));
    }

    @Test
    public void permissionResultDenied_showsPermissionRequired() {
        denyPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);

        activity.onRequestPermissionsResult(
                100,
                new String[] {
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                },
                new int[] {
                        PackageManager.PERMISSION_DENIED,
                        PackageManager.PERMISSION_DENIED
                });

        assertEquals(activity.getString(R.string.permission_required), viewText(R.id.status_text));
    }

    @Test
    public void permissionResultGranted_startsScan() {
        configureBothRadios(true, true, true);
        grantPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);

        activity.onRequestPermissionsResult(
                100,
                new String[] {
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                },
                new int[] {
                        PackageManager.PERMISSION_GRANTED,
                        PackageManager.PERMISSION_GRANTED
                });

        verify(adapter).startDiscovery();
        verify(scanner).startScan(any(ScanCallback.class));
        assertEquals(activity.getString(R.string.scanning_all), viewText(R.id.status_text));
    }

    @Test
    public void permissionResult_wrongRequestCode_isIgnored() {
        activity.onRequestPermissionsResult(
                999,
                new String[] { Manifest.permission.BLUETOOTH_SCAN },
                new int[] { PackageManager.PERMISSION_DENIED });

        assertEquals(activity.getString(R.string.ready), viewText(R.id.status_text));
    }

    // ---------------------------------------------------------------- Bluetooth

    @Test
    public void bluetoothUnsupported_scanShowsUnsupportedMessage() {
        setField(activity, "bluetoothAdapter", null);

        button(R.id.scan_button).performClick();

        assertEquals(activity.getString(R.string.bluetooth_not_supported),
                viewText(R.id.status_text));
    }

    @Test
    public void bluetoothDisabled_requestsEnableAndHandlesResult() {
        when(adapter.isEnabled()).thenReturn(false);

        button(R.id.scan_button).performClick();

        ShadowActivity.IntentForResult request =
                Shadows.shadowOf(activity).getNextStartedActivityForResult();
        assertNotNull(request);
        assertEquals(101, request.requestCode);
        assertEquals(BluetoothAdapter.ACTION_REQUEST_ENABLE, request.intent.getAction());
        verify(adapter, never()).startDiscovery();

        configureBothRadios(true, true, true);
        activity.onActivityResult(101, Activity.RESULT_OK, null);
        verify(adapter).startDiscovery();
        verify(scanner).startScan(any(ScanCallback.class));
    }

    @Test
    public void bluetoothEnableCanceled_showsDisabledMessage() {
        activity.onActivityResult(101, Activity.RESULT_CANCELED, null);
        assertEquals(activity.getString(R.string.bluetooth_disabled), viewText(R.id.status_text));
        verify(adapter, never()).startDiscovery();
    }

    @Test
    public void bluetoothEnable_wrongRequestCode_isIgnored() {
        activity.onActivityResult(999, Activity.RESULT_OK, null);
        assertEquals(activity.getString(R.string.ready), viewText(R.id.status_text));
    }

    // ---------------------------------------------------------------- scanning

    @Test
    public void scan_bothRadios_startsClassicAndBle() {
        configureBothRadios(true, true, true);

        button(R.id.scan_button).performClick();

        verify(adapter).startDiscovery();
        verify(scanner).startScan(any(ScanCallback.class));
        assertEquals(activity.getString(R.string.scanning_all), viewText(R.id.status_text));
        assertEquals(activity.getString(R.string.stop_scan),
                button(R.id.scan_button).getText().toString());
        assertTrue((Boolean) getField(activity, "scanning"));
        assertTrue((Boolean) getField(activity, "classicScanning"));
        assertTrue((Boolean) getField(activity, "bleScanning"));
    }

    @Test
    public void scan_classicOnly_showsClassicStatus() {
        configureBothRadios(true, false, true);

        button(R.id.scan_button).performClick();

        verify(adapter).startDiscovery();
        assertEquals(activity.getString(R.string.scanning_classic), viewText(R.id.status_text));
        assertTrue((Boolean) getField(activity, "classicScanning"));
        assertFalse((Boolean) getField(activity, "bleScanning"));
    }

    @Test
    public void scan_bleOnly_showsBleStatus() {
        configureBothRadios(false, true, true);

        button(R.id.scan_button).performClick();

        verify(scanner).startScan(any(ScanCallback.class));
        assertEquals(activity.getString(R.string.scanning_ble), viewText(R.id.status_text));
        assertFalse((Boolean) getField(activity, "classicScanning"));
        assertTrue((Boolean) getField(activity, "bleScanning"));
    }

    @Test
    public void scan_noRadioAvailable_showsScannerUnavailable() {
        configureBothRadios(false, false, true);

        button(R.id.scan_button).performClick();

        assertEquals(activity.getString(R.string.scanner_unavailable), viewText(R.id.status_text));
        assertEquals(activity.getString(R.string.scan),
                button(R.id.scan_button).getText().toString());
        assertFalse((Boolean) getField(activity, "scanning"));
        assertFalse((Boolean) getField(activity, "discoveryReceiverRegistered"));
    }

    @Test
    public void stopScan_manual_stopsBothAndShowsEmptySummary() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        button(R.id.scan_button).performClick();

        verify(scanner).stopScan(callback.getValue());
        verify(adapter).cancelDiscovery();
        assertEquals(activity.getString(R.string.scan),
                button(R.id.scan_button).getText().toString());
        assertEquals(activity.getString(R.string.no_devices_found), viewText(R.id.status_text));
        assertFalse((Boolean) getField(activity, "scanning"));
        assertFalse((Boolean) getField(activity, "discoveryReceiverRegistered"));
    }

    @Test
    public void stopScan_calledTwice_isSafe() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        button(R.id.scan_button).performClick();
        invoke(activity, "stopScan", new Class<?>[0]);

        assertEquals(activity.getString(R.string.no_devices_found), viewText(R.id.status_text));
    }

    @Test
    public void scan_autoStopsAfterTwelveSeconds() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        ShadowLooper mainLooper = Shadows.shadowOf(Looper.getMainLooper());
        mainLooper.idleFor(Duration.ofMillis(11_999));
        assertEquals(activity.getString(R.string.stop_scan),
                button(R.id.scan_button).getText().toString());
        assertTrue((Boolean) getField(activity, "scanning"));

        mainLooper.idleFor(Duration.ofMillis(1));
        assertEquals(activity.getString(R.string.scan),
                button(R.id.scan_button).getText().toString());
        assertEquals(activity.getString(R.string.no_devices_found), viewText(R.id.status_text));
        assertFalse((Boolean) getField(activity, "scanning"));
        verify(scanner).stopScan(callback.getValue());
        verify(adapter).cancelDiscovery();
    }

    @Test
    public void scan_summary_usesPluralizedDeviceCount() {
        configureBothRadios(true, true, true);
        BluetoothDevice first = device("11:11:11:11:11:11", "First", BluetoothDevice.BOND_BONDED);
        BluetoothDevice second = device("22:22:22:22:22:22", "Second", BluetoothDevice.BOND_BONDED);
        when(adapter.getBondedDevices()).thenReturn(new LinkedHashSet<>(Arrays.asList(first, second)));

        button(R.id.scan_button).performClick();
        button(R.id.scan_button).performClick();

        assertEquals("2 dispositivos encontrados.", viewText(R.id.status_text));
    }

    @Test
    public void scan_singleDeviceSummaryUsesSingular() {
        configureBothRadios(true, true, true);
        BluetoothDevice only = device("11:11:11:11:11:11", "Only", BluetoothDevice.BOND_BONDED);
        when(adapter.getBondedDevices()).thenReturn(Collections.singleton(only));

        button(R.id.scan_button).performClick();
        button(R.id.scan_button).performClick();

        assertEquals("1 dispositivo encontrado.", viewText(R.id.status_text));
    }

    @Test
    public void scan_listsBondedDevicesImmediately() {
        configureBothRadios(true, true, true);
        BluetoothDevice bonded = device("11:11:11:11:11:11", "Paired Buds",
                BluetoothDevice.BOND_BONDED);
        when(adapter.getBondedDevices()).thenReturn(Collections.singleton(bonded));

        button(R.id.scan_button).performClick();

        assertEquals(1, deviceList().getChildCount());
        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains("Paired Buds"));
        assertTrue(label.contains("11:11:11:11:11:11"));
        assertTrue(label.contains(activity.getString(R.string.device_type_paired)));
        assertTrue(label.contains(activity.getString(R.string.device_paired)));
        assertFalse(label.contains("Sinal:"));
    }

    @Test
    public void scan_targetMacIsHighlightedAndPlacedFirst() {
        configureBothRadios(true, true, true);
        BluetoothDevice other = device("11:11:11:11:11:11", "Other",
                BluetoothDevice.BOND_BONDED);
        BluetoothDevice target = device(TARGET_MAC, "PEI-P9001", BluetoothDevice.BOND_BONDED);
        Set<BluetoothDevice> devices = new HashSet<>();
        devices.add(other);
        devices.add(target);
        when(adapter.getBondedDevices()).thenReturn(devices);

        button(R.id.scan_button).performClick();

        assertEquals(2, deviceList().getChildCount());
        String targetLabel = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(targetLabel.contains("Fone PEI-P9001 — PEI-P9001"));
        assertTrue(targetLabel.contains(TARGET_MAC));
        String otherLabel = ((Button) deviceList().getChildAt(1)).getText().toString();
        assertFalse(otherLabel.contains("Fone PEI-P9001"));
    }

    @Test
    public void bleScanResult_showsNameRadioTypePairStateAndRssi() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        BluetoothDevice device = device("AA:BB:CC:DD:EE:FF", null, BluetoothDevice.BOND_NONE);
        ScanRecord record = mock(ScanRecord.class);
        when(record.getDeviceName()).thenReturn("BLE Buds");
        ScanResult result = mock(ScanResult.class);
        when(result.getDevice()).thenReturn(device);
        when(result.getScanRecord()).thenReturn(record);
        when(result.getRssi()).thenReturn(-55);

        callback.getValue().onScanResult(0, result);

        assertEquals(1, deviceList().getChildCount());
        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains("BLE Buds"));
        assertTrue(label.contains("AA:BB:CC:DD:EE:FF"));
        assertTrue(label.contains(activity.getString(R.string.device_type_ble)));
        assertTrue(label.contains(activity.getString(R.string.device_not_paired)));
        assertTrue(label.contains("Sinal: -55 dBm"));
    }

    @Test
    public void bleScanResult_withoutScanRecord_usesDeviceName() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        BluetoothDevice device = device("AA:BB:CC:DD:EE:FF", "Fallback Name",
                BluetoothDevice.BOND_NONE);
        ScanResult result = mock(ScanResult.class);
        when(result.getDevice()).thenReturn(device);
        when(result.getScanRecord()).thenReturn(null);
        when(result.getRssi()).thenReturn(-100);

        callback.getValue().onScanResult(0, result);

        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains("Fallback Name"));
        assertTrue(label.contains("Sinal: -100 dBm"));
    }

    @Test
    public void bleScanResult_withoutName_usesUnnamedLabel() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        BluetoothDevice device = device("AA:BB:CC:DD:EE:FF", "  ",
                BluetoothDevice.BOND_NONE);
        ScanResult result = mock(ScanResult.class);
        when(result.getDevice()).thenReturn(device);
        when(result.getScanRecord()).thenReturn(null);
        when(result.getRssi()).thenReturn((int) Short.MIN_VALUE);

        callback.getValue().onScanResult(0, result);

        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains(activity.getString(R.string.unnamed_device)));
        assertFalse(label.contains("Sinal:"));
    }

    @Test
    public void bleScanFailed_whileClassicRunning_fallsBackToClassicStatus() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        callback.getValue().onScanFailed(5);

        assertFalse((Boolean) getField(activity, "bleScanning"));
        assertTrue((Boolean) getField(activity, "classicScanning"));
        assertTrue((Boolean) getField(activity, "scanning"));
        assertEquals(activity.getString(R.string.scanning_classic), viewText(R.id.status_text));
        assertEquals(activity.getString(R.string.stop_scan),
                button(R.id.scan_button).getText().toString());
    }

    @Test
    public void bleScanFailed_withoutClassic_finishesScanAndShowsSummary() {
        configureBothRadios(false, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        callback.getValue().onScanFailed(3);

        assertFalse((Boolean) getField(activity, "bleScanning"));
        assertFalse((Boolean) getField(activity, "scanning"));
        assertEquals(activity.getString(R.string.scan),
                button(R.id.scan_button).getText().toString());
        assertEquals(activity.getString(R.string.no_devices_found), viewText(R.id.status_text));
    }

    @Test
    public void classicDiscoveryFound_addsDeviceAndFinishStopsScan() {
        configureBothRadios(true, false, true);
        button(R.id.scan_button).performClick();

        BluetoothDevice device = device("AA:BB:CC:DD:EE:FF", "Classic Buds",
                BluetoothDevice.BOND_NONE);
        Intent found = new Intent(BluetoothDevice.ACTION_FOUND);
        found.putExtra(BluetoothDevice.EXTRA_DEVICE, device);
        found.putExtra(BluetoothDevice.EXTRA_RSSI, (short) -60);
        classicReceiver().onReceive(activity, found);

        assertEquals(1, deviceList().getChildCount());
        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains("Classic Buds"));
        assertTrue(label.contains(activity.getString(R.string.device_type_classic)));
        assertTrue(label.contains("Sinal: -60 dBm"));

        classicReceiver().onReceive(
                activity,
                new Intent(BluetoothAdapter.ACTION_DISCOVERY_FINISHED));
        assertFalse((Boolean) getField(activity, "classicScanning"));
        assertFalse((Boolean) getField(activity, "scanning"));
        assertEquals("1 dispositivo encontrado.", viewText(R.id.status_text));
        assertEquals(activity.getString(R.string.scan),
                button(R.id.scan_button).getText().toString());
    }

    @Test
    public void classicDiscoveryFound_withMissingDevice_ignoresBroadcast() {
        configureBothRadios(true, false, true);
        button(R.id.scan_button).performClick();

        classicReceiver().onReceive(activity, new Intent(BluetoothDevice.ACTION_FOUND));

        assertEquals(0, deviceList().getChildCount());
    }

    // ---------------------------------------------------------- device merging

    @Test
    public void addDevice_mergesUpdatesAndReusesButton() {
        setField(activity, "scanning", true);
        BluetoothDevice first = device("AA:BB:CC:DD:EE:01", null, BluetoothDevice.BOND_NONE);
        addDevice(first, true, false, -80, null);
        assertEquals(1, deviceList().getChildCount());
        String initial = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(initial.contains(activity.getString(R.string.unnamed_device)));
        assertTrue(initial.contains(activity.getString(R.string.device_type_ble)));
        assertTrue(initial.contains("Sinal: -80 dBm"));

        BluetoothDevice updated = device("AA:BB:CC:DD:EE:01", "Merged", BluetoothDevice.BOND_NONE);
        addDevice(updated, false, true, -76, null);
        assertEquals(1, deviceList().getChildCount());
        String merged = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(merged.contains("Merged"));
        assertTrue(merged.contains(activity.getString(R.string.device_type_both)));
        assertTrue(merged.contains("Sinal: -80 dBm"));

        BluetoothDevice bonded = device("AA:BB:CC:DD:EE:01", "Merged", BluetoothDevice.BOND_BONDED);
        addDevice(bonded, false, false, -70, "Advertised");
        assertEquals(1, deviceList().getChildCount());
        String finalLabel = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(finalLabel.contains("Advertised"));
        assertTrue(finalLabel.contains(activity.getString(R.string.device_paired)));
        assertTrue(finalLabel.contains("Sinal: -70 dBm"));
    }

    @Test
    public void addDevice_rssiDeltaBelowFive_isNotUpdated() {
        setField(activity, "scanning", true);
        addDevice(device("AA:BB:CC:DD:EE:02", "Buds", BluetoothDevice.BOND_NONE),
                true, false, -80, null);
        addDevice(device("AA:BB:CC:DD:EE:02", "Buds", BluetoothDevice.BOND_NONE),
                true, false, -78, null);

        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains("Sinal: -80 dBm"));
    }

    @Test
    public void addDevice_whenNotScanningOrNull_doesNothing() {
        setField(activity, "scanning", false);
        addDevice(device("AA:BB:CC:DD:EE:03", "Ignored", BluetoothDevice.BOND_NONE),
                true, false, -50, null);
        assertEquals(0, deviceList().getChildCount());

        setField(activity, "scanning", true);
        addDevice(null, true, false, -50, null);
        assertEquals(0, deviceList().getChildCount());
    }

    @Test
    public void addDevice_securityExceptionOnAddress_showsPermissionRequired() {
        setField(activity, "scanning", true);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenThrow(new SecurityException("denied"));

        addDevice(device, true, false, -50, null);

        assertEquals(0, deviceList().getChildCount());
        assertEquals(activity.getString(R.string.permission_required), viewText(R.id.status_text));
    }

    @Test
    public void addDevice_securityExceptionOnNameAndBond_handlesGracefully() {
        setField(activity, "scanning", true);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenReturn("AA:BB:CC:DD:EE:04");
        when(device.getName()).thenThrow(new SecurityException("denied"));
        when(device.getBondState()).thenThrow(new SecurityException("denied"));

        addDevice(device, true, false, null, null);

        assertEquals(1, deviceList().getChildCount());
        String label = ((Button) deviceList().getChildAt(0)).getText().toString();
        assertTrue(label.contains(activity.getString(R.string.unnamed_device)));
        assertTrue(label.contains(activity.getString(R.string.device_not_paired)));
    }

    // -------------------------------------------------------- device selection

    @Test
    public void pairedClassicDevice_clickReportsReady() {
        setField(activity, "scanning", true);
        BluetoothDevice device = device("AA:BB:CC:DD:EE:10", "Buds",
                BluetoothDevice.BOND_BONDED);
        addDevice(device, false, true, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        assertEquals(activity.getString(R.string.classic_device_paired),
                viewText(R.id.connection_text));
        assertEquals(
                activity.getString(R.string.classic_media_controls_ready, "Buds"),
                viewText(R.id.status_text));
        assertFalse((Boolean) getField(activity, "scanning"));
    }

    @Test
    public void unpairedClassicDevice_clickRequestsPairing() {
        setField(activity, "scanning", true);
        BluetoothDevice device = device("AA:BB:CC:DD:EE:11", "Buds",
                BluetoothDevice.BOND_NONE);
        when(device.createBond()).thenReturn(true);
        addDevice(device, false, true, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        verify(device).createBond();
        assertEquals(activity.getString(R.string.pairing_requested, "Buds"),
                viewText(R.id.status_text));
    }

    @Test
    public void unpairedClassicDevice_pairingStartFails_showsNotStarted() {
        setField(activity, "scanning", true);
        BluetoothDevice device = device("AA:BB:CC:DD:EE:12", "Buds",
                BluetoothDevice.BOND_NONE);
        when(device.createBond()).thenReturn(false);
        addDevice(device, false, true, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        assertEquals(activity.getString(R.string.pairing_not_started, "Buds"),
                viewText(R.id.status_text));
    }

    @Test
    public void unpairedClassicDevice_pairingSecurityException_showsPermission() {
        setField(activity, "scanning", true);
        BluetoothDevice device = device("AA:BB:CC:DD:EE:13", "Buds",
                BluetoothDevice.BOND_NONE);
        when(device.createBond()).thenThrow(new SecurityException("denied"));
        addDevice(device, false, true, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        assertEquals(activity.getString(R.string.permission_required), viewText(R.id.status_text));
    }

    @Test
    public void bleDevice_clickConnectsGatt() {
        configureBothRadios(true, true, true);
        BluetoothDevice device = device("AA:BB:CC:DD:EE:20", "BLE Buds",
                BluetoothDevice.BOND_NONE);
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        when(device.connectGatt(
                any(Context.class),
                eq(false),
                any(BluetoothGattCallback.class),
                eq(BluetoothDevice.TRANSPORT_LE))).thenReturn(gatt);
        setField(activity, "scanning", true);
        addDevice(device, true, false, null, null);
        Shadows.shadowOf(activity).clearNextStartedActivities();

        ((Button) deviceList().getChildAt(0)).performClick();

        verify(device).connectGatt(
                eq(activity),
                eq(false),
                any(BluetoothGattCallback.class),
                eq(BluetoothDevice.TRANSPORT_LE));
        assertEquals(activity.getString(R.string.connecting), viewText(R.id.connection_text));
        assertEquals(gatt, getField(activity, "bluetoothGatt"));
        assertFalse((Boolean) getField(activity, "scanning"));
    }

    @Test
    public void bleDevice_connectReturnsNull_showsConnectionStartFailed() {
        BluetoothDevice device = device("AA:BB:CC:DD:EE:21", "BLE Buds",
                BluetoothDevice.BOND_NONE);
        when(device.connectGatt(
                any(Context.class),
                anyBoolean(),
                any(BluetoothGattCallback.class),
                anyInt())).thenReturn(null);
        setField(activity, "scanning", true);
        addDevice(device, true, false, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        assertEquals(activity.getString(R.string.connection_start_failed),
                viewText(R.id.connection_text));
        assertNull(getField(activity, "bluetoothGatt"));
    }

    @Test
    public void bleDevice_connectSecurityException_showsPermissionRequired() {
        BluetoothDevice device = device("AA:BB:CC:DD:EE:22", "BLE Buds",
                BluetoothDevice.BOND_NONE);
        when(device.connectGatt(
                any(Context.class),
                anyBoolean(),
                any(BluetoothGattCallback.class),
                anyInt())).thenThrow(new SecurityException("denied"));
        setField(activity, "scanning", true);
        addDevice(device, true, false, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        assertEquals(activity.getString(R.string.permission_required),
                viewText(R.id.connection_text));
    }

    @Test
    public void bleDevice_clickWithoutPermissions_requestsPermission() {
        denyPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);
        BluetoothDevice device = device("AA:BB:CC:DD:EE:23", "BLE Buds",
                BluetoothDevice.BOND_NONE);
        setField(activity, "scanning", true);
        addDevice(device, true, false, null, null);

        ((Button) deviceList().getChildAt(0)).performClick();

        verify(device, never()).connectGatt(
                any(Context.class),
                anyBoolean(),
                any(BluetoothGattCallback.class),
                anyInt());
        assertNotNull(Shadows.shadowOf(activity).getLastRequestedPermission());
    }

    // ----------------------------------------------------------- GATT lifecycle

    @Test
    public void gattConnectionError_showsCodeAndClosesGatt() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        setField(activity, "bluetoothGatt", gatt);

        callback().onConnectionStateChange(gatt, 133, BluetoothProfile.STATE_CONNECTED);

        assertEquals(activity.getString(R.string.gatt_connection_error, 133),
                viewText(R.id.connection_text));
        verify(gatt).disconnect();
        verify(gatt).close();
        assertNull(getField(activity, "bluetoothGatt"));
    }

    @Test
    public void gattConnected_startsServiceDiscovery() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        when(gatt.discoverServices()).thenReturn(true);

        callback().onConnectionStateChange(gatt, BluetoothGatt.GATT_SUCCESS,
                BluetoothProfile.STATE_CONNECTED);

        verify(gatt).discoverServices();
        assertEquals(activity.getString(R.string.connected_discovering),
                viewText(R.id.connection_text));
    }

    @Test
    public void gattConnected_discoveryStartFails_showsError() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        when(gatt.discoverServices()).thenReturn(false);

        callback().onConnectionStateChange(gatt, BluetoothGatt.GATT_SUCCESS,
                BluetoothProfile.STATE_CONNECTED);

        assertEquals(activity.getString(R.string.gatt_discovery_start_failed),
                viewText(R.id.connection_text));
    }

    @Test
    public void gattConnected_withoutPermissions_showsPermissionRequired() {
        denyPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);
        BluetoothGatt gatt = mock(BluetoothGatt.class);

        callback().onConnectionStateChange(gatt, BluetoothGatt.GATT_SUCCESS,
                BluetoothProfile.STATE_CONNECTED);

        assertEquals(activity.getString(R.string.permission_required),
                viewText(R.id.connection_text));
        verify(gatt, never()).discoverServices();
    }

    @Test
    public void gattConnected_discoverySecurityException_showsPermissionRequired() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        when(gatt.discoverServices()).thenThrow(new SecurityException("denied"));

        callback().onConnectionStateChange(gatt, BluetoothGatt.GATT_SUCCESS,
                BluetoothProfile.STATE_CONNECTED);

        assertEquals(activity.getString(R.string.permission_required),
                viewText(R.id.connection_text));
    }

    @Test
    public void gattDisconnected_resetsUiAndClosesGatt() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        setField(activity, "bluetoothGatt", gatt);
        setField(activity, "batteryText", textView(R.id.battery_text));
        gattList().addView(new TextView(activity));

        callback().onConnectionStateChange(gatt, BluetoothGatt.GATT_SUCCESS,
                BluetoothProfile.STATE_DISCONNECTED);

        assertEquals(activity.getString(R.string.disconnected), viewText(R.id.connection_text));
        assertEquals(activity.getString(R.string.battery_unknown), viewText(R.id.battery_text));
        assertEquals(0, gattList().getChildCount());
        assertTrue(characteristicValues().isEmpty());
        verify(gatt).disconnect();
        verify(gatt).close();
        assertNull(getField(activity, "bluetoothGatt"));
    }

    // -------------------------------------------------------- GATT service UI

    @Test
    public void gattServicesDiscovered_error_showsDiscoveryError() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);

        callback().onServicesDiscovered(gatt, 5);

        assertEquals(activity.getString(R.string.gatt_discovery_error, 5),
                viewText(R.id.connection_text));
    }

    @Test
    public void gattServicesDiscovered_noServices_showsMessageAndBatteryUnavailable() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        when(gatt.getServices()).thenReturn(Collections.emptyList());

        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);

        assertEquals(activity.getString(R.string.connected), viewText(R.id.connection_text));
        assertEquals(1, gattList().getChildCount());
        assertEquals(activity.getString(R.string.no_gatt_services),
                ((TextView) gattList().getChildAt(0)).getText().toString());
        assertEquals(activity.getString(R.string.battery_unavailable),
                viewText(R.id.battery_text));
    }

    @Test
    public void gattServicesDiscovered_rendersServiceCharacteristicAndReadsBattery() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattService batteryService = new BluetoothGattService(
                BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        BluetoothGattCharacteristic batteryLevel = new BluetoothGattCharacteristic(
                BATTERY_LEVEL,
                BluetoothGattCharacteristic.PROPERTY_READ,
                BluetoothGattCharacteristic.PERMISSION_READ);
        batteryService.addCharacteristic(batteryLevel);
        when(gatt.getServices()).thenReturn(Collections.singletonList(batteryService));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(batteryService);
        when(gatt.readCharacteristic(batteryLevel)).thenReturn(true);

        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);

        assertEquals(activity.getString(R.string.connected), viewText(R.id.connection_text));
        assertEquals(3, gattList().getChildCount());
        TextView serviceTitle = (TextView) gattList().getChildAt(0);
        assertEquals(activity.getString(R.string.service_uuid, BATTERY_SERVICE),
                serviceTitle.getText().toString());
        LinearLayout row = (LinearLayout) gattList().getChildAt(1);
        TextView details = (TextView) row.getChildAt(0);
        assertEquals(
                activity.getString(
                        R.string.characteristic_details,
                        BATTERY_LEVEL,
                        "READ"),
                details.getText().toString());
        TextView value = (TextView) row.getChildAt(1);
        assertEquals(activity.getString(R.string.value_not_read),
                value.getText().toString());
        LinearLayout actions = (LinearLayout) row.getChildAt(2);
        assertEquals(1, actions.getChildCount());
        Button read = (Button) actions.getChildAt(0);
        assertEquals(activity.getString(R.string.read), read.getText().toString());
        verify(gatt).readCharacteristic(batteryLevel);

        read.performClick();
        verify(gatt, times(2)).readCharacteristic(batteryLevel);
    }

    @Test
    public void gattServicesDiscovered_withoutReadableBattery_showsUnavailable() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattService batteryService = new BluetoothGattService(
                BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        batteryService.addCharacteristic(new BluetoothGattCharacteristic(
                BATTERY_LEVEL,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                BluetoothGattCharacteristic.PERMISSION_READ));
        when(gatt.getServices()).thenReturn(Collections.singletonList(batteryService));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(batteryService);

        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);

        assertEquals(activity.getString(R.string.battery_unavailable),
                viewText(R.id.battery_text));
        verify(gatt, never()).readCharacteristic(any(BluetoothGattCharacteristic.class));
    }

    @Test
    public void gattCharacteristic_withoutReadOrNotify_hasNoActionButtons() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattService service = new BluetoothGattService(
                CUSTOM_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        service.addCharacteristic(new BluetoothGattCharacteristic(
                CUSTOM_CHARACTERISTIC,
                BluetoothGattCharacteristic.PROPERTY_BROADCAST,
                BluetoothGattCharacteristic.PERMISSION_READ));
        when(gatt.getServices()).thenReturn(Collections.singletonList(service));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(null);

        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);

        LinearLayout row = (LinearLayout) gattList().getChildAt(1);
        assertEquals(2, row.getChildCount());
        TextView details = (TextView) row.getChildAt(0);
        assertTrue(details.getText().toString().contains("BROADCAST"));
    }

    @Test
    public void characteristicReadResult_updatesValueWithHexBytes() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ,
                null);

        callback().onCharacteristicRead(
                gatt,
                characteristic,
                new byte[] { 0x01, 0x02, (byte) 0xFF },
                BluetoothGatt.GATT_SUCCESS);

        assertEquals("Valor: 01 02 FF", characteristicValueText());

        callback().onCharacteristicRead(
                gatt,
                characteristic,
                new byte[0],
                BluetoothGatt.GATT_SUCCESS);
        assertEquals("Valor: —", characteristicValueText());
    }

    @Test
    public void characteristicReadResult_legacyOverloadUpdatesValue() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ,
                null);
        characteristic.setValue(new byte[] { (byte) 0xAB, 0x0C });

        callback().onCharacteristicRead(gatt, characteristic, BluetoothGatt.GATT_SUCCESS);

        assertEquals("Valor: AB 0C", characteristicValueText());
    }

    @Test
    public void characteristicReadResult_failures_reportStatus() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ,
                null);

        callback().onCharacteristicRead(gatt, characteristic, 5);
        assertEquals(activity.getString(R.string.read_failed, 5), viewText(R.id.status_text));

        callback().onCharacteristicRead(
                gatt, characteristic, new byte[] { 0x01 }, 7);
        assertEquals(activity.getString(R.string.read_failed, 7), viewText(R.id.status_text));
    }

    @Test
    public void characteristicChanged_updatesValueForBothOverloads() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                null);
        characteristic.setValue(new byte[] { (byte) 0xAA });

        callback().onCharacteristicChanged(gatt, characteristic);
        assertEquals("Valor: AA", characteristicValueText());

        callback().onCharacteristicChanged(
                gatt, characteristic, new byte[] { 0x0B, 0x0C });
        assertEquals("Valor: 0B 0C", characteristicValueText());
    }

    @Test
    public void batteryLevelRead_updatesBatteryPercentageAndCharacteristicValue() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattService batteryService = new BluetoothGattService(
                BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        BluetoothGattCharacteristic batteryLevel = new BluetoothGattCharacteristic(
                BATTERY_LEVEL,
                BluetoothGattCharacteristic.PROPERTY_READ,
                BluetoothGattCharacteristic.PERMISSION_READ);
        batteryService.addCharacteristic(batteryLevel);
        when(gatt.getServices()).thenReturn(Collections.singletonList(batteryService));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(batteryService);
        when(gatt.readCharacteristic(batteryLevel)).thenReturn(true);

        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);
        callback().onCharacteristicRead(
                gatt, batteryLevel, new byte[] { 85 }, BluetoothGatt.GATT_SUCCESS);

        assertEquals(activity.getString(R.string.battery_level, 85), viewText(R.id.battery_text));
        assertEquals("Valor: 55", characteristicValueText());
    }

    @Test
    public void batteryLevelRead_emptyOrNullValue_handlesGracefully() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattService batteryService = new BluetoothGattService(
                BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        BluetoothGattCharacteristic batteryLevel = new BluetoothGattCharacteristic(
                BATTERY_LEVEL,
                BluetoothGattCharacteristic.PROPERTY_READ,
                BluetoothGattCharacteristic.PERMISSION_READ);
        batteryService.addCharacteristic(batteryLevel);
        when(gatt.getServices()).thenReturn(Collections.singletonList(batteryService));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(batteryService);
        when(gatt.readCharacteristic(batteryLevel)).thenReturn(true);
        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);

        callback().onCharacteristicRead(
                gatt, batteryLevel, new byte[0], BluetoothGatt.GATT_SUCCESS);
        assertEquals(activity.getString(R.string.battery_unknown), viewText(R.id.battery_text));
        assertEquals("Valor: —", characteristicValueText());

        callback().onCharacteristicRead(
                gatt, batteryLevel, null, BluetoothGatt.GATT_SUCCESS);
        assertEquals("Valor: —", characteristicValueText());
    }

    @Test
    public void batteryLevelRead_unsignedByteConversion() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic batteryLevel = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ,
                null);
        // The rendered characteristic uses CUSTOM_CHARACTERISTIC, so invoke the
        // battery update through a real battery characteristic in a second render.
        BluetoothGattService batteryService = new BluetoothGattService(
                BATTERY_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        BluetoothGattCharacteristic battery = new BluetoothGattCharacteristic(
                BATTERY_LEVEL,
                BluetoothGattCharacteristic.PROPERTY_READ,
                BluetoothGattCharacteristic.PERMISSION_READ);
        batteryService.addCharacteristic(battery);
        when(gatt.getServices()).thenReturn(Collections.singletonList(batteryService));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(batteryService);
        when(gatt.readCharacteristic(battery)).thenReturn(true);
        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);

        callback().onCharacteristicRead(
                gatt, battery, new byte[] { (byte) 0x80 }, BluetoothGatt.GATT_SUCCESS);
        assertEquals(activity.getString(R.string.battery_level, 128), viewText(R.id.battery_text));
    }

    // ----------------------------------------------------------- GATT actions

    @Test
    public void readButton_whenGattRejects_showsOperationRejected() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ,
                null);
        when(gatt.readCharacteristic(characteristic)).thenReturn(false);

        findButton(gattList(), activity.getString(R.string.read)).performClick();

        assertEquals(activity.getString(R.string.operation_rejected, -1),
                viewText(R.id.status_text));
    }

    @Test
    public void readButton_whenSecurityException_showsPermissionRequired() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ,
                null);
        when(gatt.readCharacteristic(characteristic)).thenThrow(new SecurityException("denied"));

        findButton(gattList(), activity.getString(R.string.read)).performClick();

        assertEquals(activity.getString(R.string.permission_required), viewText(R.id.status_text));
    }

    @Test
    public void notifyButton_enablesNotificationAndWritesCccd() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                descriptor());
        BluetoothGattDescriptor cccd = characteristic.getDescriptor(CCCD);
        when(gatt.setCharacteristicNotification(characteristic, true)).thenReturn(true);
        when(gatt.writeDescriptor(eq(cccd), any(byte[].class)))
                .thenReturn(BluetoothStatusCodes.SUCCESS);

        findButton(gattList(), activity.getString(R.string.enable_notifications)).performClick();

        verify(gatt).setCharacteristicNotification(characteristic, true);
        ArgumentCaptor<byte[]> bytes = ArgumentCaptor.forClass(byte[].class);
        verify(gatt).writeDescriptor(eq(cccd), bytes.capture());
        assertTrue(Arrays.equals(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE,
                bytes.getValue()));

        callback().onDescriptorWrite(gatt, cccd, BluetoothGatt.GATT_SUCCESS);
        assertEquals(activity.getString(R.string.notifications_enabled),
                viewText(R.id.status_text));
    }

    @Test
    public void notifyButton_indicateOnly_usesIndicateValueAndReportsFailure() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_INDICATE,
                descriptor());
        BluetoothGattDescriptor cccd = characteristic.getDescriptor(CCCD);
        when(gatt.setCharacteristicNotification(characteristic, true)).thenReturn(true);
        when(gatt.writeDescriptor(eq(cccd), any(byte[].class)))
                .thenReturn(BluetoothStatusCodes.SUCCESS);

        findButton(gattList(), activity.getString(R.string.enable_notifications)).performClick();

        ArgumentCaptor<byte[]> bytes = ArgumentCaptor.forClass(byte[].class);
        verify(gatt).writeDescriptor(eq(cccd), bytes.capture());
        assertTrue(Arrays.equals(BluetoothGattDescriptor.ENABLE_INDICATION_VALUE,
                bytes.getValue()));

        callback().onDescriptorWrite(gatt, cccd, 7);
        assertEquals(activity.getString(R.string.notification_setup_failed, 7),
                viewText(R.id.status_text));
    }

    @Test
    public void notifyButton_missingDescriptor_showsUnavailable() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                null);

        findButton(gattList(), activity.getString(R.string.enable_notifications)).performClick();

        assertEquals(activity.getString(R.string.notifications_unavailable),
                viewText(R.id.status_text));
        verify(gatt, never()).setCharacteristicNotification(any(), anyBoolean());
        verify(gatt, never()).writeDescriptor(any(BluetoothGattDescriptor.class), any(byte[].class));
    }

    @Test
    public void notifyButton_setNotificationFails_showsUnavailable() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                descriptor());
        when(gatt.setCharacteristicNotification(characteristic, true)).thenReturn(false);

        findButton(gattList(), activity.getString(R.string.enable_notifications)).performClick();

        assertEquals(activity.getString(R.string.notifications_unavailable),
                viewText(R.id.status_text));
        verify(gatt, never()).writeDescriptor(
                any(BluetoothGattDescriptor.class), any(byte[].class));
    }

    @Test
    public void notifyButton_writeRejected_showsOperationRejected() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                descriptor());
        BluetoothGattDescriptor cccd = characteristic.getDescriptor(CCCD);
        when(gatt.setCharacteristicNotification(characteristic, true)).thenReturn(true);
        when(gatt.writeDescriptor(eq(cccd), any(byte[].class))).thenReturn(4);

        findButton(gattList(), activity.getString(R.string.enable_notifications)).performClick();

        assertEquals(activity.getString(R.string.operation_rejected, 4),
                viewText(R.id.status_text));
    }

    @Test
    public void notifyButton_securityException_showsPermissionRequired() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        BluetoothGattCharacteristic characteristic = renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                descriptor());
        doThrow(new SecurityException("denied"))
                .when(gatt).setCharacteristicNotification(characteristic, true);

        findButton(gattList(), activity.getString(R.string.enable_notifications)).performClick();

        assertEquals(activity.getString(R.string.permission_required), viewText(R.id.status_text));
    }

    @Test
    public void readAndNotifyBoth_rendersBothButtons() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        renderSingleCharacteristic(
                gatt,
                BluetoothGattCharacteristic.PROPERTY_READ
                        | BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                descriptor());

        LinearLayout row = (LinearLayout) gattList().getChildAt(1);
        LinearLayout actions = (LinearLayout) row.getChildAt(2);
        assertEquals(2, actions.getChildCount());
        assertEquals(activity.getString(R.string.read),
                ((Button) actions.getChildAt(0)).getText().toString());
        assertEquals(activity.getString(R.string.enable_notifications),
                ((Button) actions.getChildAt(1)).getText().toString());
    }

    // ------------------------------------------------------------- disconnect

    @Test
    public void disconnectButton_closesGattAndResetsUi() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        setField(activity, "bluetoothGatt", gatt);
        gattList().addView(new TextView(activity));

        button(R.id.disconnect_button).performClick();

        verify(gatt).disconnect();
        verify(gatt).close();
        assertNull(getField(activity, "bluetoothGatt"));
        assertEquals(activity.getString(R.string.disconnected), viewText(R.id.connection_text));
        assertEquals(activity.getString(R.string.battery_unknown), viewText(R.id.battery_text));
        assertEquals(0, gattList().getChildCount());
        assertTrue(characteristicValues().isEmpty());
    }

    @Test
    public void disconnectButton_closeSecurityException_reportsPermission() {
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        doThrow(new SecurityException("denied")).when(gatt).disconnect();
        setField(activity, "bluetoothGatt", gatt);

        button(R.id.disconnect_button).performClick();

        assertEquals(activity.getString(R.string.permission_required), viewText(R.id.status_text));
        assertNull(getField(activity, "bluetoothGatt"));
    }

    @Test
    public void disconnectButton_whenNoGatt_stillResetsUi() {
        button(R.id.disconnect_button).performClick();

        assertEquals(activity.getString(R.string.disconnected), viewText(R.id.connection_text));
        assertEquals(activity.getString(R.string.battery_unknown), viewText(R.id.battery_text));
        assertEquals(0, gattList().getChildCount());
    }

    // --------------------------------------------------------------- settings

    @Test
    public void bluetoothSettingsButton_stopsScanAndOpensSettings() {
        configureBothRadios(true, true, true);
        button(R.id.scan_button).performClick();
        ArgumentCaptor<ScanCallback> callback = ArgumentCaptor.forClass(ScanCallback.class);
        verify(scanner).startScan(callback.capture());

        button(R.id.bluetooth_settings_button).performClick();

        verify(scanner).stopScan(callback.getValue());
        verify(adapter).cancelDiscovery();
        assertFalse((Boolean) getField(activity, "scanning"));
        Intent started = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull(started);
        assertEquals(Settings.ACTION_BLUETOOTH_SETTINGS, started.getAction());
    }

    @Test
    public void onDestroy_stopsScanAndClosesGatt() {
        ActivityController<MainActivity> controller =
                Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity destroying = controller.get();
        grantPermissions(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT);
        setField(destroying, "audioManager", audioManager);
        BluetoothAdapter localAdapter = mock(BluetoothAdapter.class);
        BluetoothLeScanner localScanner = mock(BluetoothLeScanner.class);
        when(localAdapter.isEnabled()).thenReturn(true);
        when(localAdapter.getBondedDevices()).thenReturn(Collections.emptySet());
        when(localAdapter.getBluetoothLeScanner()).thenReturn(localScanner);
        when(localAdapter.startDiscovery()).thenReturn(true);
        setField(destroying, "bluetoothAdapter", localAdapter);
        button(destroying, R.id.scan_button).performClick();
        BluetoothGatt gatt = mock(BluetoothGatt.class);
        setField(destroying, "bluetoothGatt", gatt);

        controller.destroy();

        verify(localAdapter).cancelDiscovery();
        verify(gatt).disconnect();
        verify(gatt).close();
        assertNull(getField(destroying, "bluetoothGatt"));
    }

    // ------------------------------------------------------------ GATT helpers

    private BluetoothGattCharacteristic renderSingleCharacteristic(
            BluetoothGatt gatt,
            int properties,
            BluetoothGattDescriptor descriptor) {
        BluetoothGattService service = new BluetoothGattService(
                CUSTOM_SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY);
        BluetoothGattCharacteristic characteristic = new BluetoothGattCharacteristic(
                CUSTOM_CHARACTERISTIC,
                properties,
                BluetoothGattCharacteristic.PERMISSION_READ);
        if (descriptor != null) {
            characteristic.addDescriptor(descriptor);
        }
        service.addCharacteristic(characteristic);
        when(gatt.getServices()).thenReturn(Collections.singletonList(service));
        when(gatt.getService(BATTERY_SERVICE)).thenReturn(null);
        callback().onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS);
        return characteristic;
    }

    private BluetoothGattDescriptor descriptor() {
        return new BluetoothGattDescriptor(
                CCCD,
                BluetoothGattDescriptor.PERMISSION_READ
                        | BluetoothGattDescriptor.PERMISSION_WRITE);
    }

    private String characteristicValueText() {
        LinearLayout row = (LinearLayout) gattList().getChildAt(1);
        return ((TextView) row.getChildAt(1)).getText().toString();
    }

    @SuppressWarnings("unchecked")
    private Map<BluetoothGattCharacteristic, TextView> characteristicValues() {
        return (Map<BluetoothGattCharacteristic, TextView>)
                getField(activity, "characteristicValues");
    }

    // ------------------------------------------------------------- test tools

    private void configureBothRadios(boolean classic, boolean ble, boolean enabled) {
        when(adapter.isEnabled()).thenReturn(enabled);
        when(adapter.getBondedDevices()).thenReturn(Collections.emptySet());
        when(adapter.startDiscovery()).thenReturn(classic);
        when(adapter.getBluetoothLeScanner()).thenReturn(ble ? scanner : null);
    }

    private BluetoothDevice device(String address, String name, int bondState) {
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(device.getAddress()).thenReturn(address);
        when(device.getName()).thenReturn(name);
        when(device.getBondState()).thenReturn(bondState);
        return device;
    }

    private void addDevice(
            BluetoothDevice device,
            boolean foundByBle,
            boolean foundByClassic,
            Integer rssi,
            String advertisedName) {
        invoke(
                activity,
                "addDevice",
                new Class<?>[] {
                        BluetoothDevice.class,
                        boolean.class,
                        boolean.class,
                        Integer.class,
                        String.class
                },
                device,
                foundByBle,
                foundByClassic,
                rssi,
                advertisedName);
    }

    private BluetoothGattCallback callback() {
        return (BluetoothGattCallback) getField(activity, "gattCallback");
    }

    private BroadcastReceiver classicReceiver() {
        return (BroadcastReceiver) getField(activity, "classicDiscoveryReceiver");
    }

    private void grantPermissions(String... permissions) {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(permissions);
    }

    private void denyPermissions(String... permissions) {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(permissions);
    }

    private LinearLayout deviceList() {
        return activity.findViewById(R.id.device_list);
    }

    private LinearLayout gattList() {
        return activity.findViewById(R.id.gatt_list);
    }

    private Button button(int id) {
        return button(activity, id);
    }

    private static Button button(Activity target, int id) {
        return target.findViewById(id);
    }

    private TextView textView(int id) {
        return activity.findViewById(id);
    }

    private String viewText(int id) {
        return textView(id).getText().toString();
    }

    private static Button findButton(View root, String label) {
        if (root instanceof Button && label.equals(((Button) root).getText().toString())) {
            return (Button) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = findButton(group.getChildAt(i), label);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Object getField(Object target, String name) {
        try {
            Field field = findField(target.getClass(), name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field field = findField(target.getClass(), name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object invoke(
            Object target,
            String name,
            Class<?>[] parameterTypes,
            Object... args) {
        try {
            Method method = MainActivity.class.getDeclaredMethod(name, parameterTypes);
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new AssertionError(cause);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
