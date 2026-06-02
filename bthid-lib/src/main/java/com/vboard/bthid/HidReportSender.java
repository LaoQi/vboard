package com.vboard.bthid;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;

import com.vboard.bthid.util.HidConstants;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HidReportSender {

    private final BluetoothHidDevice hidDevice;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int keyDelayMs = HidConstants.DEFAULT_KEY_DELAY_MS;
    private int stringDelayMs = HidConstants.DEFAULT_STRING_DELAY_MS;

    public HidReportSender(BluetoothHidDevice hidDevice) {
        this.hidDevice = hidDevice;
    }

    public void setKeyDelayMs(int delayMs) {
        this.keyDelayMs = delayMs;
    }

    public void setStringDelayMs(int delayMs) {
        this.stringDelayMs = delayMs;
    }

    /**
     * Sends a key press report followed by a key release report.
     *
     * @param device the connected host device
     * @param hidKeyCode the HID keycode to send
     * @return true if both reports were sent successfully
     */
    public boolean sendKey(BluetoothDevice device, int hidKeyCode) {
        return sendKeyWithModifier(device, hidKeyCode, 0);
    }

    /**
     * Sends a key press with modifier, then release.
     */
    public boolean sendKeyWithModifier(BluetoothDevice device, int hidKeyCode, int modifierMask) {
        byte modifier = (byte) modifierMask;
        byte[] pressReport = buildReport(modifier, (byte) hidKeyCode);
        byte[] releaseReport = buildReport((byte) 0, (byte) 0);

        boolean pressResult = sendReportSync(device, pressReport);
        if (pressResult) {
            try {
                Thread.sleep(keyDelayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        boolean releaseResult = sendReportSync(device, releaseReport);
        return pressResult && releaseResult;
    }

    /**
     * Sends a raw key press report (no release).
     *
     * @param device the connected host device
     * @param modifier modifier bitmask
     * @param keyCodes up to 6 simultaneous keycodes
     */
    public boolean sendKeyPress(BluetoothDevice device, byte modifier, byte[] keyCodes) {
        byte[] report = buildReport(modifier, keyCodes);
        return sendReportSync(device, report);
    }

    /**
     * Sends an empty report (all keys released).
     */
    public boolean sendKeyRelease(BluetoothDevice device) {
        byte[] report = buildReport((byte) 0, new byte[]{0});
        return sendReportSync(device, report);
    }

    /**
     * Sends an ASCII string as a sequence of key press/release events.
     * Each character is mapped via KeyCodeMapper and sent individually.
     */
    public void sendAsciiStringAsync(BluetoothDevice device, String text, HidCallback callback) {
        executor.execute(() -> {
            boolean allSuccess = true;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                int[] mapping = KeyCodeMapper.charToHidKeyCode(c);
                if (mapping == null) {
                    continue; // skip unmappable characters
                }
                boolean result = sendKeyWithModifier(device, mapping[0], mapping[1]);
                if (!result) {
                    allSuccess = false;
                    break;
                }
                if (i < text.length() - 1) {
                    try {
                        Thread.sleep(stringDelayMs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        allSuccess = false;
                        break;
                    }
                }
            }
            if (callback != null) {
                callback.onKeySent(allSuccess);
            }
        });
    }

    private byte[] buildReport(byte modifier, byte keyCode) {
        byte[] report = new byte[HidConstants.INPUT_REPORT_SIZE];
        report[0] = modifier;
        report[1] = 0; // reserved
        report[2] = keyCode;
        return report;
    }

    private byte[] buildReport(byte modifier, byte[] keyCodes) {
        byte[] report = new byte[HidConstants.INPUT_REPORT_SIZE];
        report[0] = modifier;
        report[1] = 0; // reserved
        int keyCount = Math.min(keyCodes.length, 6);
        for (int i = 0; i < keyCount; i++) {
            report[2 + i] = keyCodes[i];
        }
        return report;
    }

    private boolean sendReportSync(BluetoothDevice device, byte[] report) {
        try {
            return hidDevice.sendReport(device, HidConstants.REPORT_ID_INPUT, report);
        } catch (SecurityException e) {
            return false;
        }
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}