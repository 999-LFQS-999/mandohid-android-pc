package com.luisfernando.mandohid.bluetooth

object HidConstants {
    const val SDP_NAME_PS4 = "Wireless Controller"
    const val SDP_NAME_COMBO = "MandoHID 3in1"
    const val SDP_DESCRIPTION = "Wireless Gamepad Controller"
    const val SDP_PROVIDER = "Sony Interactive Entertainment"

    // Bluetooth SDP Subclasses
    val SDP_SUBCLASS_GAMEPAD = 0x08.toByte() // Standalone Wireless Gamepad
    val SDP_SUBCLASS_COMBO = 0xC0.toByte()   // Driverless Keyboard + Mouse Combo

    const val REPORT_ID_KEYBOARD = 1
    const val REPORT_ID_MOUSE = 2
    const val REPORT_ID_GAMEPAD = 3

    // Official Sony PlayStation DualShock 4 (CUH-ZCT2E) Wireless Controller HID Descriptor
    val PS4_GAMEPAD_DESCRIPTOR = byteArrayOf(
        0x05.toByte(), 0x01.toByte(), // USAGE_PAGE (Generic Desktop)
        0x09.toByte(), 0x05.toByte(), // USAGE (Gamepad)
        0xA1.toByte(), 0x01.toByte(), // COLLECTION (Application)
        0x85.toByte(), REPORT_ID_GAMEPAD.toByte(), // REPORT_ID (3)

        // 4 Analog Axes: Left Stick X (0x30), Left Stick Y (0x31), Right Stick X (0x32), Right Stick Y (0x35)
        0x09.toByte(), 0x30.toByte(), // USAGE (X)
        0x09.toByte(), 0x31.toByte(), // USAGE (Y)
        0x09.toByte(), 0x32.toByte(), // USAGE (Z)
        0x09.toByte(), 0x35.toByte(), // USAGE (Rz)
        0x15.toByte(), 0x00.toByte(), // LOGICAL_MINIMUM (0)
        0x25.toByte(), 0xFF.toByte(), // LOGICAL_MAXIMUM (255)
        0x75.toByte(), 0x08.toByte(), // REPORT_SIZE (8)
        0x95.toByte(), 0x04.toByte(), // REPORT_COUNT (4)
        0x81.toByte(), 0x02.toByte(), // INPUT (Data,Var,Abs)

        // Hat Switch / D-Pad (0..7 = N, NE, E, SE, S, SW, W, NW; 8 = Neutral)
        0x09.toByte(), 0x39.toByte(), // USAGE (Hat Switch)
        0x15.toByte(), 0x00.toByte(), // LOGICAL_MINIMUM (0)
        0x25.toByte(), 0x07.toByte(), // LOGICAL_MAXIMUM (7)
        0x35.toByte(), 0x00.toByte(), // PHYSICAL_MINIMUM (0)
        0x46.toByte(), 0x3B.toByte(), 0x01.toByte(), // PHYSICAL_MAXIMUM (315)
        0x65.toByte(), 0x14.toByte(), // UNIT (Degrees)
        0x75.toByte(), 0x04.toByte(), // REPORT_SIZE (4)
        0x95.toByte(), 0x01.toByte(), // REPORT_COUNT (1)
        0x81.toByte(), 0x02.toByte(), // INPUT (Data,Var,Abs)

        // 14 PlayStation Buttons: Square (1), Cross (2), Circle (3), Triangle (4), L1 (5), R1 (6), L2 (7), R2 (8), Share (9), Options (10), L3 (11), R3 (12), PS Button (13), Touchpad (14)
        0x05.toByte(), 0x09.toByte(), // USAGE_PAGE (Button)
        0x19.toByte(), 0x01.toByte(), // USAGE_MINIMUM (Button 1)
        0x29.toByte(), 0x0E.toByte(), // USAGE_MAXIMUM (Button 14)
        0x15.toByte(), 0x00.toByte(), // LOGICAL_MINIMUM (0)
        0x25.toByte(), 0x01.toByte(), // LOGICAL_MAXIMUM (1)
        0x75.toByte(), 0x01.toByte(), // REPORT_SIZE (1)
        0x95.toByte(), 0x0E.toByte(), // REPORT_COUNT (14)
        0x81.toByte(), 0x02.toByte(), // INPUT (Data,Var,Abs)

        // Padding (2 bits)
        0x75.toByte(), 0x01.toByte(), // REPORT_SIZE (1)
        0x95.toByte(), 0x02.toByte(), // REPORT_COUNT (2)
        0x81.toByte(), 0x03.toByte(), // INPUT (Cnst,Var,Abs)

        // L2 Trigger Analog (0x33), R2 Trigger Analog (0x34)
        0x05.toByte(), 0x01.toByte(), // USAGE_PAGE (Generic Desktop)
        0x09.toByte(), 0x33.toByte(), // USAGE (Rx - L2 Trigger Analog)
        0x09.toByte(), 0x34.toByte(), // USAGE (Ry - R2 Trigger Analog)
        0x15.toByte(), 0x00.toByte(), // LOGICAL_MINIMUM (0)
        0x25.toByte(), 0xFF.toByte(), // LOGICAL_MAXIMUM (255)
        0x75.toByte(), 0x08.toByte(), // REPORT_SIZE (8)
        0x95.toByte(), 0x02.toByte(), // REPORT_COUNT (2)
        0x81.toByte(), 0x02.toByte(), // INPUT (Data,Var,Abs)
        0xC0.toByte()                  // END_COLLECTION
    )

    // Composite Descriptor Bytes for Report IDs 1, 2, and 3
    val COMPOSITE_DESCRIPTOR = byteArrayOf(
        // REPORT ID 1: KEYBOARD
        0x05.toByte(), 0x01.toByte(),
        0x09.toByte(), 0x06.toByte(),
        0xA1.toByte(), 0x01.toByte(),
        0x85.toByte(), REPORT_ID_KEYBOARD.toByte(),
        0x05.toByte(), 0x07.toByte(),
        0x19.toByte(), 0xE0.toByte(),
        0x29.toByte(), 0xE7.toByte(),
        0x15.toByte(), 0x00.toByte(),
        0x25.toByte(), 0x01.toByte(),
        0x75.toByte(), 0x01.toByte(),
        0x95.toByte(), 0x08.toByte(),
        0x81.toByte(), 0x02.toByte(),
        0x95.toByte(), 0x01.toByte(),
        0x75.toByte(), 0x08.toByte(),
        0x81.toByte(), 0x01.toByte(),
        0x95.toByte(), 0x05.toByte(),
        0x75.toByte(), 0x01.toByte(),
        0x05.toByte(), 0x08.toByte(),
        0x19.toByte(), 0x01.toByte(),
        0x29.toByte(), 0x05.toByte(),
        0x91.toByte(), 0x02.toByte(),
        0x95.toByte(), 0x01.toByte(),
        0x75.toByte(), 0x03.toByte(),
        0x91.toByte(), 0x01.toByte(),
        0x95.toByte(), 0x06.toByte(),
        0x75.toByte(), 0x08.toByte(),
        0x15.toByte(), 0x00.toByte(),
        0x25.toByte(), 0xFF.toByte(),
        0x05.toByte(), 0x07.toByte(),
        0x19.toByte(), 0x00.toByte(),
        0x29.toByte(), 0xFF.toByte(),
        0x81.toByte(), 0x00.toByte(),
        0xC0.toByte(),

        // REPORT ID 2: MOUSE
        0x05.toByte(), 0x01.toByte(),
        0x09.toByte(), 0x02.toByte(),
        0xA1.toByte(), 0x01.toByte(),
        0x09.toByte(), 0x01.toByte(),
        0xA1.toByte(), 0x00.toByte(),
        0x85.toByte(), REPORT_ID_MOUSE.toByte(),
        0x05.toByte(), 0x09.toByte(),
        0x19.toByte(), 0x01.toByte(),
        0x29.toByte(), 0x05.toByte(),
        0x15.toByte(), 0x00.toByte(),
        0x25.toByte(), 0x01.toByte(),
        0x75.toByte(), 0x01.toByte(),
        0x95.toByte(), 0x05.toByte(),
        0x81.toByte(), 0x02.toByte(),
        0x75.toByte(), 0x03.toByte(),
        0x95.toByte(), 0x01.toByte(),
        0x81.toByte(), 0x03.toByte(),
        0x05.toByte(), 0x01.toByte(),
        0x09.toByte(), 0x30.toByte(),
        0x09.toByte(), 0x31.toByte(),
        0x15.toByte(), 0x81.toByte(),
        0x25.toByte(), 0x7F.toByte(),
        0x75.toByte(), 0x08.toByte(),
        0x95.toByte(), 0x02.toByte(),
        0x81.toByte(), 0x06.toByte(),
        0x09.toByte(), 0x38.toByte(),
        0x15.toByte(), 0x81.toByte(),
        0x25.toByte(), 0x7F.toByte(),
        0x75.toByte(), 0x08.toByte(),
        0x95.toByte(), 0x01.toByte(),
        0x81.toByte(), 0x06.toByte(),
        0xC0.toByte(),
        0xC0.toByte()
    )

    // Keyboard Modifier Masks
    const val MOD_LEFT_CTRL: Byte = 0x01
    const val MOD_LEFT_SHIFT: Byte = 0x02
    const val MOD_LEFT_ALT: Byte = 0x04
    const val MOD_LEFT_GUI: Byte = 0x08
    const val MOD_RIGHT_CTRL: Byte = 0x10
    const val MOD_RIGHT_SHIFT: Byte = 0x20
    const val MOD_RIGHT_ALT: Byte = 0x40
    const val MOD_RIGHT_GUI: Byte = 0x80.toByte()

    // Common Keyboard Usage IDs (HID Spec v1.11)
    const val KEY_NONE: Byte = 0x00
    const val KEY_A: Byte = 0x04
    const val KEY_B: Byte = 0x05
    const val KEY_C: Byte = 0x06
    const val KEY_D: Byte = 0x07
    const val KEY_E: Byte = 0x08
    const val KEY_F: Byte = 0x09
    const val KEY_G: Byte = 0x0A
    const val KEY_H: Byte = 0x0B
    const val KEY_I: Byte = 0x0C
    const val KEY_J: Byte = 0x0D
    const val KEY_K: Byte = 0x0E
    const val KEY_L: Byte = 0x0F
    const val KEY_M: Byte = 0x10
    const val KEY_N: Byte = 0x11
    const val KEY_O: Byte = 0x12
    const val KEY_P: Byte = 0x13
    const val KEY_Q: Byte = 0x14
    const val KEY_R: Byte = 0x15
    const val KEY_S: Byte = 0x16
    const val KEY_T: Byte = 0x17
    const val KEY_U: Byte = 0x18
    const val KEY_V: Byte = 0x19
    const val KEY_W: Byte = 0x1A
    const val KEY_X: Byte = 0x1B
    const val KEY_Y: Byte = 0x1C
    const val KEY_Z: Byte = 0x1D

    const val KEY_1: Byte = 0x1E
    const val KEY_2: Byte = 0x1F
    const val KEY_3: Byte = 0x20
    const val KEY_4: Byte = 0x21
    const val KEY_5: Byte = 0x22
    const val KEY_6: Byte = 0x23
    const val KEY_7: Byte = 0x24
    const val KEY_8: Byte = 0x25
    const val KEY_9: Byte = 0x26
    const val KEY_0: Byte = 0x27

    const val KEY_ENTER: Byte = 0x28
    const val KEY_ESC: Byte = 0x29
    const val KEY_BACKSPACE: Byte = 0x2A
    const val KEY_TAB: Byte = 0x2B
    const val KEY_SPACE: Byte = 0x2C
    const val KEY_MINUS: Byte = 0x2D
    const val KEY_EQUAL: Byte = 0x2E
    const val KEY_RIGHT: Byte = 0x4F
    const val KEY_LEFT: Byte = 0x50
    const val KEY_DOWN: Byte = 0x51
    const val KEY_UP: Byte = 0x52
    const val KEY_F4: Byte = 0x3D

    // Mouse Button Bitmasks
    const val MOUSE_LEFT: Byte = 0x01
    const val MOUSE_RIGHT: Byte = 0x02
    const val MOUSE_MIDDLE: Byte = 0x04

    // PlayStation DualShock 4 Button Bitmasks (14 Buttons)
    const val PS_SQUARE = 1 shl 0         // Button 1 (□ Square)
    const val PS_CROSS = 1 shl 1          // Button 2 (✕ Cross/X)
    const val PS_CIRCLE = 1 shl 2         // Button 3 (◯ Circle)
    const val PS_TRIANGLE = 1 shl 3       // Button 4 (Δ Triangle)
    const val PS_L1 = 1 shl 4             // Button 5
    const val PS_R1 = 1 shl 5             // Button 6
    const val PS_L2 = 1 shl 6             // Button 7
    const val PS_R2 = 1 shl 7             // Button 8
    const val PS_SHARE = 1 shl 8          // Button 9
    const val PS_OPTIONS = 1 shl 9        // Button 10
    const val PS_L3 = 1 shl 10            // Button 11
    const val PS_R3 = 1 shl 11            // Button 12
    const val PS_HOME = 1 shl 12          // Button 13 (PS Button)
    const val PS_TOUCHPAD = 1 shl 13      // Button 14 (Touchpad Click)

    // Gamepad Hat Switch (D-Pad) Values (0..7, neutral = 8)
    const val HAT_UP: Byte = 0
    const val HAT_UP_RIGHT: Byte = 1
    const val HAT_RIGHT: Byte = 2
    const val HAT_DOWN_RIGHT: Byte = 3
    const val HAT_DOWN: Byte = 4
    const val HAT_DOWN_LEFT: Byte = 5
    const val HAT_LEFT: Byte = 6
    const val HAT_UP_LEFT: Byte = 7
    const val HAT_CENTER: Byte = 8
}
