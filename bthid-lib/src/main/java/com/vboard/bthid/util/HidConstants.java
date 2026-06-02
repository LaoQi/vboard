package com.vboard.bthid.util;

public final class HidConstants {

    // HID Device Subclass
    public static final byte SUBCLASS_KEYBOARD = (byte) 0xC0;

    // HID Report IDs
    public static final int REPORT_ID_INPUT = 1;
    public static final int REPORT_ID_OUTPUT = 1;

    // HID Report sizes
    public static final int INPUT_REPORT_SIZE = 8;  // modifier + reserved + 6 keycodes
    public static final int OUTPUT_REPORT_SIZE = 1;  // LED status

    // Modifier key bitmask values
    public static final byte MODIFIER_LEFT_CTRL   = 0x01;
    public static final byte MODIFIER_LEFT_SHIFT  = 0x02;
    public static final byte MODIFIER_LEFT_ALT    = 0x04;
    public static final byte MODIFIER_LEFT_GUI    = 0x08;
    public static final byte MODIFIER_RIGHT_CTRL  = 0x10;
    public static final byte MODIFIER_RIGHT_SHIFT = 0x20;
    public static final byte MODIFIER_RIGHT_ALT   = 0x40;
    public static final byte MODIFIER_RIGHT_GUI   = (byte) 0x80;

    // Standard HID keycodes
    public static final int KEY_A = 0x04;
    public static final int KEY_B = 0x05;
    public static final int KEY_C = 0x06;
    public static final int KEY_D = 0x07;
    public static final int KEY_E = 0x08;
    public static final int KEY_F = 0x09;
    public static final int KEY_G = 0x0A;
    public static final int KEY_H = 0x0B;
    public static final int KEY_I = 0x0C;
    public static final int KEY_J = 0x0D;
    public static final int KEY_K = 0x0E;
    public static final int KEY_L = 0x0F;
    public static final int KEY_M = 0x10;
    public static final int KEY_N = 0x11;
    public static final int KEY_O = 0x12;
    public static final int KEY_P = 0x13;
    public static final int KEY_Q = 0x14;
    public static final int KEY_R = 0x15;
    public static final int KEY_S = 0x16;
    public static final int KEY_T = 0x17;
    public static final int KEY_U = 0x18;
    public static final int KEY_V = 0x19;
    public static final int KEY_W = 0x1A;
    public static final int KEY_X = 0x1B;
    public static final int KEY_Y = 0x1C;
    public static final int KEY_Z = 0x1D;

    public static final int KEY_1 = 0x1E;
    public static final int KEY_2 = 0x1F;
    public static final int KEY_3 = 0x20;
    public static final int KEY_4 = 0x21;
    public static final int KEY_5 = 0x22;
    public static final int KEY_6 = 0x23;
    public static final int KEY_7 = 0x24;
    public static final int KEY_8 = 0x25;
    public static final int KEY_9 = 0x26;
    public static final int KEY_0 = 0x27;

    public static final int KEY_ENTER       = 0x28;
    public static final int KEY_ESCAPE      = 0x29;
    public static final int KEY_BACKSPACE   = 0x2A;
    public static final int KEY_TAB         = 0x2B;
    public static final int KEY_SPACE       = 0x2C;
    public static final int KEY_MINUS       = 0x2D;
    public static final int KEY_EQUAL       = 0x2E;
    public static final int KEY_SEMICOLON   = 0x33;
    public static final int KEY_QUOTE       = 0x34;
    public static final int KEY_COMMA       = 0x36;
    public static final int KEY_PERIOD      = 0x37;
    public static final int KEY_SLASH       = 0x38;

    // Key delay between press and release (ms)
    public static final int DEFAULT_KEY_DELAY_MS = 10;
    // Key delay between characters in string sending (ms)
    public static final int DEFAULT_STRING_DELAY_MS = 20;

    // SDP settings
    public static final String SDP_NAME = "VBoard";
    public static final String SDP_DESCRIPTION = "Virtual HID Keyboard";
    public static final String SDP_PROVIDER = "VBoard";

    private HidConstants() {}
}