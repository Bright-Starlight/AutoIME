package com.autoime.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.util.xmlb.XmlSerializerUtil

/**
 * Persistent state component for Auto IME Switch settings.
 *
 * T025: Create AutoIMESettingsConfig implementing PersistentStateComponent
 * - Uses @State and @Storage annotations for persistence
 * - Fields: enabled (Boolean, default true)
 * - T026: Registered as applicationService in plugin.xml
 *
 * Per FR-006: Settings must persist across IDE sessions
 * Per SC-005: 100% persistence required
 */
@State(
    name = "AutoIMESettings",
    storages = [Storage("auto-ime-switch-settings.xml")]
)
class AutoIMESettingsConfig : PersistentStateComponent<AutoIMESettingsConfig> {

    var isEnabled: Boolean = true

    /**
     * IME switch delay in milliseconds.
     * Used for debounce mechanism to avoid frequent switching during rapid cursor movement.
     * Default: 50ms (per data-model.md UserPreferences)
     */
    var switchDelayMs: Int = 50

    override fun getState(): AutoIMESettingsConfig {
        return this
    }

    override fun loadState(state: AutoIMESettingsConfig) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        fun getInstance(): AutoIMESettingsConfig {
            return service<AutoIMESettingsConfig>()
        }
    }
}
