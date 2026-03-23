package com.autoime

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.ApplicationComponent
import com.intellij.openapi.editor.event.EditorFactory
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.project.ProjectManager
import com.autoime.detection.AutoIMECaretListener
import com.autoime.ime.ImeSwitcher
import com.autoime.ime.WindowsImeSwitcher
import com.autoime.ime.MacOSImeSwitcher
import com.autoime.ime.LinuxImeSwitcher
import com.autoime.settings.AutoIMESettingsConfig
import com.intellij.openapi.diagnostic.Logger
import org.jetbrains.annotations.NotNull

/**
 * AutoIME Plugin main entry point.
 *
 * Responsibilities per T010:
 * - Register CaretListener via EditorFactory.getEventMulticaster()
 * - Handle plugin lifecycle (initialization, disposal)
 * - Create appropriate ImeSwitcher for the current platform
 */
class AutoIMEPlugin : ApplicationComponent {

    private val logger = Logger.getInstance(AutoIMEPlugin::class.java)

    private var caretListener: AutoIMECaretListener? = null
    private var imeSwitcher: ImeSwitcher? = null

    /**
     * Initialize the plugin.
     * Called when the plugin is loaded.
     */
    override fun initComponent() {
        logger.info("Initializing AutoIME plugin")

        // Create platform-specific IME switcher
        imeSwitcher = createPlatformImeSwitcher()
        if (imeSwitcher == null) {
            logger.error("Failed to create IME switcher for platform")
            return
        }

        // Get settings
        val settings = AutoIMESettingsConfig.getInstance()

        // Create caret listener
        caretListener = AutoIMECaretListener(imeSwitcher!!, settings)

        // Register listener with all open editors
        registerCaretListenerToAllEditors()

        // Register listener for future editor creation
        EditorFactory.getInstance().addEditorFactoryListener(editorFactoryListener)

        logger.info("AutoIME plugin initialized successfully")
    }

    /**
     * Dispose the plugin resources.
     * Called when the plugin is unloaded.
     */
    override fun disposeComponent() {
        logger.info("Disposing AutoIME plugin")

        // Remove editor factory listener
        EditorFactory.getInstance().removeEditorFactoryListener(editorFactoryListener)

        // Clear references
        caretListener = null
        imeSwitcher = null

        logger.info("AutoIME plugin disposed")
    }

    /**
     * Register caret listener to all currently open editors.
     */
    private fun registerCaretListenerToAllEditors() {
        val listener = caretListener ?: return
        val editorFactory = EditorFactory.getInstance()

        for (editor in editorFactory.allEditors) {
            editor.caretModel.addCaretListener(listener)
        }
    }

    /**
     * Create the appropriate IME switcher for the current platform.
     */
    private fun createPlatformImeSwitcher(): ImeSwitcher? {
        val os = System.getProperty("os.name").lowercase()
        return when {
            os.contains("windows") -> WindowsImeSwitcher()
            os.contains("mac") || os.contains("darwin") -> MacOSImeSwitcher()
            os.contains("linux") -> LinuxImeSwitcher()
            else -> {
                logger.error("Unsupported platform: $os")
                null
            }
        }
    }

    /**
     * Editor factory listener for handling editor creation and release.
     */
    private val editorFactoryListener = object : EditorFactoryListener {
        override fun editorCreated(@NotNull event: com.intellij.openapi.editor.event.EditorFactoryEvent) {
            val editor = event.editor
            caretListener?.let { listener ->
                editor.caretModel.addCaretListener(listener)
            }
        }

        override fun editorReleased(@NotNull event: com.intellij.openapi.editor.event.EditorFactoryEvent) {
            val editor = event.editor
            caretListener?.let { listener ->
                editor.caretModel.removeCaretListener(listener)
            }
        }
    }

    companion object {
        fun getInstance(): AutoIMEPlugin {
            return ApplicationManager.getApplication().getComponent(AutoIMEPlugin::class.java)
        }
    }
}
