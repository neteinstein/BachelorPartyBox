package org.neteinstein.bachelorpartybox.app.di

import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.neteinstein.bachelorpartybox.app.AppViewModel
import org.neteinstein.bachelorpartybox.app.data.AppLanguageProvider
import org.neteinstein.bachelorpartybox.app.data.PlayCountsProviderImpl
import org.neteinstein.bachelorpartybox.core.model.LanguageProvider
import org.neteinstein.bachelorpartybox.feature.digital.data.DigitalGameRepositoryImpl
import org.neteinstein.bachelorpartybox.feature.digital.domain.DigitalGameRepository
import org.neteinstein.bachelorpartybox.feature.digital.domain.GetDigitalGameUseCase
import org.neteinstein.bachelorpartybox.feature.digital.domain.GetDigitalGamesUseCase
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.list.DigitalGamesViewModel
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.player.GamePlayerViewModel
import org.neteinstein.bachelorpartybox.feature.home.domain.GetPlayCountsUseCase
import org.neteinstein.bachelorpartybox.feature.home.domain.PlayCountsProvider
import org.neteinstein.bachelorpartybox.feature.home.ui.screens.HomeViewModel
import org.neteinstein.bachelorpartybox.feature.inperson.data.BundledGameCatalogDataSource
import org.neteinstein.bachelorpartybox.feature.inperson.data.GameCatalogDataSource
import org.neteinstein.bachelorpartybox.feature.inperson.data.InPersonGameRepositoryImpl
import org.neteinstein.bachelorpartybox.feature.inperson.domain.InPersonGameRepository
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.FilterGamesUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetCategoriesUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetCategoryUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetFilterOptionsUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetGameUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.PickRandomGameUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.detail.GameDetailViewModel
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home.InPersonHomeViewModel
import org.neteinstein.bachelorpartybox.feature.settings.data.SettingsLanguageRepository
import org.neteinstein.bachelorpartybox.feature.settings.data.SettingsThemeRepository
import org.neteinstein.bachelorpartybox.feature.settings.domain.LanguageRepository
import org.neteinstein.bachelorpartybox.feature.settings.domain.ThemeRepository
import org.neteinstein.bachelorpartybox.feature.settings.ui.screens.SettingsViewModel

/**
 * The whole dependency graph, for every platform. Register new dependencies here — not in
 * platform code. The platform entry points only call initKoin() (InitKoin.kt).
 */
val appModule =
    module {
        // Platform services
        single<Settings> { Settings() }
        single<LanguageProvider> { AppLanguageProvider(get()) }

        // App shell
        viewModelOf(::AppViewModel)

        // Settings
        singleOf(::SettingsThemeRepository) bind ThemeRepository::class
        singleOf(::SettingsLanguageRepository) bind LanguageRepository::class
        viewModelOf(::SettingsViewModel)

        // In person
        single<GameCatalogDataSource> { BundledGameCatalogDataSource() }
        single<InPersonGameRepository> { InPersonGameRepositoryImpl(get(), get()) }
        factoryOf(::GetCategoriesUseCase)
        factoryOf(::GetCategoryUseCase)
        factoryOf(::GetFilterOptionsUseCase)
        factoryOf(::FilterGamesUseCase)
        factoryOf(::GetGameUseCase)
        factory { PickRandomGameUseCase(get()) }
        viewModelOf(::InPersonHomeViewModel)
        viewModelOf(::GameDetailViewModel)

        // Home: the start screen, with the two choices
        singleOf(::PlayCountsProviderImpl) bind PlayCountsProvider::class
        factoryOf(::GetPlayCountsUseCase)
        viewModelOf(::HomeViewModel)

        // Digital
        singleOf(::DigitalGameRepositoryImpl) bind DigitalGameRepository::class
        factoryOf(::GetDigitalGamesUseCase)
        factoryOf(::GetDigitalGameUseCase)
        viewModelOf(::DigitalGamesViewModel)
        viewModelOf(::GamePlayerViewModel)
    }
