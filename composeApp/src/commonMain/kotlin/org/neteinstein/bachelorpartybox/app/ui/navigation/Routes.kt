package org.neteinstein.bachelorpartybox.app.ui.navigation

import kotlinx.serialization.Serializable

/** The start destination: the two choices, In person and Digital, as in GameBox. */
@Serializable
data object HomeRoute

/** In person: the game catalog. */
@Serializable
data object InPersonRoute

/** Digital: web games and helpers for the party (Moral Hazard, Quites). */
@Serializable
data object DigitalRoute

/** A web helper from the Digital tab, open in the in-app web view. */
@Serializable
data class PlayerRoute(
    val id: String,
)

@Serializable
data object SettingsRoute

@Serializable
data class InPersonGameRoute(
    val id: String,
)
