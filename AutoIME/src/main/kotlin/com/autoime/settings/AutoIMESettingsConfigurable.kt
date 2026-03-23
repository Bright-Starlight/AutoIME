package com.autoime.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.options.ConfigurationException
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Settings UI for Auto IME Switch plugin.
 *
 * T021: Create AutoIMESettingsConfigurable
 * - Creates UI with enable/disable checkbox
 */
class AutoIMESettingsConfigurable : Configurable {

    private var enableCheckbox: JCheckBox? = null
    private var settings: AutoIMESettingsConfig? = null

    override fun getDisplayName(): String = "Auto IME Switch"

    override fun getId(): String = "auto-ime-switch"

    override fun createComponent(): JComponent {
        settings = AutoIMESettingsConfig.getInstance()

        val panel = JPanel()
        enableCheckbox = JCheckBox("Enable automatic IME switching")
        panel.add(enableCheckbox)

        return panel
    }

    override fun isModified(): Boolean {
        return enableCheckbox?.isSelected != settings?.isEnabled
    }

    @Throws(ConfigurationException::class)
    override fun apply() {
        settings?.isEnabled = enableCheckbox?.isSelected == true
    }

    override fun reset() {
        enableCheckbox?.isSelected = settings?.isEnabled == true
    }

    override fun disposeUIResources() {
        enableCheckbox = null
        settings = null
    }
}
