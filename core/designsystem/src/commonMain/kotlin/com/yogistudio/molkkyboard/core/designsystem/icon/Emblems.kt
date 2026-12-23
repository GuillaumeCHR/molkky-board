package com.yogistudio.molkkyboard.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.yogistudio.molkkyboard.core.designsystem.resources.Res
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_anchor
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_bird
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_bolt
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_crown
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_fish
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_flame
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_heart
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_leaf
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_moon
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_mountain
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_pin
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_snowflake
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_star
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_sun
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_tree
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_emblem_wave
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Avatars par défaut des joueurs : les 16 emblèmes au trait (C6, 2026-10-28), aucune photo nécessaire.
 * La clé est enregistrée dans le profil ; l'icône s'affiche.
 */
val PLAYER_AVATARS: List<String> = LineEmblems.all.keys.toList()

/**
 * Emblèmes d'équipe : une petite banque d'icônes simples, qui doublent toujours la couleur (daltonisme).
 * Les clés sont celles déjà enregistrées dans les équipes connues ; leur dessin vient de [LineEmblems].
 */
val TEAM_EMBLEMS: List<String> =
    listOf("log", "leaf", "bolt", "wave", "star", "sun", "mountain", "fire", "tree", "crown", "anchor", "heart")

/**
 * Icône d'un avatar ou d'un emblème enregistré : une clé de [LineEmblems], une ancienne clé d'emblème d'équipe, ou
 * un emoji enregistré avant le passage aux emblèmes au trait (profils et sauvegardes existants, sans migration).
 * `null` si rien ne correspond : on affiche alors l'initiale.
 */
fun emblemIcon(key: String?): ImageVector? {
    if (key == null) return null
    val resolved = LEGACY[key] ?: key
    return LineEmblems.all[resolved]
}

/** Nom d'un emblème, lu par TalkBack dans les sélecteurs (« Quille », « Feuille »…) ; vide si la clé est inconnue. */
@Composable
fun emblemLabel(key: String?): String = LABELS[LEGACY[key] ?: key]?.let { stringResource(it) }.orEmpty()

private val LABELS: Map<String, StringResource> =
    mapOf(
        "pin" to Res.string.ds_emblem_pin,
        "leaf" to Res.string.ds_emblem_leaf,
        "bolt" to Res.string.ds_emblem_bolt,
        "wave" to Res.string.ds_emblem_wave,
        "star" to Res.string.ds_emblem_star,
        "sun" to Res.string.ds_emblem_sun,
        "mountain" to Res.string.ds_emblem_mountain,
        "flame" to Res.string.ds_emblem_flame,
        "tree" to Res.string.ds_emblem_tree,
        "crown" to Res.string.ds_emblem_crown,
        "anchor" to Res.string.ds_emblem_anchor,
        "heart" to Res.string.ds_emblem_heart,
        "moon" to Res.string.ds_emblem_moon,
        "snowflake" to Res.string.ds_emblem_snowflake,
        "fish" to Res.string.ds_emblem_fish,
        "bird" to Res.string.ds_emblem_bird,
    )

private val LEGACY =
    mapOf(
        // Anciennes clés d'emblème d'équipe.
        "log" to "pin",
        "fire" to "flame",
        // Anciens emoji des joueurs, dans l'ordre de l'ancienne banque.
        "🦊" to "pin",
        "🐻" to "leaf",
        "🐼" to "bolt",
        "🐸" to "wave",
        "🦉" to "star",
        "🐙" to "sun",
        "🦄" to "mountain",
        "🐢" to "flame",
        "🦁" to "tree",
        "🐧" to "crown",
        "🐝" to "anchor",
        "🦔" to "heart",
        "🐨" to "moon",
        "🐯" to "snowflake",
        "🐳" to "fish",
        "🦜" to "bird",
        // Anciens emoji d'emblème d'équipe (affichés en jeu avant le 2026-10-28).
        "🪵" to "pin",
        "🍃" to "leaf",
        "⚡" to "bolt",
        "🌊" to "wave",
        "⭐" to "star",
        "☀️" to "sun",
        "⛰️" to "mountain",
        "🔥" to "flame",
        "🌲" to "tree",
        "👑" to "crown",
        "⚓" to "anchor",
        "❤️" to "heart",
    )
