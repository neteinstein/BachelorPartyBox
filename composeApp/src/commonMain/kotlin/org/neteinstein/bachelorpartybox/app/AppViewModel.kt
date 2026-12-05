package org.neteinstein.bachelorpartybox.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.ThemeMode
import org.neteinstein.bachelorpartybox.feature.settings.domain.LanguageRepository
import org.neteinstein.bachelorpartybox.feature.settings.domain.ThemeRepository

/** App-wide state shared by every screen: the theme and the language override (set in Settings). */
class AppViewModel(
    themeRepository: ThemeRepository,
    languageRepository: LanguageRepository,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = themeRepository.themeMode

    /** `null` = follow the device language. */
    val language: StateFlow<AppLanguage?> = languageRepository.language
}
