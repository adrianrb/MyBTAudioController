package com.peining.peip9001;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import android.Manifest;
import android.bluetooth.BluetoothGattCharacteristic;
import android.os.Build;

import org.junit.Test;

public class MainActivityLogicTest {

    @Test
    public void requiredPermissionsForSdk_android12AndNewer_requestsScanAndConnect() {
        for (int sdk : new int[] {
                Build.VERSION_CODES.S,
                Build.VERSION_CODES.S_V2,
                Build.VERSION_CODES.TIRAMISU,
                Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
                Build.VERSION_CODES.VANILLA_ICE_CREAM,
                35,
                37
        }) {
            assertArrayEquals(
                    "SDK " + sdk,
                    new String[] {
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_CONNECT
                    },
                    MainActivity.requiredPermissionsForSdk(sdk));
        }
    }

    @Test
    public void requiredPermissionsForSdk_android8To11_requestsFineLocation() {
        for (int sdk : new int[] { 26, 27, 28, 29, 30 }) {
            assertArrayEquals(
                    "SDK " + sdk,
                    new String[] { Manifest.permission.ACCESS_FINE_LOCATION },
                    MainActivity.requiredPermissionsForSdk(sdk));
        }
    }

    @Test
    public void propertyNames_noProperties_returnsDash() {
        assertEquals("—", MainActivity.propertyNames(0));
    }

    @Test
    public void propertyNames_eachProperty() {
        assertEquals("READ", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_READ));
        assertEquals("WRITE", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_WRITE));
        assertEquals("WRITE_NO_RESPONSE", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE));
        assertEquals("NOTIFY", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_NOTIFY));
        assertEquals("INDICATE", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_INDICATE));
        assertEquals("BROADCAST", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_BROADCAST));
        assertEquals("SIGNED_WRITE", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_SIGNED_WRITE));
    }

    @Test
    public void propertyNames_allProperties_preservesOrder() {
        int all = BluetoothGattCharacteristic.PROPERTY_READ
                | BluetoothGattCharacteristic.PROPERTY_WRITE
                | BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE
                | BluetoothGattCharacteristic.PROPERTY_NOTIFY
                | BluetoothGattCharacteristic.PROPERTY_INDICATE
                | BluetoothGattCharacteristic.PROPERTY_BROADCAST
                | BluetoothGattCharacteristic.PROPERTY_SIGNED_WRITE;
        assertEquals(
                "READ, WRITE, WRITE_NO_RESPONSE, NOTIFY, INDICATE, BROADCAST, SIGNED_WRITE",
                MainActivity.propertyNames(all));
    }

    @Test
    public void propertyNames_ignoresUnknownBits() {
        assertEquals("READ, NOTIFY", MainActivity.propertyNames(
                BluetoothGattCharacteristic.PROPERTY_READ
                        | BluetoothGattCharacteristic.PROPERTY_NOTIFY
                        | 0x4000));
    }

    @Test
    public void bytesToHex_nullAndEmpty_returnDash() {
        assertEquals("—", MainActivity.bytesToHex(null));
        assertEquals("—", MainActivity.bytesToHex(new byte[0]));
    }

    @Test
    public void bytesToHex_formatsBytesAsUppercaseHex() {
        assertEquals("00", MainActivity.bytesToHex(new byte[] { 0x00 }));
        assertEquals("7F", MainActivity.bytesToHex(new byte[] { 0x7F }));
        assertEquals("80", MainActivity.bytesToHex(new byte[] { (byte) 0x80 }));
        assertEquals("FF", MainActivity.bytesToHex(new byte[] { (byte) 0xFF }));
        assertEquals(
                "01 23 45 67 89 AB CD EF",
                MainActivity.bytesToHex(new byte[] {
                        0x01, 0x23, 0x45, 0x67,
                        (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF
                }));
    }

    @Test
    public void bytesToHex_singleByteValuesCoverFullRange() {
        for (int value = 0; value <= 0xFF; value++) {
            assertEquals(
                    String.format("%02X", value),
                    MainActivity.bytesToHex(new byte[] { (byte) value }));
        }
    }
}
