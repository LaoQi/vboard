package com.vboard.bthid;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;
import android.content.Context;

import com.vboard.bthid.util.PermissionHelper;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;

public class HidManager {

    private final Context context;
    private final HidProfileProxy profileProxy;
    private final HidDeviceCallbackImpl deviceCallback;
    private HidAppRegistrar appRegistrar;
    private HidReportSender reportSender;
    private final List<HidCallback> externalCallbacks = new CopyOnWriteArrayList<>();

    private HidState state = HidState.IDLE;
    private boolean initialized = false;

    public HidManager(Context context) {
        this.context = context.getApplicationContext();
        this.profileProxy = new HidProfileProxy();
        this.deviceCallback = new HidDeviceCallbackImpl();
        this.deviceCallback.addCallback(new InternalCallback());
        this.profileProxy.setStateCallback(new InternalCallback());
    }

    /**
     * Initializes the HID manager: obtains BluetoothHidDevice proxy and registers the app.
     *
     * @return true if initialization started (async result via callback)
     */
    public boolean initialize() {
        if (!PermissionHelper.hasBluetoothConnectPermission(context)) {
            notifyError("BLUETOOTH_CONNECT permission not granted", -1);
            return false;
        }
        if (!PermissionHelper.isBluetoothEnabled(context)) {
            notifyError("Bluetooth is not enabled", -2);
            return false;
        }

        boolean result = profileProxy.openProxy(context);
        if (!result) {
            notifyError("Failed to open HID profile proxy", -3);
            return false;
        }

        initialized = true;
        return true;
    }

    /**
     * Registers the HID keyboard application after proxy is connected.
     * Called internally after proxy becomes available.
     */
    private boolean registerApp() {
        BluetoothHidDevice hidDevice = profileProxy.getHidDevice();
        if (hidDevice == null) {
            notifyError("HID device proxy not available", -4);
            return false;
        }

        // 清除可能存在的陈旧注册和僵尸连接
        try {
            hidDevice.unregisterApp();
        } catch (SecurityException ignored) {}

        appRegistrar = new HidAppRegistrar(hidDevice, deviceCallback, context.getMainExecutor());
        boolean result = appRegistrar.registerApp();
        if (!result) {
            notifyError("Failed to register HID app", -5);
        }
        return result;
    }

    /**
     * Starts the foreground service and begins accepting HID connections.
     * Call this after initialize() and when state is REGISTERED.
     */
    public void startConnectionService() {
        HidConnectionService.start(context);
    }

    /**
     * Connects to a paired host device.
     *
     * @param device the Bluetooth device to connect to
     * @return true if connect request was sent (async result via callback)
     */
    public boolean connect(BluetoothDevice device) {
        if (!isReady()) return false;
        BluetoothHidDevice hidDevice = profileProxy.getHidDevice();
        if (hidDevice == null) return false;
        try {
            return hidDevice.connect(device);
        } catch (SecurityException e) {
            notifyError("No permission to connect", -6);
            return false;
        }
    }

    /**
     * Disconnects the current host device.
     */
    public boolean disconnect() {
        BluetoothDevice device = getConnectedDevice();
        if (device == null) return false;
        BluetoothHidDevice hidDevice = profileProxy.getHidDevice();
        if (hidDevice == null) return false;
        try {
            return hidDevice.disconnect(device);
        } catch (SecurityException e) {
            return false;
        }
    }

    /**
     * Sends a single key press and release.
     */
    public boolean sendKey(int hidKeyCode) {
        BluetoothDevice device = getConnectedDevice();
        if (device == null || reportSender == null) return false;
        return reportSender.sendKey(device, hidKeyCode);
    }

    /**
     * Sends a key press with modifier, then release.
     */
    public boolean sendKeyWithModifier(int hidKeyCode, int modifierMask) {
        BluetoothDevice device = getConnectedDevice();
        if (device == null || reportSender == null) return false;
        return reportSender.sendKeyWithModifier(device, hidKeyCode, modifierMask);
    }

    /**
     * Sends an ASCII string as a sequence of key events.
     * Runs asynchronously; result delivered via onKeySent callback.
     */
    public void sendAsciiString(String text) {
        BluetoothDevice device = getConnectedDevice();
        if (device == null || reportSender == null) return;
        reportSender.sendAsciiStringAsync(device, text, new HidCallback() {
            @Override public void onStateChanged(HidState s) {}
            @Override public void onDeviceConnected(BluetoothDevice d) {}
            @Override public void onDeviceDisconnected(BluetoothDevice d) {}
            @Override public void onKeySent(boolean success) {
                notifyKeySent(success);
            }
            @Override public void onError(String m, int c) {
                notifyError(m, c);
            }
        });
    }

    /**
     * Sends a raw key press report (no auto-release).
     */
    public boolean sendKeyPress(byte modifier, byte[] keyCodes) {
        BluetoothDevice device = getConnectedDevice();
        if (device == null || reportSender == null) return false;
        return reportSender.sendKeyPress(device, modifier, keyCodes);
    }

    /**
     * Sends a key release report (all keys up).
     */
    public boolean sendKeyRelease() {
        BluetoothDevice device = getConnectedDevice();
        if (device == null || reportSender == null) return false;
        return reportSender.sendKeyRelease(device);
    }

    /**
     * Unregisters the HID app and closes the proxy.
     */
    public void shutdown() {
        if (reportSender != null) {
            reportSender.shutdown();
            reportSender = null;
        }
        if (appRegistrar != null) {
            appRegistrar.unregisterApp();
            appRegistrar = null;
        }
        HidConnectionService.stop(context);
        profileProxy.closeProxy(context);
        initialized = false;
        state = HidState.IDLE;
    }

    // --- State and callback management ---

    public HidState getState() {
        return state;
    }

    public boolean isReady() {
        return state == HidState.REGISTERED || state == HidState.CONNECTED;
    }

    public BluetoothDevice getConnectedDevice() {
        return deviceCallback.getConnectedDevice();
    }

    public void registerCallback(HidCallback callback) {
        externalCallbacks.add(callback);
    }

    public void unregisterCallback(HidCallback callback) {
        externalCallbacks.remove(callback);
    }

    public void setKeyDelayMs(int delayMs) {
        if (reportSender != null) reportSender.setKeyDelayMs(delayMs);
    }

    public void setStringDelayMs(int delayMs) {
        if (reportSender != null) reportSender.setStringDelayMs(delayMs);
    }

    // --- Internal notification methods ---

    private void notifyStateChanged(HidState newState) {
        state = newState;
        for (HidCallback cb : externalCallbacks) {
            cb.onStateChanged(newState);
        }
    }

    private void notifyDeviceConnected(BluetoothDevice device) {
        for (HidCallback cb : externalCallbacks) {
            cb.onDeviceConnected(device);
        }
    }

    private void notifyDeviceDisconnected(BluetoothDevice device) {
        for (HidCallback cb : externalCallbacks) {
            cb.onDeviceDisconnected(device);
        }
    }

    private void notifyKeySent(boolean success) {
        for (HidCallback cb : externalCallbacks) {
            cb.onKeySent(success);
        }
    }

    private void notifyError(String message, int errorCode) {
        for (HidCallback cb : externalCallbacks) {
            cb.onError(message, errorCode);
        }
    }

    // --- Internal callback that bridges proxy and deviceCallback to state management ---

    private class InternalCallback implements HidCallback {
        @Override
        public void onStateChanged(HidState newState) {
            if (newState == HidState.REGISTERING) {
                registerApp();
            }
            notifyStateChanged(newState);
        }

        @Override
        public void onDeviceConnected(BluetoothDevice device) {
            // Create report sender when device connects
            if (reportSender == null) {
                reportSender = new HidReportSender(profileProxy.getHidDevice());
            }
            notifyDeviceConnected(device);
        }

        @Override
        public void onDeviceDisconnected(BluetoothDevice device) {
            notifyDeviceDisconnected(device);
        }

        @Override
        public void onKeySent(boolean success) {
            notifyKeySent(success);
        }

        @Override
        public void onError(String message, int errorCode) {
            notifyError(message, errorCode);
        }
    }
}