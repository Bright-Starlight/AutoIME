package com.autoime.settings

import com.intellij.openapi.options.ConfigurableBase
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Settings UI for Auto IME Switch plugin.
 *
 * T021: Create AutoIMESettingsConfigurable extending ConfigurableBase
 * - Creates UI with enable/disable checkbox
 */
class AutoIMESettingsConfigurable : ConfigurableBase<AutoIMESettingsConfig>(
    "auto-ime-switch",
    "Auto IME Switch",
    "com.autoime.settings.AutoIMESettingsConfig"
) {

    private var enableCheckbox: JCheckBox? = null

    override fun createSettings(): AutoIMESettingsConfig {
        return AutoIMESettingsConfig.getInstance()
    }

    override fun createComponent(): JComponent {
        val panel = JPanel()

        enableCheckbox = JCheckBox("Enable automatic IME switching")
        panel.add(enableCheckbox)

        return panel
    }

    override fun afterOk() {
        settings.isEnabled = enableCheckbox?.isSelected == true
    }

    override fun reset() {
        enableCheckbox?.isSelected = settings.isEnabled
    }
}
