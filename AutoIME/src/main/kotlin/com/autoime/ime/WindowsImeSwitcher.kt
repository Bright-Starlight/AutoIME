package com.autoime.ime

import com.sun.jna.Native
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinDef.HWND
import com.sun.jna.platform.win32.WinDef.LPARAM
import com.sun.jna.platform.win32.WinDef.WPARAM
import com.sun.jna.platform.win32.WinUser
import com.sun.jna.win32.StdCallLibrary

/**
 * Windows IME switcher using JNA + Imm32 API.
 *
 * Implementation per research.md:
 * - Uses Windows Imm32 API for IME control
 * - JNA provides Java native access without JNI boilerplate
 */
class WindowsImeSwitcher : ImeSwitcher {

    private var currentMode: IMEMode = IMEMode.ENGLISH

    override fun switchToChinese(): Boolean {
        return try {
            val user32 = User32.INSTANCE
            val imm32 = Imm32.INSTANCE

            // Get the foreground window handle
            val hwnd = user32.GetForegroundWindow() ?: return false

            // Get the default IME window handle
            val imeWnd = imm32.ImmGetDefaultIMEWnd(hwnd) ?: return false

            // Open Chinese IME - send WM_IME_CONTROL with IMC_SETOPENSTATUS
            // IMC_SETOPENSTATUS = 0x001
            val result = user32.SendMessage(
                imeWnd,
                WinUser.WM_IME_CONTROL,
                WPARAM(0x001),  // IMC_SETOPENSTATUS
                LPARAM(0)
            )

            if (result != null && result.toInt() != 0) {
                currentMode = IMEMode.CHINESE
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    override fun switchToEnglish(): Boolean {
        return try {
            val user32 = User32.INSTANCE
            val imm32 = Imm32.INSTANCE

            val hwnd = user32.GetForegroundWindow() ?: return false
            val imeWnd = imm32.ImmGetDefaultIMEWnd(hwnd) ?: return false

            // Close IME - send WM_IME_CONTROL with IMC_SETOPENSTATUS and lParam=0
            user32.SendMessage(
                imeWnd,
                WinUser.WM_IME_CONTROL,
                WPARAM(0x001),  // IMC_SETOPENSTATUS
                LPARAM(0)
            )

            currentMode = IMEMode.ENGLISH
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun getCurrentMode(): IMEMode = currentMode

    /**
     * JNA interface for Imm32 functions.
     */
    private interface Imm32 : StdCallLibrary {
        companion object {
            val INSTANCE: Imm32 = Native.load("imm32", Imm32::class.java)
        }

        /**
         * Get the default IME window handle for the specified window.
         */
        fun ImmGetDefaultIMEWnd(hwnd: HWND): HWND?
    }

    /**
     * JNA interface for User32 functions.
     */
    private interface User32 : StdCallLibrary {
        companion object {
            val INSTANCE: User32 = Native.load("user32", User32::class.java)
        }

        fun GetForegroundWindow(): HWND?
        fun SendMessage(hwnd: HWND, msg: Int, wParam: WPARAM, lParam: LPARAM): LPARAM?
    }
}
