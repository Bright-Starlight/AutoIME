package com.autoime.detection

/**
 * Represents the input context at the time of IME detection.
 *
 * Data model entity per data-model.md:
 * - charBeforeCursor: The character immediately before the cursor position
 * - charType: Classification of the character (CHINESE, ENGLISH, OTHER)
 * - offset: Cursor position offset in the document (>= 0)
 * - timestamp: Detection timestamp (> 0)
 */
data class InputContext(
    val charBeforeCursor: Char,
    val charType: CharacterType,
    val offset: Int,
    val timestamp: Long
) {
    init {
        require(offset >= 0) { "offset must be >= 0" }
        require(timestamp > 0) { "timestamp must be > 0" }
    }

    companion object {
        /**
         * Creates an InputContext at document start (offset = 0).
         * Per FR-004 and boundary case "文档开头时的光标", offset=0 defaults to English IME.
         */
        fun atDocumentStart(timestamp: Long): InputContext {
            return InputContext(
                charBeforeCursor = '\u0000',
                charType = CharacterType.OTHER,
                offset = 0,
                timestamp = timestamp
            )
        }
    }
}
