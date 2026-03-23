package com.autoime.detection

import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.autoime.ime.ImeSwitcher
import com.autoime.ime.IMEMode
import com.autoime.settings.AutoIMESettingsConfig
import com.intellij.openapi.diagnostic.Logger
import com.intellij.notification.NotificationGroup
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications

/**
 * Caret listener that monitors cursor position changes and triggers IME switching.
 *
 * Implementation per research.md:
 * - Uses EditorFactory.getEventMulticaster().addCaretListener()
 * - Gets character via Document.getCharsSequence().charAt(offset - 1)
 *
 * Handles:
 * - T014: caretPositionChanged() implementation
 * - T015: IME decision logic for CHINESE characters
 * - T016: Mixed content - look back for meaningful character
 * - T017: Selection-based cursor - detect at selection edge
 * - T018/T019: ENGLISH character handling (offset == 0 default)
 * - T020: Read-only files - skip IME switching
 * - T031d: Debounce mechanism for rapid cursor movement
 * - T031e: Switch event logging
 */
class AutoIMECaretListener(
    private val imeSwitcher: ImeSwitcher,
    private val settings: AutoIMESettingsConfig
) : CaretListener {

    private val logger = Logger.getInstance(AutoIMECaretListener::class.java)

    // T031d: Debounce mechanism - last switch timestamp
    private var lastSwitchTimestamp: Long = 0

    // T031e: Switch event log
    private val switchEventLog = mutableListOf<SwitchEvent>()

    override fun caretPositionChanged(event: CaretEvent) {
        // Check if feature is enabled
        if (!settings.isEnabled) {
            return
        }

        val editor = event.editor ?: return

        // Skip if document is read-only (T020 -不可编辑区域)
        if (editor.document.isWritable == false) {
            return
        }

        // T031d: Debounce - check if enough time has passed since last switch
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastSwitchTimestamp < settings.switchDelayMs) {
            return
        }

        val caretModel = editor.caretModel
        val offset = caretModel.offset
        val document = editor.document
        val charSequence = document.charsSequence

        // Get the character before cursor
        val charBeforeCursor = if (offset > 0) {
            charSequence[offset - 1]
        } else {
            // T019: offset == 0 at document start - default to English
            switchToEnglishWithLoggingAndNotification("document_start")
            return
        }

        // T014: Get character and classify
        val charType = CharacterClassifier.classify(charBeforeCursor)

        // Handle based on character type
        when (charType) {
            CharacterType.CHINESE -> {
                // T015: CHINESE character -> switch to Chinese IME
                switchToChineseWithLoggingAndNotification("chinese_char")
            }
            CharacterType.ENGLISH -> {
                // T018: ENGLISH character -> switch to English IME
                switchToEnglishWithLoggingAndNotification("english_char")
            }
            CharacterType.OTHER -> {
                // T016: Mixed content - look back for meaningful character
                handleMixedContent(charSequence, offset)
            }
        }
    }

    /**
     * T016: 处理"混合内容" - 当光标位于标点符号后，查看前一个有意义的字符
     *
     * Per assumption 4: 当光标前是数字或符号时，查看前一个有意义的字符来决定输入法状态。
     * "有意义的字符"指中文（CJK）或英文（ASCII字母）字符。
     */
    private fun handleMixedContent(charSequence: CharSequence, currentOffset: Int) {
        var searchOffset = currentOffset - 1

        while (searchOffset > 0) {
            searchOffset--
            val char = charSequence[searchOffset]
            val charType = CharacterClassifier.classify(char)

            when (charType) {
                CharacterType.CHINESE -> {
                    switchToChineseWithLoggingAndNotification("mixed_content_chinese")
                    return
                }
                CharacterType.ENGLISH -> {
                    switchToEnglishWithLoggingAndNotification("mixed_content_english")
                    return
                }
                CharacterType.OTHER -> {
                    // Continue searching
                }
            }
        }

        // T019: If no meaningful character found, default to English
        switchToEnglishWithLoggingAndNotification("mixed_content_default")
    }

    private fun switchToChineseWithLoggingAndNotification(reason: String) {
        if (!settings.isEnabled) {
            return
        }

        val startTime = System.currentTimeMillis()
        val success = imeSwitcher.switchToChinese()
        val duration = System.currentTimeMillis() - startTime

        lastSwitchTimestamp = System.currentTimeMillis()

        // T031e: Log switch event
        logSwitchEvent("chinese", reason, success, duration)

        if (!success) {
            logger.warn("Failed to switch to Chinese IME, reason: $reason")
            // T024: Show IDE notification on failure
            showFailureNotification("Chinese")
        }
    }

    private fun switchToEnglishWithLoggingAndNotification(reason: String) {
        if (!settings.isEnabled) {
            return
        }

        val startTime = System.currentTimeMillis()
        val success = imeSwitcher.switchToEnglish()
        val duration = System.currentTimeMillis() - startTime

        lastSwitchTimestamp = System.currentTimeMillis()

        // T031e: Log switch event
        logSwitchEvent("english", reason, success, duration)

        if (!success) {
            logger.warn("Failed to switch to English IME, reason: $reason")
            // T024: Show IDE notification on failure
            showFailureNotification("English")
        }
    }

    /**
     * T031e: Log IME switch event for SC-001 verification.
     */
    private fun logSwitchEvent(targetMode: String, reason: String, success: Boolean, durationMs: Long) {
        val event = SwitchEvent(
            timestamp = System.currentTimeMillis(),
            targetMode = targetMode,
            reason = reason,
            success = success,
            durationMs = durationMs
        )
        switchEventLog.add(event)

        // Keep log size bounded
        if (switchEventLog.size > 1000) {
            switchEventLog.removeAt(0)
        }

        logger.debug("IME switch event: mode=$targetMode, reason=$reason, success=$success, duration=${durationMs}ms")
    }

    /**
     * T024: Show IDE notification when IME switch fails (FR-010).
     */
    private fun showFailureNotification(targetMode: String) {
        val notification = NotificationGroup(
            "Auto IME Switch",
            NotificationType.WARNING
        ).createNotification(
            "Auto IME Switch",
            "Failed to switch to $targetMode IME. Please check your system settings.",
            NotificationType.WARNING
        )
        Notifications.Bus.notify(notification)
    }

    /**
     * T031e: Get switch event log for debugging/verification.
     */
    fun getSwitchEventLog(): List<SwitchEvent> = switchEventLog.toList()

    /**
     * T031e: Switch event data class for logging.
     */
    data class SwitchEvent(
        val timestamp: Long,
        val targetMode: String,
        val reason: String,
        val success: Boolean,
        val durationMs: Long
    )
}
