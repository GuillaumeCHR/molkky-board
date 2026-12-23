package com.yogistudio.molkkyboard.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.about_credits
import com.yogistudio.molkkyboard.app.resources.about_licenses
import com.yogistudio.molkkyboard.app.resources.about_licenses_list
import com.yogistudio.molkkyboard.app.resources.app_name
import com.yogistudio.molkkyboard.app.resources.credits_art
import com.yogistudio.molkkyboard.app.resources.credits_art_name
import com.yogistudio.molkkyboard.app.resources.credits_art_note
import com.yogistudio.molkkyboard.app.resources.credits_compiled
import com.yogistudio.molkkyboard.app.resources.credits_dev
import com.yogistudio.molkkyboard.app.resources.credits_dev_name
import com.yogistudio.molkkyboard.app.resources.credits_dev_note
import com.yogistudio.molkkyboard.app.resources.credits_engine
import com.yogistudio.molkkyboard.app.resources.credits_engine_name
import com.yogistudio.molkkyboard.app.resources.credits_engine_note
import com.yogistudio.molkkyboard.app.resources.credits_fonts
import com.yogistudio.molkkyboard.app.resources.credits_fonts_names
import com.yogistudio.molkkyboard.app.resources.credits_fonts_note
import com.yogistudio.molkkyboard.app.resources.credits_game
import com.yogistudio.molkkyboard.app.resources.credits_game_title
import com.yogistudio.molkkyboard.app.resources.credits_hardware
import com.yogistudio.molkkyboard.app.resources.credits_hardware_note
import com.yogistudio.molkkyboard.app.resources.credits_hardware_title
import com.yogistudio.molkkyboard.app.resources.credits_outro
import com.yogistudio.molkkyboard.app.resources.credits_pair
import com.yogistudio.molkkyboard.app.resources.credits_pair_name
import com.yogistudio.molkkyboard.app.resources.credits_pair_note
import com.yogistudio.molkkyboard.app.resources.credits_physics
import com.yogistudio.molkkyboard.app.resources.credits_physics_name
import com.yogistudio.molkkyboard.app.resources.credits_physics_note
import com.yogistudio.molkkyboard.app.resources.credits_post_credits
import com.yogistudio.molkkyboard.app.resources.credits_production
import com.yogistudio.molkkyboard.app.resources.credits_production_name
import com.yogistudio.molkkyboard.app.resources.credits_production_note
import com.yogistudio.molkkyboard.app.resources.credits_stat_ads
import com.yogistudio.molkkyboard.app.resources.credits_stat_analytics
import com.yogistudio.molkkyboard.app.resources.credits_stat_cookies
import com.yogistudio.molkkyboard.app.resources.credits_stat_cookies_value
import com.yogistudio.molkkyboard.app.resources.credits_stat_gradle
import com.yogistudio.molkkyboard.app.resources.credits_stat_gradle_value
import com.yogistudio.molkkyboard.app.resources.credits_stat_pins
import com.yogistudio.molkkyboard.app.resources.credits_stat_sold
import com.yogistudio.molkkyboard.app.resources.credits_stat_target
import com.yogistudio.molkkyboard.app.resources.credits_stat_target_value
import com.yogistudio.molkkyboard.app.resources.credits_stat_trackers
import com.yogistudio.molkkyboard.app.resources.credits_stats_title
import com.yogistudio.molkkyboard.app.resources.credits_terminal_description
import com.yogistudio.molkkyboard.app.resources.credits_terminal_loading
import com.yogistudio.molkkyboard.app.resources.credits_terminal_molkky
import com.yogistudio.molkkyboard.app.resources.credits_terminal_none
import com.yogistudio.molkkyboard.app.resources.credits_terminal_pins
import com.yogistudio.molkkyboard.app.resources.credits_terminal_trackers
import com.yogistudio.molkkyboard.app.resources.credits_thanks_pin12
import com.yogistudio.molkkyboard.app.resources.credits_thanks_players
import com.yogistudio.molkkyboard.app.resources.credits_thanks_title
import com.yogistudio.molkkyboard.app.resources.credits_version
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.platform.LocalBuildInfo
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

/**
 * Bloc « Crédits » de l'écran À propos. Ton léger, mais chaque affirmation est vraie (comme l'encart « Vie
 * privée ») ; la version vient de [LocalBuildInfo]. Scène post-générique : le scintillement de l'intro, une seule fois,
 * quand on arrive en bas de l'écran ([scroll]). La liste des bibliothèques reste sur son propre écran ([onLicenses]).
 */
@Composable
internal fun CreditsSection(scroll: ScrollState, onLicenses: () -> Unit) {
    val reduced = MolkkyBoardTheme.reducedMotion
    val build = LocalBuildInfo.current
    val atEnd by remember { derivedStateOf { scroll.maxValue > 0 && scroll.value >= scroll.maxValue - END_SLACK } }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(MBDimens.Gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(Res.string.about_credits),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Terminal()
            Title(stringResource(Res.string.app_name))
            Text(
                stringResource(Res.string.credits_version, build.versionName, build.versionCode),
                style = MaterialTheme.typography.titleMedium,
            )
            Note(
                stringResource(
                    Res.string.credits_compiled,
                    if (build.debug) "assembleDebug" else "assembleRelease",
                ),
            )
            CREDITS.forEach { Credit(it) }
            Heading(Res.string.credits_game_title)
            Body(Res.string.credits_game)
            Heading(Res.string.about_licenses)
            OutlinedButton(onClick = onLicenses, modifier = Modifier.heightIn(min = MBDimens.MinTouch)) {
                Text(stringResource(Res.string.about_licenses_list))
            }
            Credit(
                CreditBlock(
                    Res.string.credits_hardware_title,
                    Res.string.credits_hardware,
                    Res.string.credits_hardware_note,
                ),
            )
            Heading(Res.string.credits_stats_title)
            ProductionStats()
            Heading(Res.string.credits_thanks_title)
            listOf(Res.string.credits_thanks_players, Res.string.credits_thanks_pin12).forEach { Body(it) }
            Spacer(Modifier.height(16.dp))
            Note(stringResource(Res.string.credits_outro))
            Note(stringResource(Res.string.credits_post_credits))
            Sparkle(play = atEnd && !reduced)
        }
    }
}

/** Un rôle du générique : intitulé, nom (en gras), note en italique. */
private class CreditBlock(
    val role: StringResource,
    val name: StringResource,
    val note: StringResource?,
)

private val CREDITS =
    listOf(
        CreditBlock(
            Res.string.credits_production,
            Res.string.credits_production_name,
            Res.string.credits_production_note,
        ),
        CreditBlock(Res.string.credits_dev, Res.string.credits_dev_name, Res.string.credits_dev_note),
        CreditBlock(Res.string.credits_pair, Res.string.credits_pair_name, Res.string.credits_pair_note),
        CreditBlock(Res.string.credits_engine, Res.string.credits_engine_name, Res.string.credits_engine_note),
        CreditBlock(Res.string.credits_physics, Res.string.credits_physics_name, Res.string.credits_physics_note),
        CreditBlock(Res.string.credits_art, Res.string.credits_art_name, Res.string.credits_art_note),
        CreditBlock(Res.string.credits_fonts, Res.string.credits_fonts_names, Res.string.credits_fonts_note),
    )

@Composable
private fun Credit(block: CreditBlock) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Heading(block.role)
        Text(
            stringResource(block.name),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        block.note?.let { Note(stringResource(it)) }
    }
}

@Composable
private fun Title(text: String) {
    Text(text, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
}

@Composable
private fun Heading(
    text: StringResource,
) {
    Text(
        stringResource(text).uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 16.dp).semantics { heading() },
    )
}

@Composable
private fun Body(
    text: StringResource,
) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        fontStyle = FontStyle.Italic,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/**
 * Le bloc « terminal » sur fond vert forêt, en Inter à chiffres tabulaires (pas de police monospace en plus). TalkBack
 * le lit comme une phrase simple, pas caractère par caractère. La ligne des traceurs repose sur le contrôle des
 * dépendances de la CI (`scripts/check-trackers.sh`).
 */
@Composable
private fun Terminal() {
    val summary = stringResource(Res.string.credits_terminal_description)
    Surface(
        shape = MaterialTheme.shapes.large,
        // Vert forêt et texte bouleau dans les deux thèmes (le primaire du thème sombre est un vert clair).
        color = TERMINAL_FOREST,
        contentColor = TERMINAL_BIRCH,
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = summary },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "$ molkky-board --credits",
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            )
            listOf(
                Res.string.credits_terminal_pins to "[12/12] OK",
                Res.string.credits_terminal_molkky to "OK",
                Res.string.credits_terminal_trackers to stringResource(Res.string.credits_terminal_none),
                Res.string.credits_terminal_loading to "OK",
            ).forEach { (label, value) -> TerminalLine(stringResource(label), value) }
        }
    }
}

@Composable
private fun TerminalLine(label: String, value: String) {
    val style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("> $label", style = style)
        Text(DOTS, style = style, maxLines = 1, overflow = TextOverflow.Clip, modifier = Modifier.weight(1f))
        Text(" $value", style = style, maxLines = 1)
    }
}

private val DOTS = "…".repeat(40)
private val TERMINAL_FOREST = Color(0xFF1F4D3A)
private val TERMINAL_BIRCH = Color(0xFFF4EBDD)

/** Les chiffres qui comptent. Les zéros sont vrais : aucune pub, aucun traceur, aucun SDK d'analytics, aucun cookie. */
@Composable
private fun ProductionStats() {
    val rows =
        listOf(
            stringResource(Res.string.credits_stat_ads) to "0",
            stringResource(Res.string.credits_stat_trackers) to "0",
            stringResource(Res.string.credits_stat_analytics) to "0",
            stringResource(Res.string.credits_stat_cookies) to stringResource(Res.string.credits_stat_cookies_value),
            stringResource(Res.string.credits_stat_sold) to "0",
            stringResource(Res.string.credits_stat_pins) to "12",
            stringResource(Res.string.credits_stat_target) to stringResource(Res.string.credits_stat_target_value),
            stringResource(Res.string.credits_stat_gradle) to stringResource(Res.string.credits_stat_gradle_value),
        )
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { (label, value) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    // Grands chiffres pour les nombres ; une valeur en mots garde la taille du texte.
                    val numeric = value.all { it.isDigit() }
                    val style =
                        if (numeric) MolkkyBoardTheme.typography.scoreSmall else MaterialTheme.typography.titleMedium
                    // Une phrase partage la largeur avec le libellé : les deux passent à la ligne au besoin, sans
                    // que le libellé soit écrasé.
                    Text(
                        value,
                        style = style,
                        textAlign = TextAlign.End,
                        modifier = if (value.length > SHORT_VALUE) Modifier.weight(1f) else Modifier,
                    )
                }
            }
        }
    }
}

/**
 * Scène post-générique : la petite étoile safran de l'intro, qui scintille **une seule fois** (un flash, conforme à la
 * contrainte photosensible) quand on arrive au bout du générique.
 */
@Composable
private fun Sparkle(play: Boolean) {
    val progress = remember { Animatable(0f) }
    var played by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(play) {
        if (!play || played) return@LaunchedEffect
        played = true
        progress.animateTo(1f, tween(SPARKLE_MS, easing = LinearEasing))
    }
    val saffron = MolkkyBoardTheme.colors.saffron
    Canvas(Modifier.size(48.dp).clearAndSetSemantics {}) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val half = size.minDimension / 2 * sin(p * PI.toFloat())
        val c = center
        drawLine(saffron, Offset(c.x - half, c.y), Offset(c.x + half, c.y), 4.dp.toPx(), StrokeCap.Round)
        drawLine(saffron, Offset(c.x, c.y - half), Offset(c.x, c.y + half), 4.dp.toPx(), StrokeCap.Round)
    }
}

private const val END_SLACK = 24

/** Au-delà, une valeur des chiffres de production partage la largeur avec son libellé (retour à la ligne au besoin). */
private const val SHORT_VALUE = 24
private const val SPARKLE_MS = 700
