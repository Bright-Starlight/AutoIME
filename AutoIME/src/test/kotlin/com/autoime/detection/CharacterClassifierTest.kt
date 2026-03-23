package com.autoime.detection

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for CharacterClassifier.
 *
 * T009b: Add unit tests for CharacterClassifier
 * - Verify correct classification of Chinese characters
 * - Verify correct classification of English characters
 * - Verify correct classification of digits
 * - Verify correct classification of punctuation/symbols
 */
class CharacterClassifierTest {

    @Test
    fun `test Chinese characters are correctly classified`() {
        // CJK Unified Ideographs range: U+4E00 to U+9FFF
        val chineseChars = listOf(
            '中', '文', '测', '試', '漢', '語', // Common Chinese
            '\u4E00', '\u4E8C', '\u4E09', // Numbers in Chinese range
            '\u9FFF' // End of range
        )

        for (char in chineseChars) {
            assertEquals(
                "Character U+${char.code.toString(16)} should be classified as CHINESE",
                CharacterType.CHINESE,
                CharacterClassifier.classify(char)
            )
        }
    }

    @Test
    fun `test English letters are correctly classified`() {
        val englishChars = listOf(
            'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M',
            'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
            'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm',
            'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'
        )

        for (char in englishChars) {
            assertEquals(
                "Character '$char' should be classified as ENGLISH",
                CharacterType.ENGLISH,
                CharacterClassifier.classify(char)
            )
        }
    }

    @Test
    fun `test digits are classified as OTHER`() {
        val digits = listOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

        for (char in digits) {
            assertEquals(
                "Digit '$char' should be classified as OTHER",
                CharacterType.OTHER,
                CharacterClassifier.classify(char)
            )
        }
    }

    @Test
    fun `test punctuation and symbols are classified as OTHER`() {
        val punctuation = listOf(
            '.', ',', '!', '?', ':', ';', '"', '\'',
            '(', ')', '[', ']', '{', '}',
            '-', '_', '+', '=', '*', '/', '\\',
            '@', '#', '$', '%', '^', '&', '|', '~',
            ' ', '\t', '\n'
        )

        for (char in punctuation) {
            assertEquals(
                "Punctuation '$char' should be classified as OTHER",
                CharacterType.OTHER,
                CharacterClassifier.classify(char)
            )
        }
    }

    @Test
    fun `test extended characters outside CJK range are OTHER`() {
        // Characters just outside the CJK range
        val outsideRange = listOf(
            '\u4DFF', // Just before CJK range
            '\uA000', // Outside CJK range (Yi)
            '\uAC00', // Outside CJK range (Hangul Syllables)
            '\uF900'  // Outside CJK range (CJK Compatibility Ideographs)
        )

        for (char in outsideRange) {
            assertEquals(
                "Character U+${char.code.toString(16)} should be classified as OTHER",
                CharacterType.OTHER,
                CharacterClassifier.classify(char)
            )
        }
    }
}
