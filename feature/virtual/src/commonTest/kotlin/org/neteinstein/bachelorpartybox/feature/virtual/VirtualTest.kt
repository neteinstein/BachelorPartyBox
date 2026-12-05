package org.neteinstein.bachelorpartybox.feature.virtual

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.LanguageProvider
import org.neteinstein.bachelorpartybox.feature.virtual.data.VirtualToolRepositoryImpl
import org.neteinstein.bachelorpartybox.feature.virtual.domain.GetVirtualToolUseCase
import org.neteinstein.bachelorpartybox.feature.virtual.domain.GetVirtualToolsUseCase
import org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.list.VirtualToolsViewModel
import org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.tool.ToolViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class VirtualTest {
    private var language = AppLanguage.EN
    private val languageProvider = LanguageProvider { language }
    private val repo = VirtualToolRepositoryImpl(languageProvider)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun quitesIsTheFirstTool() =
        runTest {
            val quites = repo.tools().first()
            assertEquals("quites", quites.id)
            assertEquals("Quites", quites.title)
            assertEquals("https://tnbahia.github.io/quites/", quites.url)
            assertEquals("Tiago Bahia", quites.author)
        }

    @Test
    fun everyToolLoadsOverHttps() = runTest { assertTrue(repo.tools().all { it.url.startsWith("https://") }) }

    @Test
    fun quitesIsInPortugueseOnly() =
        runTest {
            val quites = repo.tool("quites")!!
            assertTrue(quites.isForeignTo(AppLanguage.EN))
            assertFalse(quites.isForeignTo(AppLanguage.PT))
        }

    @Test
    fun descriptionsFollowTheContentLanguage() =
        runTest {
            val en = repo.tool("quites")!!.description
            language = AppLanguage.PT
            val pt = repo.tool("quites")!!.description
            assertTrue(en.startsWith("Split expenses"))
            assertTrue(pt.startsWith("Divide despesas"))
            assertNotEquals(en, pt)
        }

    @Test
    fun unknownToolIsNull() = runTest { assertNull(GetVirtualToolUseCase(repo)("nope")) }

    @Test
    fun listViewModelLoadsTheToolsAndTheLanguage() =
        runTest {
            language = AppLanguage.PT
            val state = VirtualToolsViewModel(GetVirtualToolsUseCase(repo), languageProvider).state.value
            assertFalse(state.loading)
            assertEquals(listOf("quites"), state.tools.map { it.id })
            assertEquals(AppLanguage.PT, state.language)
        }

    @Test
    fun toolViewModelTracksLoadingErrorAndRetry() =
        runTest {
            val vm = ToolViewModel("quites", GetVirtualToolUseCase(repo))
            assertEquals(
                "Quites",
                vm.state.value.tool
                    ?.title,
            )
            assertTrue(vm.state.value.pageLoading)
            vm.onLoadingChange(false)
            assertFalse(vm.state.value.pageLoading)
            vm.onError()
            assertTrue(vm.state.value.error)
            vm.onLoadingChange(false)
            assertTrue(vm.state.value.error, "a late page-finished must not clear the error")
            vm.onRetry()
            assertFalse(vm.state.value.error)
            assertTrue(vm.state.value.pageLoading)
            assertEquals(1, vm.state.value.reloadKey)
        }

    @Test
    fun toolViewModelReportsAnUnknownTool() =
        runTest { assertTrue(ToolViewModel("nope", GetVirtualToolUseCase(repo)).state.value.notFound) }
}
