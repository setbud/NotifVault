package com.notifvault.app.data

import android.content.Context
import com.notifvault.app.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VaultPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<VaultSettings> = _settings.asStateFlow()

    private fun loadSettings(): VaultSettings {
        val theme = ThemeMode.fromKey(prefs.getString(KEY_THEME, ThemeMode.LIGHT.key))
        val langCode = prefs.getString(KEY_LANG, AppLanguage.INDONESIAN.code)
        val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.INDONESIAN
        val shield = prefs.getBoolean(KEY_SHIELD, true)
        val rawWhitelist = prefs.getStringSet(KEY_WHITELIST, null)
        val whitelists = if (rawWhitelist == null) {
            WhitelistCategory.entries.toSet()
        } else {
            rawWhitelist.mapNotNull { WhitelistCategory.fromKey(it) }.toSet()
        }
        val retention = prefs.getInt(KEY_RETENTION, 30)
        return VaultSettings(
            themeMode = theme,
            language = language,
            shieldEnabled = shield,
            enabledWhitelists = whitelists,
            retentionDays = retention,
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.key).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANG, language.code).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    fun setShieldEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHIELD, enabled).apply()
        _settings.value = _settings.value.copy(shieldEnabled = enabled)
    }

    fun toggleWhitelist(category: WhitelistCategory) {
        val current = _settings.value.enabledWhitelists.toMutableSet()
        if (!current.add(category)) {
            current.remove(category)
        }
        prefs.edit().putStringSet(KEY_WHITELIST, current.map { it.key }.toSet()).apply()
        _settings.value = _settings.value.copy(enabledWhitelists = current)
    }

    fun setRetentionDays(days: Int) {
        prefs.edit().putInt(KEY_RETENTION, days).apply()
        _settings.value = _settings.value.copy(retentionDays = days)
    }

    companion object {
        private const val PREFS_NAME = "notifvault_offline_prefs"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANG = "app_language"
        private const val KEY_SHIELD = "shield_enabled"
        private const val KEY_WHITELIST = "whitelist_categories"
        private const val KEY_RETENTION = "retention_days"
    }
}
