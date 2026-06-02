package com.vboard.bthid;

public final class HidReportMap {

    public static byte[] getKeyboardReportDescriptor() {
        return new byte[] {
            0x05, 0x01,        // Usage Page (Generic Desktop Ctrls)
            0x09, 0x06,        // Usage (Keyboard)
                (byte) 0xA1, 0x01,        // Collection (Application)

            // Modifier keys: 8 bits (Ctrl L/R, Shift L/R, Alt L/R, GUI L/R)
            0x05, 0x07,        //   Usage Page (Key Codes)
            0x19, (byte) 0xE0, //   Usage Minimum (0xE0)
            0x29, (byte) 0xE7, //   Usage Maximum (0xE7)
            0x15, 0x00,        //   Logical Minimum (0)
            0x25, 0x01,        //   Logical Maximum (1)
            0x75, 0x01,        //   Report Size (1)
                (byte) 0x95, 0x08,        //   Report Count (8)
                (byte) 0x81, 0x02,        //   Input (Data, Variable, Absolute)

            // Reserved byte: 8 bits, always 0
                (byte) (byte) 0x95, 0x01,        //   Report Count (1)
            0x75, 0x08,        //   Report Size (8)
                (byte) 0x81, 0x01,        //   Input (Constant)

            // LED output report: 5 bits
            (byte) 0x95, 0x05,        //   Report Count (5)
            0x75, 0x01,        //   Report Size (1)
            0x05, 0x08,        //   Usage Page (LEDs)
            0x19, 0x01,        //   Usage Minimum (Num Lock)
            0x29, 0x05,        //   Usage Maximum (Kana)
            (byte) 0x91, 0x02,        //   Output (Data, Variable, Absolute)

            // LED padding: 3 bits
            (byte) 0x95, 0x01,        //   Report Count (1)
            0x75, 0x03,        //   Report Size (3)
            (byte) 0x91, 0x01,        //   Output (Constant)

            // Key array: 6 bytes for up to 6 simultaneous keys
            (byte) 0x95, 0x06,        //   Report Count (6)
            0x75, 0x08,        //   Report Size (8)
            0x15, 0x00,        //   Logical Minimum (0)
            0x25, 0x65,        //   Logical Maximum (101)
            0x05, 0x07,        //   Usage Page (Key Codes)
            0x19, 0x00,        //   Usage Minimum (0)
            0x29, 0x65,        //   Usage Maximum (101)
            (byte) 0x81, 0x00,        //   Input (Data, Array)

            (byte) 0xC0               // End Collection
        };
    }

    private HidReportMap() {}
}