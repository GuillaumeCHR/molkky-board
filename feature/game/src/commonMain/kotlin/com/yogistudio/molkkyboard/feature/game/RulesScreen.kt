package com.yogistudio.molkkyboard.feature.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.component.MBDragHandle
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.designsystem.theme.highlight
import com.yogistudio.molkkyboard.core.model.withoutDiacritics
import com.yogistudio.molkkyboard.feature.game.resources.Res
import com.yogistudio.molkkyboard.feature.game.resources.help_app_title
import com.yogistudio.molkkyboard.feature.game.resources.help_backup_a
import com.yogistudio.molkkyboard.feature.game.resources.help_backup_q
import com.yogistudio.molkkyboard.feature.game.resources.help_fix_a
import com.yogistudio.molkkyboard.feature.game.resources.help_fix_q
import com.yogistudio.molkkyboard.feature.game.resources.help_guide_a
import com.yogistudio.molkkyboard.feature.game.resources.help_guide_q
import com.yogistudio.molkkyboard.feature.game.resources.help_phones_a
import com.yogistudio.molkkyboard.feature.game.resources.help_phones_q
import com.yogistudio.molkkyboard.feature.game.resources.help_players_a
import com.yogistudio.molkkyboard.feature.game.resources.help_players_q
import com.yogistudio.molkkyboard.feature.game.resources.help_privacy_a
import com.yogistudio.molkkyboard.feature.game.resources.help_privacy_q
import com.yogistudio.molkkyboard.feature.game.resources.help_privacy_single_a
import com.yogistudio.molkkyboard.feature.game.resources.help_quick_a
import com.yogistudio.molkkyboard.feature.game.resources.help_quick_q
import com.yogistudio.molkkyboard.feature.game.resources.help_resume_a
import com.yogistudio.molkkyboard.feature.game.resources.help_resume_q
import com.yogistudio.molkkyboard.feature.game.resources.help_search
import com.yogistudio.molkkyboard.feature.game.resources.help_share_a
import com.yogistudio.molkkyboard.feature.game.resources.help_share_q
import com.yogistudio.molkkyboard.feature.game.resources.help_share_single_a
import com.yogistudio.molkkyboard.feature.game.resources.help_theme_a
import com.yogistudio.molkkyboard.feature.game.resources.help_theme_q
import com.yogistudio.molkkyboard.feature.game.resources.rules_duel
import com.yogistudio.molkkyboard.feature.game.resources.rules_duel_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_foot_a
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_foot_q
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_leaning_a
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_leaning_q
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_moved_a
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_moved_q
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_out_a
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_out_q
import com.yogistudio.molkkyboard.feature.game.resources.rules_faq_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_gear
import com.yogistudio.molkkyboard.feature.game.resources.rules_gear_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_go_to
import com.yogistudio.molkkyboard.feature.game.resources.rules_killer
import com.yogistudio.molkkyboard.feature.game.resources.rules_killer_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_misses
import com.yogistudio.molkkyboard.feature.game.resources.rules_misses_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_molkkout
import com.yogistudio.molkkyboard.feature.game.resources.rules_molkkout_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_part_modes
import com.yogistudio.molkkyboard.feature.game.resources.rules_part_play
import com.yogistudio.molkkyboard.feature.game.resources.rules_part_prepare
import com.yogistudio.molkkyboard.feature.game.resources.rules_part_together
import com.yogistudio.molkkyboard.feature.game.resources.rules_part_win
import com.yogistudio.molkkyboard.feature.game.resources.rules_points
import com.yogistudio.molkkyboard.feature.game.resources.rules_points_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_raise
import com.yogistudio.molkkyboard.feature.game.resources.rules_raise_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_search
import com.yogistudio.molkkyboard.feature.game.resources.rules_search_empty
import com.yogistudio.molkkyboard.feature.game.resources.rules_setup
import com.yogistudio.molkkyboard.feature.game.resources.rules_setup_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_sudden_death
import com.yogistudio.molkkyboard.feature.game.resources.rules_sudden_death_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_teams
import com.yogistudio.molkkyboard.feature.game.resources.rules_teams_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_throw
import com.yogistudio.molkkyboard.feature.game.resources.rules_throw_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_variants
import com.yogistudio.molkkyboard.feature.game.resources.rules_variants_title
import com.yogistudio.molkkyboard.feature.game.resources.rules_win
import com.yogistudio.molkkyboard.feature.game.resources.rules_win_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Règles du jeu (Réglages, accueil, raccourci) : écran plein, avec barre de titre. */
@Composable
fun RulesScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.rules_title), onBack)
        RulesContent(Modifier.navigationBarsPadding())
    }
}

/** Règles du jeu en pleine partie : une feuille qui ne fait pas quitter la partie. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RulesSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        dragHandle = { MBDragHandle() },
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Text(
            stringResource(Res.string.rules_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = MBDimens.ScreenPadding).semantics { heading() },
        )
        RulesContent(Modifier.navigationBarsPadding())
    }
}

/** Une règle : titre, texte, chiffre clé éventuel et illustration (schéma animé). */
private class RuleItem(
    val title: StringResource,
    val body: StringResource,
    val key: String? = null,
    val illustration: (@Composable () -> Unit)? = null,
)

private class RulePart(
    val title: StringResource,
    val rules: List<RuleItem>,
)

private val PARTS =
    listOf(
        RulePart(
            Res.string.rules_part_prepare,
            listOf(
                RuleItem(Res.string.rules_gear_title, Res.string.rules_gear),
                // Formation officielle : 1-2 devant, 7-9-8 au fond.
                RuleItem(
                    Res.string.rules_setup_title,
                    Res.string.rules_setup,
                    key = "3,5 m",
                ) { PlacementGuide() },
            ),
        ),
        RulePart(
            Res.string.rules_part_play,
            listOf(
                RuleItem(Res.string.rules_throw_title, Res.string.rules_throw),
                RuleItem(Res.string.rules_points_title, Res.string.rules_points, key = "1 = n°") { PointsDemo() },
                RuleItem(Res.string.rules_raise_title, Res.string.rules_raise),
            ),
        ),
        RulePart(
            Res.string.rules_part_win,
            listOf(
                RuleItem(Res.string.rules_win_title, Res.string.rules_win, key = "50") { OvershootDemo() },
                RuleItem(Res.string.rules_misses_title, Res.string.rules_misses, key = "3 ✗") { MissesDemo() },
            ),
        ),
        RulePart(
            Res.string.rules_part_together,
            listOf(
                RuleItem(Res.string.rules_teams_title, Res.string.rules_teams),
                RuleItem(
                    Res.string.rules_molkkout_title,
                    Res.string.rules_molkkout,
                    key = "6 4 12 10 8",
                ) { MolkkoutDemo() },
                RuleItem(Res.string.rules_variants_title, Res.string.rules_variants),
            ),
        ),
        // Modes de jeu (`RULES_MODES.md`), choisis à la création de la partie.
        RulePart(
            Res.string.rules_part_modes,
            listOf(
                RuleItem(Res.string.rules_sudden_death_title, Res.string.rules_sudden_death, key = "> 50 ✗"),
                RuleItem(
                    Res.string.rules_duel_title,
                    Res.string.rules_duel,
                    key = "6 4 12 10 8",
                ) { MolkkoutPlacement() },
                RuleItem(Res.string.rules_killer_title, Res.string.rules_killer) { KillerIllustration() },
            ),
        ),
        RulePart(
            Res.string.rules_faq_title,
            listOf(
                RuleItem(Res.string.rules_faq_leaning_q, Res.string.rules_faq_leaning_a),
                RuleItem(Res.string.rules_faq_out_q, Res.string.rules_faq_out_a),
                RuleItem(Res.string.rules_faq_foot_q, Res.string.rules_faq_foot_a),
                RuleItem(Res.string.rules_faq_moved_q, Res.string.rules_faq_moved_a),
            ),
        ),
    )

/**
 * Questions sur l'utilisation de l'app : affichées seulement dans l'écran « Aide ». Sans partie à côté ([nearby] faux,
 * première version iOS), la question sur les téléphones disparaît et le partage se limite à l'image.
 */
private fun appHelp(nearby: Boolean): RulePart =
    RulePart(
        Res.string.help_app_title,
        listOfNotNull(
            RuleItem(Res.string.help_fix_q, Res.string.help_fix_a),
            RuleItem(Res.string.help_resume_q, Res.string.help_resume_a),
            RuleItem(Res.string.help_players_q, Res.string.help_players_a),
            RuleItem(Res.string.help_quick_q, Res.string.help_quick_a),
            RuleItem(Res.string.help_phones_q, Res.string.help_phones_a).takeIf { nearby },
            RuleItem(Res.string.help_share_q, if (nearby) Res.string.help_share_a else Res.string.help_share_single_a),
            RuleItem(Res.string.help_theme_q, Res.string.help_theme_a),
            RuleItem(Res.string.help_backup_q, Res.string.help_backup_a),
            RuleItem(Res.string.help_guide_q, Res.string.help_guide_a),
            RuleItem(
                Res.string.help_privacy_q,
                if (nearby) Res.string.help_privacy_a else Res.string.help_privacy_single_a,
            ),
        ),
    )

/** Minuscules sans accents : « reglés » trouve « Règles ». */
private fun String.searchable(): String = lowercase().withoutDiacritics()

/**
 * Les règles reformulées simplement (`docs/RULES.md`), en sections courtes et illustrées : de quoi lancer une partie
 * correcte avec l'app seule, même sans avoir jamais joué. Un sommaire mène à chaque partie ; la recherche filtre les
 * règles (titre et texte, sans tenir compte des accents).
 */
@Composable
fun RulesContent(
    modifier: Modifier = Modifier,
    appHelp: Boolean = false,
    footer: (@Composable () -> Unit)? = null,
    nearby: Boolean = true,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val needle = query.trim().searchable()
    // Dans l'aide, les questions sur l'app viennent en premier : c'est ce qu'on y cherche le plus souvent.
    val all = remember(appHelp, nearby) { if (appHelp) listOf(appHelp(nearby)) + PARTS else PARTS }
    // Texte cherché de chaque règle, dans la langue de l'écran.
    val texts = all.flatMap { it.rules }.associateWith { "${stringResource(it.title)} ${stringResource(it.body)}" }
    val parts =
        remember(needle, texts, all) {
            if (needle.isEmpty()) {
                all
            } else {
                all.mapNotNull { part ->
                    val rules =
                        part.rules.filter { rule ->
                            texts.getValue(rule).searchable().contains(needle)
                        }
                    if (rules.isEmpty()) null else RulePart(part.title, rules)
                }
            }
        }
    val requesters = remember(all) { all.associate { it.title to BringIntoViewRequester() } }
    val scope = rememberCoroutineScope()
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MBDimens.ScreenPadding)
            .padding(bottom = MBDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(MBDimens.Gap),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it.take(MAX_QUERY) },
            label = { Text(stringResource(if (appHelp) Res.string.help_search else Res.string.rules_search)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (needle.isEmpty()) {
            // Sommaire : un tap fait défiler jusqu'à la partie.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                all.forEach { part ->
                    // TalkBack distingue l'entrée du sommaire de l'intertitre du même nom.
                    val goTo = stringResource(Res.string.rules_go_to, stringResource(part.title))
                    AssistChip(
                        onClick = { scope.launch { requesters.getValue(part.title).bringIntoView() } },
                        label = { Text(stringResource(part.title)) },
                        modifier = Modifier.semantics { contentDescription = goTo },
                    )
                }
            }
        }
        if (parts.isEmpty()) {
            Text(stringResource(Res.string.rules_search_empty), style = MaterialTheme.typography.bodyLarge)
        }
        parts.forEach { part ->
            Part(part.title, Modifier.bringIntoViewRequester(requesters.getValue(part.title)))
            part.rules.forEach { Rule(it) }
        }
        footer?.invoke()
    }
}

/** Intertitre d'une grande partie (« Préparer », « Jouer »…). */
@Composable
private fun Part(
    title: StringResource,
    modifier: Modifier,
) {
    Text(
        stringResource(title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 20.dp).semantics { heading() },
    )
}

/** Une règle dans sa carte : titre, chiffre clé éventuel, texte et illustration. */
@Composable
private fun Rule(rule: RuleItem) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MBDimens.SmallGap),
            ) {
                Text(
                    stringResource(rule.title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                if (rule.key != null) {
                    Surface(shape = CircleShape, color = MolkkyBoardTheme.colors.highlight(KEY_ALPHA)) {
                        Text(
                            rule.key,
                            style = MolkkyBoardTheme.typography.scoreSmall,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(stringResource(rule.body), style = MaterialTheme.typography.bodyLarge)
            rule.illustration?.invoke()
        }
    }
}

private const val KEY_ALPHA = 0.3f
private const val MAX_QUERY = 40
