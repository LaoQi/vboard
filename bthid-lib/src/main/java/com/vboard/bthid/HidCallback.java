package com.vboard.bthid;

import android.bluetooth.BluetoothDevice;

public interface HidCallback {
    void onStateChanged(HidState newState);
    void onDeviceConnected(BluetoothDevice device);
    void onDeviceDisconnected(BluetoothDevice device);
    void onKeySent(boolean success);
    void onError(String message, int errorCode);
}