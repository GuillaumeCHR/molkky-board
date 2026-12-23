package com.yogistudio.molkkyboard.startup

import com.yogistudio.molkkyboard.feature.intro.IntroLoadState

/** Ce que le démarrage a appris : état du chargement, réglages lus, partie en cours à reprendre. */
data class StartupState(
    val load: IntroLoadState = IntroLoadState.Loading,
    /** Faux tant que les réglages ne sont pas lus : l'écran de démarrage système reste affiché. */
    val settingsRead: Boolean = false,
    val ongoingGameId: String? = null,
    /** Réglage « Sons » : le choc de l'intro n'est joué que s'il est activé. */
    val sounds: Boolean = false,
)
