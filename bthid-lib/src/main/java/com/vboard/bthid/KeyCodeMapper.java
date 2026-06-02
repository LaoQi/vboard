package com.vboard.bthid;

import com.vboard.bthid.util.HidConstants;

import java.util.HashMap;
import java.util.Map;

public final class KeyCodeMapper {

    private static final Map<Character, int[]> CHAR_MAP = new HashMap<>();

    static {
        // Lowercase letters a-z: no modifier
        for (char c = 'a'; c <= 'z'; c++) {
            CHAR_MAP.put(c, new int[]{HidConstants.KEY_A + (c - 'a'), 0});
        }
        // Uppercase letters A-Z: left shift
        for (char c = 'A'; c <= 'Z'; c++) {
            CHAR_MAP.put(c, new int[]{HidConstants.KEY_A + (c - 'A'), HidConstants.MODIFIER_LEFT_SHIFT});
        }
        // Digits 1-9
        for (char c = '1'; c <= '9'; c++) {
            CHAR_MAP.put(c, new int[]{HidConstants.KEY_1 + (c - '1'), 0});
        }
        CHAR_MAP.put('0', new int[]{HidConstants.KEY_0, 0});

        // Shift + digit row: ! @ # $ % ^ & * ( )
        CHAR_MAP.put('!', new int[]{HidConstants.KEY_1, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('@', new int[]{HidConstants.KEY_2, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('#', new int[]{HidConstants.KEY_3, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('$', new int[]{HidConstants.KEY_4, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('%', new int[]{HidConstants.KEY_5, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('^', new int[]{HidConstants.KEY_6, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('&', new int[]{HidConstants.KEY_7, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('*', new int[]{HidConstants.KEY_8, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put((char) 40, new int[]{HidConstants.KEY_9, HidConstants.MODIFIER_LEFT_SHIFT}); // (
        CHAR_MAP.put((char) 41, new int[]{HidConstants.KEY_0, HidConstants.MODIFIER_LEFT_SHIFT}); // )

        // Special keys
        CHAR_MAP.put('\n', new int[]{HidConstants.KEY_ENTER, 0});
        CHAR_MAP.put('\b', new int[]{HidConstants.KEY_BACKSPACE, 0});
        CHAR_MAP.put('\t', new int[]{HidConstants.KEY_TAB, 0});
        CHAR_MAP.put(' ',  new int[]{HidConstants.KEY_SPACE, 0});
        CHAR_MAP.put((char) 27, new int[]{HidConstants.KEY_ESCAPE, 0});
        // Punctuation: standard US keyboard layout
        // Row after digits: - = [ ] \
        CHAR_MAP.put('-', new int[]{0x2D, 0});
        CHAR_MAP.put('=', new int[]{0x2E, 0});
        CHAR_MAP.put('[', new int[]{0x2F, 0});
        CHAR_MAP.put(']', new int[]{0x30, 0});
        CHAR_MAP.put('\\', new int[]{0x31, 0});

        // Shift versions: _ + { } |
        CHAR_MAP.put('_', new int[]{0x2D, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('+', new int[]{0x2E, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('{', new int[]{0x2F, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('}', new int[]{0x30, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('|', new int[]{0x31, HidConstants.MODIFIER_LEFT_SHIFT});

        // Home row punctuation: ; ' ` , . /
        CHAR_MAP.put(';', new int[]{0x33, 0});
        CHAR_MAP.put('\'', new int[]{0x34, 0});
        CHAR_MAP.put('`', new int[]{0x35, 0});
        CHAR_MAP.put(',', new int[]{0x36, 0});
        CHAR_MAP.put('.', new int[]{0x37, 0});
        CHAR_MAP.put('/', new int[]{0x38, 0});

        // Shift versions: : " ~ < > ?
        CHAR_MAP.put(':', new int[]{0x33, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('"', new int[]{0x34, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('~', new int[]{0x35, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('<', new int[]{0x36, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('>', new int[]{0x37, HidConstants.MODIFIER_LEFT_SHIFT});
        CHAR_MAP.put('?', new int[]{0x38, HidConstants.MODIFIER_LEFT_SHIFT});
    }

    /**
     * Maps a character to HID keycode and modifier mask.
     *
     * @param c the character to map
     * @return int[2] where [0] is HID keycode, [1] is modifier bitmask;
     *         returns null if the character has no mapping
     */
    public static int[] charToHidKeyCode(char c) {
        return CHAR_MAP.get(c);
    }

    /**
     * Checks if a character has a valid HID mapping.
     */
    public static boolean isMapped(char c) {
        return CHAR_MAP.containsKey(c);
    }

    private KeyCodeMapper() {}
}