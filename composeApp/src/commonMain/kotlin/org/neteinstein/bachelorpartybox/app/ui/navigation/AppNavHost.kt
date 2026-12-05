package org.neteinstein.bachelorpartybox.app.ui.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import org.jetbrains.compose.resources.stringResource
import org.neteinstein.bachelorpartybox.app.resources.Res
import org.neteinstein.bachelorpartybox.app.resources.tab_digital
import org.neteinstein.bachelorpartybox.app.resources.tab_in_person
import org.neteinstein.bachelorpartybox.core.designsystem.motion.LocalNavAnimatedVisibilityScope
import org.neteinstein.bachelorpartybox.core.designsystem.motion.LocalSharedTransitionScope
import org.neteinstein.bachelorpartybox.core.designsystem.motion.Motion
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.list.DigitalGamesScreen
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.player.GamePlayerScreen
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.detail.GameDetailScreen
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home.InPersonHomeScreen
import org.neteinstein.bachelorpartybox.feature.settings.ui.screens.SettingsScreen

private typealias Enter = AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition
private typealias Exit = AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition

private val enter: Enter = { slideInHorizontally(Motion.slide) { it / 4 } + fadeIn(tween(220)) }
private val exit: Exit = { slideOutHorizontally(Motion.slide) { -it / 8 } + fadeOut(tween(180)) }
private val popEnter: Enter = { slideInHorizontally(Motion.slide) { -it / 8 } + fadeIn(tween(220)) }
private val popExit: Exit = { slideOutHorizontally(Motion.slide) { it / 4 } + fadeOut(tween(180)) }
private val zoomIn: Enter = { scaleIn(tween(320), initialScale = 0.9f) + fadeIn(tween(240)) }
private val zoomOut: Exit = { scaleOut(tween(240), targetScale = 0.94f) + fadeOut(tween(200)) }

// Switching tabs cross-fades instead of sliding: the two tabs are siblings, not a drill-down.
private val tabEnter: Enter = { fadeIn(tween(220)) }
private val tabExit: Exit = { fadeOut(tween(180)) }

/** The two tabs of the bottom bar, as in GameBox's two halves: in person and digital. */
private enum class Tab(
    val route: Any,
    val emoji: String,
) {
    IN_PERSON(InPersonRoute, "💍"),
    DIGITAL(DigitalRoute, "📱"),
}

private fun NavBackStackEntry?.currentTab(): Tab? {
    val destination = this?.destination ?: return null
    return when {
        destination.hasRoute<InPersonRoute>() -> Tab.IN_PERSON
        destination.hasRoute<DigitalRoute>() -> Tab.DIGITAL
        else -> null
    }
}

/**
 * The app's navigation. The two top-level screens, the game catalog ("In person") and the web
 * helpers ("Digital"), share a bottom tab bar; every other screen opens over it, full screen.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val entry by navController.currentBackStackEntryAsState()
    val tab = entry.currentTab()
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (tab != null) {
                TabBar(selected = tab, onSelect = { navController.openTab(it) })
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            Destinations(navController)
        }
    }
}

/** Opens [tab] the usual way for a bottom bar: one copy of each tab, state kept, Back goes to the catalog. */
private fun NavHostController.openTab(tab: Tab) =
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

@Composable
private fun TabBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Text(tab.emoji) },
                label = {
                    Text(
                        stringResource(
                            when (tab) {
                                Tab.IN_PERSON -> Res.string.tab_in_person
                                Tab.DIGITAL -> Res.string.tab_digital
                            },
                        ),
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Destinations(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavHost(
                navController = navController,
                startDestination = InPersonRoute,
                enterTransition = enter,
                exitTransition = exit,
                popEnterTransition = popEnter,
                popExitTransition = popExit,
            ) {
                composable<InPersonRoute>(
                    enterTransition = { if (initialState.currentTab() != null) tabEnter() else enter() },
                    exitTransition = { if (targetState.currentTab() != null) tabExit() else exit() },
                ) {
                    Scoped {
                        InPersonHomeScreen(
                            onOpenSettings = { navController.navigate(SettingsRoute) },
                            onOpenGame = { navController.navigate(InPersonGameRoute(it)) },
                        )
                    }
                }
                composable<DigitalRoute>(
                    enterTransition = { if (initialState.currentTab() != null) tabEnter() else enter() },
                    exitTransition = { if (targetState.currentTab() != null) tabExit() else exit() },
                ) {
                    Scoped {
                        DigitalGamesScreen(onPlay = { navController.navigate(PlayerRoute(it)) })
                    }
                }
                composable<PlayerRoute>(
                    enterTransition = zoomIn,
                    exitTransition = zoomOut,
                    popEnterTransition = zoomIn,
                    popExitTransition = zoomOut,
                ) { entry ->
                    Scoped {
                        GamePlayerScreen(gameId = entry.toRoute<PlayerRoute>().id, onClose = navController::popBackStack)
                    }
                }
                composable<SettingsRoute> {
                    Scoped { SettingsScreen(onBack = navController::popBackStack) }
                }
                composable<InPersonGameRoute> { entry ->
                    Scoped {
                        GameDetailScreen(
                            gameId = entry.toRoute<InPersonGameRoute>().id,
                            onBack = navController::popBackStack,
                            // "Another game" replaces the current detail instead of stacking them.
                            onOpenGame = { id ->
                                navController.navigate(InPersonGameRoute(id)) {
                                    popUpTo<InPersonGameRoute> { inclusive = true }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Gives the destination's content access to its AnimatedVisibilityScope for shared elements. */
@Composable
private fun AnimatedContentScope.Scoped(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this, content = content)
}
