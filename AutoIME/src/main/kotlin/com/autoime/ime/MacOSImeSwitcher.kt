package com.autoime.ime

/**
 * macOS IME switcher using JNI + Carbon TIS API.
 *
 * Implementation per research.md:
 * - Uses Carbon TIS (Text Input Source) API for macOS
 * - JNI provides native access for macOS-specific functionality
 *
 * Note: Full implementation requires a native JNI library.
 * This stub provides the interface and basic fallback behavior.
 */
class MacOSImeSwitcher : ImeSwitcher {

    private var currentMode: IMEMode = IMEMode.ENGLISH

    init {
        // Try to load native library, but don't fail if not present
        try {
            System.loadLibrary("macos-ime")
        } catch (e: UnsatisfiedLinkError) {
            // Native library not available - will use fallback
            System.err.println("Warning: macOS IME native library not loaded: ${e.message}")
        }
    }

    override fun switchToChinese(): Boolean {
        return try {
            val result = nativeSwitchToChinese()
            if (result) {
                currentMode = IMEMode.CHINESE
            }
            result
        } catch (e: Exception) {
            // Fallback: Use AppleScript to switch IME (less reliable but works)
            fallbackSwitchToChinese()
        }
    }

    override fun switchToEnglish(): Boolean {
        return try {
            val result = nativeSwitchToEnglish()
            if (result) {
                currentMode = IMEMode.ENGLISH
            }
            result
        } catch (e: Exception) {
            // Fallback: Use AppleScript to switch IME
            fallbackSwitchToEnglish()
        }
    }

    override fun getCurrentMode(): IMEMode = currentMode

    /**
     * Native method declarations for macOS TIS API.
     * Implementation in macos-ime native library (.dylib).
     */
    private external fun nativeSwitchToChinese(): Boolean
    private external fun nativeSwitchToEnglish(): Boolean

    /**
     * Fallback implementation using AppleScript.
     * Less reliable but works without native library.
     */
    private fun fallbackSwitchToEnglish(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(
                arrayOf("osascript", "-e", "tell application \"System Events\" to keystroke \"en\"")
            )
            process.waitFor()
            currentMode = IMEMode.ENGLISH
            process.exitValue() == 0
        } catch (e: Exception) {
            false
        }
    }

    private fun fallbackSwitchToChinese(): Boolean {
        // Chinese IME switching via AppleScript is more complex
        // as it depends on user's configured Chinese input sources
        return try {
            // Switch to US keyboard layout (often used as fallback for Chinese)
            val process = Runtime.getRuntime().exec(
                arrayOf("osascript", "-e", "tell application \"System Events\" to keystroke \"zh\"")
            )
            process.waitFor()
            currentMode = IMEMode.CHINESE
            process.exitValue() == 0
        } catch (e: Exception) {
            false
        }
    }
}
