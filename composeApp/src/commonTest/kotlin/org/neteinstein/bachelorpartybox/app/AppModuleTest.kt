package org.neteinstein.bachelorpartybox.app

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.neteinstein.bachelorpartybox.app.di.appModule
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.LanguageProvider
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.list.DigitalGamesViewModel
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.player.GamePlayerViewModel
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.detail.GameDetailViewModel
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home.InPersonHomeViewModel
import org.neteinstein.bachelorpartybox.feature.settings.ui.screens.SettingsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class AppModuleTest {
    // Never advanced: the ViewModels' init coroutines (which read bundled resources) don't run.
    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun everyViewModelResolvesFromTheGraph() {
        val koin =
            koinApplication {
                allowOverride(true)
                modules(
                    appModule,
                    module {
                        single<Settings> { MapSettings() }
                        single<LanguageProvider> { LanguageProvider { AppLanguage.EN } }
                    },
                )
            }.koin
        assertNotNull(koin.get<AppViewModel>())
        assertNotNull(koin.get<InPersonHomeViewModel>())
        assertNotNull(koin.get<GameDetailViewModel> { parametersOf("ring-hunt") })
        assertNotNull(koin.get<SettingsViewModel>())
        assertNotNull(koin.get<DigitalGamesViewModel>())
        assertNotNull(koin.get<GamePlayerViewModel> { parametersOf("quites") })
        koin.close()
    }
}
