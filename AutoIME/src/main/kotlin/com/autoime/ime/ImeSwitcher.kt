package com.autoime.ime

/**
 * IME mode enumeration representing the current input method state.
 *
 * Per assumption 1: English IME mode means standard QWERTY keyboard input without Chinese character composition.
 * Per assumption 2: Chinese IME mode means active input configuration is Chinese (e.g., Pinyin, Wubi).
 */
enum class IMEMode {
    CHINESE,
    ENGLISH
}

/**
 * Interface for platform-specific IME switching implementations.
 *
 * Architecture: ImeSwitcher interface + platform-specific implementations
 * - Windows: JNA + Imm32 API
 * - macOS: JNI + Carbon TIS API
 * - Linux: JNA + XKB or IBus D-Bus
 */
interface ImeSwitcher {

    /**
     * Switch to Chinese IME mode.
     * @return true if switch was successful, false otherwise
     */
    fun switchToChinese(): Boolean

    /**
     * Switch to English IME mode.
     * @return true if switch was successful, false otherwise
     */
    fun switchToEnglish(): Boolean

    /**
     * Get the current IME mode.
     * @return Current IMEMode
     */
    fun getCurrentMode(): IMEMode
}
