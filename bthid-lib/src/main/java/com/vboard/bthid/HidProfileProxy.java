package com.vboard.bthid;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.vboard.bthid.util.PermissionHelper;

public class HidProfileProxy {

    private BluetoothHidDevice hidDevice;
    private boolean proxyAvailable = false;
    private HidCallback stateCallback;

    public void setStateCallback(HidCallback callback) {
        this.stateCallback = callback;
    }

    /**
     * Opens the HID_DEVICE profile proxy via BluetoothAdapter.getProfileProxy().
     * The BluetoothHidDevice instance is delivered asynchronously via ServiceListener.
     *
     * @return true if getProfileProxy was called (result is async)
     */
    public boolean openProxy(Context context) {
        BluetoothAdapter adapter = PermissionHelper.getBluetoothAdapter(context);
        if (adapter == null) {
            if (stateCallback != null) {
                stateCallback.onError("Bluetooth adapter unavailable", -1);
            }
            return false;
        }

        return adapter.getProfileProxy(context, new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                if (profile == BluetoothProfile.HID_DEVICE) {
                    hidDevice = (BluetoothHidDevice) proxy;
                    proxyAvailable = true;
                    if (stateCallback != null) {
                        stateCallback.onStateChanged(HidState.REGISTERING);
                    }
                }
            }

            @Override
            public void onServiceDisconnected(int profile) {
                if (profile == BluetoothProfile.HID_DEVICE) {
                    hidDevice = null;
                    proxyAvailable = false;
                    if (stateCallback != null) {
                        stateCallback.onStateChanged(HidState.ERROR);
                        stateCallback.onError("HID profile proxy disconnected", -2);
                    }
                }
            }
        }, BluetoothProfile.HID_DEVICE);
    }

    /**
     * Closes the HID_DEVICE profile proxy.
     */
    public void closeProxy(Context context) {
        BluetoothAdapter adapter = PermissionHelper.getBluetoothAdapter(context);
        if (adapter != null && proxyAvailable) {
            adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice);
        }
        hidDevice = null;
        proxyAvailable = false;
    }

    public BluetoothHidDevice getHidDevice() {
        return hidDevice;
    }

    public boolean isProxyAvailable() {
        return proxyAvailable;
    }
}