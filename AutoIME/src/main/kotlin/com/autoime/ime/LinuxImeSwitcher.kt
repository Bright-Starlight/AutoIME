package com.autoime.ime

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.NativeLong
import com.sun.jna.Pointer

/**
 * Linux IME switcher using JNA + XKB.
 *
 * Implementation per research.md:
 * - Uses XKB extension for keyboard layout switching
 * - Alternative: IBus D-Bus API
 * - JNA provides Java native access without JNI boilerplate
 */
class LinuxImeSwitcher : ImeSwitcher {

    private var currentMode: IMEMode = IMEMode.ENGLISH

    override fun switchToChinese(): Boolean {
        return try {
            val x11 = X11.INSTANCE
            val display = x11.XOpenDisplay(null) ?: return false

            try {
                // Lock display for thread safety
                x11.XLockDisplay(display)

                // Get keyboard device (use default)
                val keyboardDevice = NativeLong(0x01) // keyboard device id

                // Create keyboard description
                val keyboardDesc = x11.XkbAllocKeyboard()
                if (keyboardDesc == null) {
                    return false
                }

                try {
                    // Get keyboard controls to determine current group
                    val ctrls = x11.XkbGetControls(display, keyboardDevice, keyboardDesc)
                    if (ctrls == null) {
                        // Fallback: try to set group directly
                        val result = x11.XkbLockGroup(display, keyboardDevice, NativeLong(1))
                        if (result) {
                            currentMode = IMEMode.CHINESE
                        }
                        return result
                    }

                    // Switch to group 1 (Chinese layout)
                    val result = x11.XkbLockGroup(display, keyboardDevice, NativeLong(1))
                    if (result) {
                        currentMode = IMEMode.CHINESE
                    }
                    result
                } finally {
                    x11.XkbFreeKeyboard(keyboardDesc)
                }
            } finally {
                x11.XUnlockDisplay(display)
                x11.XCloseDisplay(display)
            }
        } catch (e: Exception) {
            false
        }
    }

    override fun switchToEnglish(): Boolean {
        return try {
            val x11 = X11.INSTANCE
            val display = x11.XOpenDisplay(null) ?: return false

            try {
                x11.XLockDisplay(display)

                val keyboardDevice = NativeLong(0x01)
                val keyboardDesc = x11.XkbAllocKeyboard() ?: return false

                try {
                    // Switch to group 0 (English layout)
                    val result = x11.XkbLockGroup(display, keyboardDevice, NativeLong(0))
                    if (result) {
                        currentMode = IMEMode.ENGLISH
                    }
                    result
                } finally {
                    x11.XkbFreeKeyboard(keyboardDesc)
                }
            } finally {
                x11.XUnlockDisplay(display)
                x11.XCloseDisplay(display)
            }
        } catch (e: Exception) {
            false
        }
    }

    override fun getCurrentMode(): IMEMode = currentMode

    /**
     * JNA interface for X11/XKB functions.
     */
    private interface X11 extends Library {
        companion object {
            val INSTANCE: X11 = Native.load("X11", X11::class.java)
        }

        // Display functions
        fun XOpenDisplay(display_name: String?): Pointer?
        fun XCloseDisplay(display: Pointer): Int
        fun XLockDisplay(display: Pointer)
        fun XUnlockDisplay(display: Pointer)

        // XKB functions
        fun XkbAllocKeyboard(): Pointer?
        fun XkbFreeKeyboard(keyboardDesc: Pointer?)
        fun XkbGetControls(display: Pointer?, deviceSpec: NativeLong, keyboardDesc: Pointer?): Pointer?
        fun XkbLockGroup(display: Pointer?, deviceSpec: NativeLong, group: NativeLong): Boolean
    }
}
