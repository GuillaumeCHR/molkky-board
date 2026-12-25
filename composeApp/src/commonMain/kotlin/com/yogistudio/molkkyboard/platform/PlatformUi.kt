package com.yogistudio.molkkyboard.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.yogistudio.molkkyboard.feature.game.ConnectionBadge
import kotlinx.coroutines.flow.Flow

/**
 * Écrans et services propres à la plateforme, fournis par l'app Android (`:app`), et plus tard par l'app iOS :
 * partie à côté (réseau local), feuille de partage, licences des bibliothèques, permission des notifications.
 */
interface PlatformUi {
    /** Partie à côté disponible (Android) : boutons « Rejoindre » et « Inviter des téléphones ». */
    val nearby: Boolean get() = true

    /** Notification de partie en cours disponible (Android) : réglage affiché. */
    val ongoingNotification: Boolean get() = true

    /** Lien « Noter » vers la fiche de l'app, ou `null` s'il n'y en a pas encore. */
    val storeLink: StoreLink? get() = StoreLink.GooglePlay

    /** Licences des bibliothèques open source (collectées au build). */
    @Composable
    fun Licenses(onBack: () -> Unit)

    /** Rejoindre une partie à côté (scan du QR code de l'organisateur). */
    @Composable
    fun Join(link: String?, onBack: () -> Unit, onJoined: (gameId: String) -> Unit)

    /** Inviter des téléphones dans la partie [gameId]. */
    @Composable
    fun Invite(gameId: String, onBack: () -> Unit)

    /** Partager un moment de la partie (vignette, mini-clip). */
    @Composable
    fun Share(onBack: () -> Unit)

    /** Partie à côté vue depuis l'écran de jeu : pastille de connexion, avertissements, départ. */
    @Composable
    fun rememberGameSharing(gameId: String): GameSharing

    /** Demande, une seule fois, la permission d'afficher la notification de partie en cours. */
    @Composable
    fun NotificationPrompt(prompted: Boolean?, enabled: Boolean, onPrompted: () -> Unit)
}

/** Partie à côté vue depuis l'écran de jeu. */
class GameSharing(
    val connection: ConnectionBadge?,
    val notices: Flow<String>,
    val leave: () -> Unit,
)

/** Fiche de l'app dans une boutique, pour le lien « Noter ». */
enum class StoreLink { GooglePlay, AppStore }

/** Version de l'app et options de build. */
data class BuildInfo(
    val versionName: String,
    val versionCode: Int,
    val debug: Boolean,
    /** « Envoyer un retour » : versions de test seulement. */
    val feedback: Boolean,
)

val LocalBuildInfo =
    staticCompositionLocalOf { BuildInfo(versionName = "", versionCode = 0, debug = false, feedback = false) }

/** Adresse de contact publique dédiée de Yogi Studio (retours, plantages, sécurité). */
const val SUPPORT_EMAIL = "yogistudiofr@gmail.com"

/** « Molkky Board 1.1.0 · Android 16 (API 36) · Fairphone FP6 » : version et modèle, rien d'autre. */
fun deviceSummary(build: BuildInfo): String = "Molkky Board ${build.versionName} · ${platformSummary()}"

/** Système et modèle de l'appareil. */
internal expect fun platformSummary(): String

/**
 * Ouvre l'app d'e-mail avec un message prérempli à [SUPPORT_EMAIL] : l'utilisateur relit et choisit d'envoyer ou
 * non. Le rappel renvoie `false` si aucune app d'e-mail n'est disponible.
 */
@Composable
internal expect fun rememberEmailComposer(): (subject: String, body: String) -> Boolean

/** Langue choisie dans l'app (« fr », « en »), ou celle du téléphone faute de choix. */
internal expect fun currentAppLanguage(): String

/** Change la langue de l'app (l'interface se recompose dans la nouvelle langue). */
internal expect fun setAppLanguage(tag: String)

/** Sélecteurs de documents de la plateforme (aucune permission de stockage). */
class DocumentPickers(
    val create: (fileName: String) -> Unit,
    val open: () -> Unit,
)

/** [onCreated] et [onOpened] reçoivent l'adresse du document choisi (propre à la plateforme). */
@Composable
internal expect fun rememberDocumentPickers(
    mimeType: String,
    onCreated: (String) -> Unit,
    onOpened: (String) -> Unit,
): DocumentPickers
