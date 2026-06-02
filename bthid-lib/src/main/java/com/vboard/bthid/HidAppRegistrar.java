package com.vboard.bthid;

import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothHidDeviceAppSdpSettings;
import android.bluetooth.BluetoothHidDeviceAppQosSettings;
import android.content.Context;
import java.util.concurrent.Executor;

import com.vboard.bthid.util.HidConstants;

public class HidAppRegistrar {

    private final BluetoothHidDevice hidDevice;
    private final HidDeviceCallbackImpl callback;
    private final Executor executor;

    public HidAppRegistrar(BluetoothHidDevice hidDevice, HidDeviceCallbackImpl callback, Executor executor) {
        this.hidDevice = hidDevice;
        this.callback = callback;
        this.executor = executor;
    }

    /**
     * Registers the HID keyboard application with the Bluetooth stack.
     * After registration, the device can accept HID connections from hosts.
     *
     * @return true if registerApp was called successfully (async result via callback)
     */
    public boolean registerApp() {
        BluetoothHidDeviceAppSdpSettings sdpSettings = new BluetoothHidDeviceAppSdpSettings(
                HidConstants.SDP_NAME,
                HidConstants.SDP_DESCRIPTION,
                HidConstants.SDP_PROVIDER,
                HidConstants.SUBCLASS_KEYBOARD,
                HidReportMap.getKeyboardReportDescriptor()
        );

        BluetoothHidDeviceAppQosSettings qosSettings = new BluetoothHidDeviceAppQosSettings(
                BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
                0, // token rate unused
                0, // token bucket size unused
                0, // peak bandwidth unused
                0, // latency: low
                0  // delay variation unused
        );

        return hidDevice.registerApp(sdpSettings, qosSettings, null, executor, callback);
    }

    /**
     * Unregisters the HID keyboard application.
     */
    public boolean unregisterApp() {
        return hidDevice.unregisterApp();
    }
}