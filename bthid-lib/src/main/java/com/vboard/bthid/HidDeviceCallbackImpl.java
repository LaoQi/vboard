package com.vboard.bthid;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HidDeviceCallbackImpl extends BluetoothHidDevice.Callback {

    private final List<HidCallback> callbacks = new CopyOnWriteArrayList<>();
    private BluetoothDevice connectedDevice;
    private volatile HidState currentState = HidState.IDLE;

    public void addCallback(HidCallback callback) {
        callbacks.add(callback);
    }

    public void removeCallback(HidCallback callback) {
        callbacks.remove(callback);
    }

    public BluetoothDevice getConnectedDevice() {
        return connectedDevice;
    }

    public HidState getCurrentState() {
        return currentState;
    }

    private void setState(HidState newState) {
        currentState = newState;
        for (HidCallback cb : callbacks) {
            cb.onStateChanged(newState);
        }
    }

    @Override
    public void onAppStatusChanged(BluetoothDevice device, boolean registered) {
        if (registered) {
            setState(HidState.REGISTERED);
        } else {
            setState(HidState.IDLE);
            connectedDevice = null;
        }
    }

    @Override
    public void onConnectionStateChanged(BluetoothDevice device, int state) {
        switch (state) {
            case BluetoothHidDevice.STATE_CONNECTED:
                connectedDevice = device;
                setState(HidState.CONNECTED);
                for (HidCallback cb : callbacks) {
                    cb.onDeviceConnected(device);
                }
                break;
            case BluetoothHidDevice.STATE_DISCONNECTED:
                for (HidCallback cb : callbacks) {
                    cb.onDeviceDisconnected(device);
                }
                connectedDevice = null;
                setState(HidState.DISCONNECTED);
                break;
            case BluetoothHidDevice.STATE_CONNECTING:
                setState(HidState.CONNECTING);
                break;
            case BluetoothHidDevice.STATE_DISCONNECTING:
                // Stay in current state during disconnection
                break;
        }
    }

    @Override
    public void onGetReport(BluetoothDevice device, byte type, byte id, int bufferSize) {
        // Host requests a report from the HID device
        // For a basic keyboard, respond with empty report
    }

    @Override
    public void onSetReport(BluetoothDevice device, byte type, byte id, byte[] data) {
        // Host sends output report (LED status: CapsLock, NumLock, ScrollLock)
        // This is received passively; no action needed for basic keyboard
    }

    @Override
    public void onVirtualCableUnplug(BluetoothDevice device) {
        connectedDevice = null;
        setState(HidState.DISCONNECTED);
        for (HidCallback cb : callbacks) {
            cb.onDeviceDisconnected(device);
        }
    }

    @Override
    public void onInterruptData(BluetoothDevice device, byte reportId, byte[] data) {
        // Host sent interrupt data (rare for keyboard)
    }
}