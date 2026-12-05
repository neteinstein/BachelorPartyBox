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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import org.neteinstein.bachelorpartybox.core.designsystem.motion.LocalNavAnimatedVisibilityScope
import org.neteinstein.bachelorpartybox.core.designsystem.motion.LocalSharedTransitionScope
import org.neteinstein.bachelorpartybox.core.designsystem.motion.Motion
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.detail.GameDetailScreen
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home.InPersonHomeScreen
import org.neteinstein.bachelorpartybox.feature.settings.ui.screens.SettingsScreen
import org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.list.VirtualToolsScreen
import org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.tool.ToolScreen

private typealias Enter = AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition
private typealias Exit = AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition

private val enter: Enter = { slideInHorizontally(Motion.slide) { it / 4 } + fadeIn(tween(220)) }
private val exit: Exit = { slideOutHorizontally(Motion.slide) { -it / 8 } + fadeOut(tween(180)) }
private val popEnter: Enter = { slideInHorizontally(Motion.slide) { -it / 8 } + fadeIn(tween(220)) }
private val popExit: Exit = { slideOutHorizontally(Motion.slide) { it / 4 } + fadeOut(tween(180)) }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavHost(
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
                composable<InPersonRoute> {
                    Scoped {
                        InPersonHomeScreen(
                            onOpenSettings = { navController.navigate(SettingsRoute) },
                            onOpenGame = { navController.navigate(InPersonGameRoute(it)) },
                            onOpenVirtual = { navController.navigate(VirtualRoute) },
                        )
                    }
                }
                composable<VirtualRoute> {
                    Scoped {
                        VirtualToolsScreen(
                            onBack = navController::popBackStack,
                            onOpenTool = { navController.navigate(VirtualToolRoute(it)) },
                        )
                    }
                }
                composable<VirtualToolRoute> { entry ->
                    Scoped {
                        ToolScreen(
                            toolId = entry.toRoute<VirtualToolRoute>().id,
                            onClose = navController::popBackStack,
                        )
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
