package com.vboard.app.viewmodel;

import android.app.Application;
import android.bluetooth.BluetoothDevice;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.vboard.bthid.HidCallback;
import com.vboard.bthid.HidManager;
import com.vboard.bthid.HidState;

public class HidViewModel extends AndroidViewModel {

    private final HidManager hidManager;
    private final MutableLiveData<HidState> connectionState = new MutableLiveData<>(HidState.IDLE);
    private final MutableLiveData<String> connectedDeviceName = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> permissionNeeded = new MutableLiveData<>(false);

    public HidViewModel(Application application) {
        super(application);
        hidManager = new HidManager(application);
        hidManager.registerCallback(new HidCallback() {
            @Override
            public void onStateChanged(HidState newState) {
                connectionState.postValue(newState);
            }

            @Override
            public void onDeviceConnected(BluetoothDevice device) {
                try {
                    connectedDeviceName.postValue(device.getName());
                } catch (SecurityException e) {
                    connectedDeviceName.postValue(device.getAddress());
                }
            }

            @Override
            public void onDeviceDisconnected(BluetoothDevice device) {
                connectedDeviceName.postValue(null);
            }

            @Override
            public void onKeySent(boolean success) {
                // Could expose this if needed for UI feedback
            }

            @Override
            public void onError(String message, int errorCode) {
                errorMessage.postValue(message);
            }
        });
    }

    public LiveData<HidState> getConnectionState() {
        return connectionState;
    }

    public LiveData<String> getConnectedDeviceName() {
        return connectedDeviceName;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getPermissionNeeded() {
        return permissionNeeded;
    }

    public void checkPermissions() {
        boolean hasPermission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasPermission = getApplication().checkSelfPermission("android.permission.BLUETOOTH_CONNECT")
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            hasPermission = true;
        }
        permissionNeeded.postValue(!hasPermission);
    }

    public void initialize() {
        hidManager.initialize();
    }

    public void startConnectionService() {
        hidManager.startConnectionService();
    }

    public boolean connect(BluetoothDevice device) {
        return hidManager.connect(device);
    }

    public void disconnect() {
        hidManager.disconnect();
    }

    public boolean sendKey(int hidKeyCode) {
        return hidManager.sendKey(hidKeyCode);
    }

    public boolean sendKeyWithModifier(int hidKeyCode, int modifierMask) {
        return hidManager.sendKeyWithModifier(hidKeyCode, modifierMask);
    }

    public void sendAsciiString(String text) {
        hidManager.sendAsciiString(text);
    }

    public boolean sendKeyPress(byte modifier, byte[] keyCodes) {
        return hidManager.sendKeyPress(modifier, keyCodes);
    }

    public boolean sendKeyRelease() {
        return hidManager.sendKeyRelease();
    }

    public void setStringDelayMs(int delayMs) {
        hidManager.setStringDelayMs(delayMs);
    }

    public HidState getCurrentState() {
        return hidManager.getState();
    }

    @Override
    protected void onCleared() {
        hidManager.shutdown();
    }
}