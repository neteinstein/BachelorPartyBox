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
