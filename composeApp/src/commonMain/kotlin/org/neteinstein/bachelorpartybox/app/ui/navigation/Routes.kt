package org.neteinstein.bachelorpartybox.app.ui.navigation

import kotlinx.serialization.Serializable

/** The start destination: the game catalog. */
@Serializable
data object InPersonRoute

@Serializable
data object SettingsRoute

@Serializable
data class InPersonGameRoute(
    val id: String,
)

/** The Virtual section: web apps such as Quites, opened in the web view. */
@Serializable
data object VirtualRoute

@Serializable
data class VirtualToolRoute(
    val id: String,
)
