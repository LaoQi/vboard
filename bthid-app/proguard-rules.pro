# VBoard ProGuard rules

# Keep HID library classes
-keep class com.vboard.bthid.** { *; }

# Keep Bluetooth HID device callback
-keep class * extends android.bluetooth.BluetoothHidDeviceCallback { *; }