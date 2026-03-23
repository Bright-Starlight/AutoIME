package com.autoime.detection

/**
 * Character type classification for IME switching decisions.
 *
 * Classification rules (per spec.md FR-002):
 * - CHINESE: CJK Unified Ideographs (U+4E00 - U+9FFF)
 * - ENGLISH: ASCII letters (A-Z, a-z)
 * - OTHER: All other characters
 */
enum class CharacterType {
    CHINESE,
    ENGLISH,
    OTHER
}

/**
 * Classifies characters to determine the appropriate IME mode.
 * Per assumption 3, only the single character immediately before the cursor is checked.
 */
object CharacterClassifier {

    /**
     * Classifies a single character into a CharacterType.
     *
     * @param char The character to classify
     * @return CharacterType classification
     */
    fun classify(char: Char): CharacterType {
        return when {
            isChineseCharacter(char) -> CharacterType.CHINESE
            isEnglishLetter(char) -> CharacterType.ENGLISH
            else -> CharacterType.OTHER
        }
    }

    /**
     * Checks if character is in CJK Unified Ideographs range (U+4E00 - U+9FFF).
     */
    private fun isChineseCharacter(char: Char): Boolean {
        val code = char.code
        return code in 0x4E00..0x9FFF
    }

    /**
     * Checks if character is an ASCII letter (A-Z or a-z).
     */
    private fun isEnglishLetter(char: Char): Boolean {
        return char in 'A'..'Z' || char in 'a'..'z'
    }
}
