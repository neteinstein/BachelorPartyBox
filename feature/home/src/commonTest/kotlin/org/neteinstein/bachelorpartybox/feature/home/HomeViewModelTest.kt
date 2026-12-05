package org.neteinstein.bachelorpartybox.feature.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.neteinstein.bachelorpartybox.feature.home.domain.GetPlayCountsUseCase
import org.neteinstein.bachelorpartybox.feature.home.domain.PlayCounts
import org.neteinstein.bachelorpartybox.feature.home.domain.PlayCountsProvider
import org.neteinstein.bachelorpartybox.feature.home.ui.screens.HomeViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val provider =
        object : PlayCountsProvider {
            override suspend fun inPersonCount() = 39

            override suspend fun digitalCount() = 1
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsBothCounts() =
        runTest {
            assertEquals(PlayCounts(39, 1), GetPlayCountsUseCase(provider)())
            assertEquals(PlayCounts(39, 1), HomeViewModel(GetPlayCountsUseCase(provider)).state.value.counts)
        }
}
