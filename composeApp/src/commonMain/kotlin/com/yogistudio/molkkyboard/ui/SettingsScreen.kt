package com.yogistudio.molkkyboard.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.nav_settings
import com.yogistudio.molkkyboard.app.resources.settings_about
import com.yogistudio.molkkyboard.app.resources.settings_backup
import com.yogistudio.molkkyboard.app.resources.settings_backup_done
import com.yogistudio.molkkyboard.app.resources.settings_backup_failed
import com.yogistudio.molkkyboard.app.resources.settings_backup_file
import com.yogistudio.molkkyboard.app.resources.settings_backup_hint
import com.yogistudio.molkkyboard.app.resources.settings_cancel
import com.yogistudio.molkkyboard.app.resources.settings_coming_hint
import com.yogistudio.molkkyboard.app.resources.settings_data
import com.yogistudio.molkkyboard.app.resources.settings_delete_all
import com.yogistudio.molkkyboard.app.resources.settings_delete_all_confirm
import com.yogistudio.molkkyboard.app.resources.settings_delete_all_done
import com.yogistudio.molkkyboard.app.resources.settings_delete_all_hint
import com.yogistudio.molkkyboard.app.resources.settings_delete_all_text
import com.yogistudio.molkkyboard.app.resources.settings_delete_all_title
import com.yogistudio.molkkyboard.app.resources.settings_display
import com.yogistudio.molkkyboard.app.resources.settings_game
import com.yogistudio.molkkyboard.app.resources.settings_guide
import com.yogistudio.molkkyboard.app.resources.settings_guide_hint
import com.yogistudio.molkkyboard.app.resources.settings_help
import com.yogistudio.molkkyboard.app.resources.settings_help_hint
import com.yogistudio.molkkyboard.app.resources.settings_input_hint
import com.yogistudio.molkkyboard.app.resources.settings_input_mode
import com.yogistudio.molkkyboard.app.resources.settings_input_pins
import com.yogistudio.molkkyboard.app.resources.settings_input_quick
import com.yogistudio.molkkyboard.app.resources.settings_language
import com.yogistudio.molkkyboard.app.resources.settings_language_en
import com.yogistudio.molkkyboard.app.resources.settings_language_fr
import com.yogistudio.molkkyboard.app.resources.settings_notification
import com.yogistudio.molkkyboard.app.resources.settings_notification_hint
import com.yogistudio.molkkyboard.app.resources.settings_playful_rules
import com.yogistudio.molkkyboard.app.resources.settings_playful_rules_hint
import com.yogistudio.molkkyboard.app.resources.settings_ready_card
import com.yogistudio.molkkyboard.app.resources.settings_ready_card_hint
import com.yogistudio.molkkyboard.app.resources.settings_restore
import com.yogistudio.molkkyboard.app.resources.settings_restore_added
import com.yogistudio.molkkyboard.app.resources.settings_restore_hint
import com.yogistudio.molkkyboard.app.resources.settings_restore_invalid
import com.yogistudio.molkkyboard.app.resources.settings_restore_newer
import com.yogistudio.molkkyboard.app.resources.settings_restore_not_backup
import com.yogistudio.molkkyboard.app.resources.settings_restore_present
import com.yogistudio.molkkyboard.app.resources.settings_restore_too_large
import com.yogistudio.molkkyboard.app.resources.settings_restore_unreadable
import com.yogistudio.molkkyboard.app.resources.settings_sounds
import com.yogistudio.molkkyboard.app.resources.settings_sunlight
import com.yogistudio.molkkyboard.app.resources.settings_sunlight_hint
import com.yogistudio.molkkyboard.app.resources.settings_theme
import com.yogistudio.molkkyboard.app.resources.settings_theme_dark
import com.yogistudio.molkkyboard.app.resources.settings_theme_light
import com.yogistudio.molkkyboard.app.resources.settings_theme_system
import com.yogistudio.molkkyboard.app.resources.settings_voice
import com.yogistudio.molkkyboard.app.resources.settings_voice_hint
import com.yogistudio.molkkyboard.app.resources.settings_voice_rate
import com.yogistudio.molkkyboard.app.resources.settings_voice_volume
import com.yogistudio.molkkyboard.core.data.RestoreError
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.component.ObscuredTouchGuard
import com.yogistudio.molkkyboard.core.designsystem.icon.MBIcons
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.platform.currentAppLanguage
import com.yogistudio.molkkyboard.platform.rememberDocumentPickers
import com.yogistudio.molkkyboard.platform.setAppLanguage
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/**
 * Langues de l'application. Sans choix explicite, l'app suit le téléphone s'il est en anglais, et reste en
 * français sinon (les textes par défaut sont en français) : la case cochée montre toujours la langue affichée.
 */
private enum class AppLanguage(
    val tag: String,
    val flag: String,
    val label: StringResource,
) {
    French("fr", "🇫🇷", Res.string.settings_language_fr),
    English("en", "🇬🇧", Res.string.settings_language_en),
    ;

    companion object {
        fun current(): AppLanguage {
            val tag = currentAppLanguage()
            return entries.firstOrNull { it.tag == tag } ?: English
        }
    }
}

@Composable
internal fun SettingsScreen(
    onAbout: () -> Unit,
    onPlayfulRules: () -> Unit,
    onHelp: () -> Unit,
    onReplayGuide: () -> Unit,
    /** Notification de partie en cours disponible sur cette plateforme. */
    notification: Boolean = true,
    viewModel: SettingsViewModel = metroViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.nav_settings))
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MBDimens.ScreenPadding)
                    .padding(bottom = MBDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(MBDimens.Gap),
        ) {
            SectionTitle(Res.string.settings_display)
            ThemeCard(
                settings.themeMode,
                settings.sunlight,
                onTheme = viewModel::chooseTheme,
                onSunlight = { viewModel.setSunlight(true) },
            )
            LanguageCard()

            SectionTitle(Res.string.settings_game)
            SettingsCard {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap)) {
                    Text(stringResource(Res.string.settings_input_mode), style = MaterialTheme.typography.titleMedium)
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        InputMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = settings.inputMode == mode,
                                onClick = { viewModel.setInputMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index, InputMode.entries.size),
                                modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                                icon = {},
                            ) {
                                Text(
                                    stringResource(
                                        if (mode ==
                                            InputMode.PINS
                                        ) {
                                            Res.string.settings_input_pins
                                        } else {
                                            Res.string.settings_input_quick
                                        },
                                    ),
                                )
                            }
                        }
                    }
                    Hint(Res.string.settings_input_hint)
                }
            }
            SettingsLink(Res.string.settings_help, Res.string.settings_help_hint, onHelp)
            SettingsLink(Res.string.settings_playful_rules, Res.string.settings_playful_rules_hint, onPlayfulRules)
            SettingsSwitch(
                Res.string.settings_ready_card,
                Res.string.settings_ready_card_hint,
                settings.showReadyCard,
                onChange = viewModel::setReadyCard,
            )
            SettingsLink(
                Res.string.settings_guide,
                Res.string.settings_guide_hint,
                // Les bulles sont réactivées puis la prise en main se rejoue tout de suite, sur une nouvelle partie.
                {
                    viewModel.replayGuide()
                    onReplayGuide()
                },
            )
            SettingsSwitch(
                Res.string.settings_voice,
                Res.string.settings_voice_hint,
                settings.voiceAnnouncements,
                onChange = viewModel::setVoiceAnnouncements,
            )
            if (settings.voiceAnnouncements) {
                SettingsSlider(Res.string.settings_voice_rate, settings.voiceRate, VOICE_RATES, viewModel::setVoiceRate)
                SettingsSlider(
                    Res.string.settings_voice_volume,
                    settings.voiceVolume,
                    VOICE_VOLUMES,
                    viewModel::setVoiceVolume,
                )
            }
            if (notification) {
                SettingsSwitch(
                    Res.string.settings_notification,
                    Res.string.settings_notification_hint,
                    settings.ongoingNotification,
                    onChange = viewModel::setOngoingNotification,
                )
            }
            SettingsSwitch(
                Res.string.settings_sounds,
                Res.string.settings_coming_hint,
                settings.sounds,
                onChange = viewModel::setSounds,
            )

            SectionTitle(Res.string.settings_data)
            DataSection(viewModel)

            SettingsLink(Res.string.settings_about, null, onAbout)
        }
    }
}

/**
 * Sauvegarde et restauration par fichier (sélecteur de documents Android : aucune permission de stockage), et
 * suppression de toutes les données, avec confirmation.
 */
@Composable
private fun DataSection(viewModel: SettingsViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val fileName =
        stringResource(
            Res.string.settings_backup_file,
            Clock.System.todayIn(TimeZone.currentSystemDefault()).toString(),
        )
    val documents = rememberDocumentPickers(BACKUP_MIME, viewModel::backupTo, viewModel::restoreFrom)
    SettingsLink(
        Res.string.settings_backup,
        Res.string.settings_backup_hint,
        { documents.create(fileName) },
        enabled = !data.busy,
    )
    SettingsLink(
        Res.string.settings_restore,
        Res.string.settings_restore_hint,
        documents.open,
        enabled = !data.busy,
    )
    SettingsLink(
        Res.string.settings_delete_all,
        Res.string.settings_delete_all_hint,
        { confirmDelete = true },
        enabled = !data.busy,
        danger = true,
    )
    if (data.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    data.message?.let { message ->
        Text(
            dataMessage(message),
            style = MaterialTheme.typography.bodyMedium,
            color =
                if (message is DataMessage.BackupFailed || message is DataMessage.RestoreFailed) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(Res.string.settings_delete_all_title)) },
            text = {
                ObscuredTouchGuard()
                Text(stringResource(Res.string.settings_delete_all_text))
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteAll()
                }) {
                    Text(
                        stringResource(Res.string.settings_delete_all_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.settings_cancel)) }
            },
        )
    }
}

@Composable
private fun dataMessage(message: DataMessage): String =
    when (message) {
        DataMessage.BackupDone -> {
            stringResource(Res.string.settings_backup_done)
        }

        DataMessage.BackupFailed -> {
            stringResource(Res.string.settings_backup_failed)
        }

        DataMessage.Deleted -> {
            stringResource(Res.string.settings_delete_all_done)
        }

        is DataMessage.RestoreFailed -> {
            stringResource(
                when (message.error) {
                    RestoreError.NOT_A_BACKUP -> Res.string.settings_restore_not_backup
                    RestoreError.NEWER_VERSION -> Res.string.settings_restore_newer
                    RestoreError.TOO_LARGE -> Res.string.settings_restore_too_large
                    RestoreError.UNREADABLE -> Res.string.settings_restore_unreadable
                },
            )
        }

        is DataMessage.Restored -> {
            val report = message.report
            buildList {
                add(pluralStringResource(Res.plurals.settings_restore_added, report.gamesAdded, report.gamesAdded))
                if (report.gamesAlreadyThere > 0) {
                    add(
                        pluralStringResource(
                            Res.plurals.settings_restore_present,
                            report.gamesAlreadyThere,
                            report.gamesAlreadyThere,
                        ),
                    )
                }
                if (report.gamesInvalid > 0) {
                    add(
                        pluralStringResource(
                            Res.plurals.settings_restore_invalid,
                            report.gamesInvalid,
                            report.gamesInvalid,
                        ),
                    )
                }
            }.joinToString(" · ")
        }
    }

private const val BACKUP_MIME = "application/json"

/**
 * Thème, appliqué tout de suite (ce qui en donne l'aperçu). « Plein soleil » est un quatrième choix : un thème clair à
 * contraste renforcé qui remplace les autres. Le quitter revient au thème choisi avant.
 */
@Composable
private fun ThemeCard(
    current: ThemeMode,
    sunlight: Boolean,
    onTheme: (ThemeMode) -> Unit,
    onSunlight: () -> Unit,
) {
    SettingsCard {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                stringResource(Res.string.settings_theme),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            ThemeMode.entries.forEach { mode ->
                ThemeOption(
                    label =
                        when (mode) {
                            ThemeMode.SYSTEM -> Res.string.settings_theme_system
                            ThemeMode.LIGHT -> Res.string.settings_theme_light
                            ThemeMode.DARK -> Res.string.settings_theme_dark
                        },
                    selected = !sunlight && current == mode,
                    onClick = { onTheme(mode) },
                )
            }
            ThemeOption(Res.string.settings_sunlight, sunlight, onSunlight, hint = Res.string.settings_sunlight_hint)
        }
    }
}

@Composable
private fun ThemeOption(
    label: StringResource,
    selected: Boolean,
    onClick: () -> Unit,
    hint: StringResource? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .heightIn(min = MBDimens.MinTouch)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 12.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
            if (hint != null) {
                Text(
                    stringResource(hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Langue de l'application (Android 13+ : la même que dans les réglages système de l'app). */
@Composable
private fun LanguageCard() {
    var current by remember { mutableStateOf(AppLanguage.current()) }
    SettingsCard {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                stringResource(Res.string.settings_language),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            AppLanguage.entries.forEach { language ->
                val selected = current == language
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = selected, role = Role.RadioButton) {
                                current = language
                                setAppLanguage(language.tag)
                            }.heightIn(min = MBDimens.MinTouch)
                            .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selected, onClick = null)
                    Text(
                        "${language.flag}  ${stringResource(language.label)}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: StringResource,
) {
    Text(
        stringResource(title).uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, content = content)
}

@Composable
private fun SettingsSwitch(
    title: StringResource,
    hint: StringResource?,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    SettingsCard {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
                    .heightIn(min = 72.dp)
                    .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsLabel(title, hint, Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
    }
}

/** Curseur réglé au relâchement (pas d'écriture DataStore à chaque pixel). */
@Composable
private fun SettingsSlider(
    title: StringResource,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    var current by remember(value) { mutableStateOf(value) }
    SettingsCard {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Slider(
                value = current,
                onValueChange = { current = it },
                onValueChangeFinished = { onChange(current) },
                valueRange = range,
            )
        }
    }
}

private val VOICE_RATES = 0.5f..2f
private val VOICE_VOLUMES = 0.1f..1f

@Composable
private fun SettingsLink(
    title: StringResource,
    hint: StringResource?,
    onClick: () -> Unit,
    enabled: Boolean = true,
    danger: Boolean = false,
) {
    SettingsCard {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled, onClick = onClick)
                    .heightIn(min = 72.dp)
                    .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsLabel(
                title,
                hint,
                Modifier.weight(1f),
                if (danger) MaterialTheme.colorScheme.error else Color.Unspecified,
            )
            Icon(MBIcons.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun SettingsLabel(
    title: StringResource,
    hint: StringResource?,
    modifier: Modifier,
    color: Color = Color.Unspecified,
) {
    Column(modifier.padding(vertical = 12.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = color)
        if (hint != null) Hint(hint)
    }
}

@Composable
private fun Hint(
    hint: StringResource,
) {
    Text(
        stringResource(hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
