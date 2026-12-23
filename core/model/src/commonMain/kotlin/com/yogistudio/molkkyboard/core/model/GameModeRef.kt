package com.yogistudio.molkkyboard.core.model

import kotlinx.serialization.Serializable

/**
 * Mode de jeu d'une manche (« Modes de jeu » de `CLAUDE.md`) : identifiant stable et version de ses règles. Il est
 * enregistré avec la configuration ; une app qui ne connaît pas le mode, ou pas cette version, refuse la partie au
 * lieu de la jouer avec d'autres règles. Le mode classique et ses options de règles sont la version 1 de `classic`.
 */
@Serializable
data class GameModeRef(
    val id: String,
    val version: Int = 1,
) {
    companion object {
        val Classic = GameModeRef("classic")

        /** Mort subite : dépasser la cible élimine (`RULES_MODES.md` § 1). */
        val SuddenDeath = GameModeRef("sudden-death")

        /** Duel mölkkout : deux équipes, cinq quilles, quelques lancers (`RULES_MODES.md` § 2). */
        val Molkkout = GameModeRef("molkkout")

        /** Killer : une quille et des vies par participant (`RULES_MODES.md` § 3). */
        val Killer = GameModeRef("killer")
    }
}
