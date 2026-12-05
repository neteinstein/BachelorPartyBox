package org.neteinstein.bachelorpartybox.feature.settings.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.feature.settings.domain.LanguageRepository

/** Persists the language override next to the theme. No stored value (or an unknown one) = follow the device. */
class SettingsLanguageRepository(
    private val settings: Settings,
) : LanguageRepository {
    private val _language =
        MutableStateFlow(
            settings.getStringOrNull(KEY)?.let { stored -> AppLanguage.entries.firstOrNull { it.tag == stored } },
        )
    override val language: StateFlow<AppLanguage?> = _language.asStateFlow()

    override fun setLanguage(language: AppLanguage?) {
        if (language == null) settings.remove(KEY) else settings.putString(KEY, language.tag)
        _language.value = language
    }

    private companion object {
        const val KEY = "app_language"
    }
}
