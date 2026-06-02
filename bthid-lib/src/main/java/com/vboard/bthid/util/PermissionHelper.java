package com.vboard.bthid.util;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

public final class PermissionHelper {

    /**
     * Checks if BLUETOOTH_CONNECT permission is granted (API 33+)
     * or if legacy BLUETOOTH permission is available (API < 33).
     */
    public static boolean hasBluetoothConnectPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED;
        }
        // Below API 33, BLUETOOTH permission is implied
        return true;
    }

    /**
     * Returns the permission string(s) needed for Bluetooth HID device operations.
     */
    public static String[] getRequiredBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN};
    }

    /**
     * Checks if the Bluetooth adapter is available and enabled.
     */
    public static boolean isBluetoothEnabled(Context context) {
        BluetoothManager btManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        if (btManager == null) return false;
        BluetoothAdapter adapter = btManager.getAdapter();
        return adapter != null && adapter.isEnabled();
    }

    /**
     * Gets the BluetoothAdapter from the system service.
     * Returns null if unavailable or if permission is not granted.
     */
    public static BluetoothAdapter getBluetoothAdapter(Context context) {
        if (!hasBluetoothConnectPermission(context)) return null;
        BluetoothManager btManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        if (btManager == null) return null;
        return btManager.getAdapter();
    }

    private PermissionHelper() {}
}