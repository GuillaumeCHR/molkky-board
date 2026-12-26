# Fiche App Store — Molkky Board (iPhone)

À coller dans App Store Connect › Apps › Molkky Board. Première version iOS : **un seul téléphone** (ni partie à côté,
ni mini-vidéo ni GIF) ; tout ce qui suit doit rester vrai pour cette version. Langue principale : anglais (États-Unis),
localisation française en plus.

## Informations de l'app (App Information)

| Champ | Valeur |
|---|---|
| Nom (30 max) | Molkky Board |
| Bundle ID | com.yogistudio.molkkyboard |
| Catégorie principale | Sports |
| Catégorie secondaire | Jeux › Jeux de société (*Board*), facultatif |
| Droits de contenu | Aucun contenu de tiers |
| Classification par âge | 4+ (questionnaire 2026 : tout à « Non » ou « Aucun », sauf « Concours » à « Peu fréquent » ; « Fréquent » donnerait 13+. Non proposée en Afghanistan et au Maroc) |
| Prix | Gratuit, tous pays ; aucun achat intégré |
| URL de la politique de confidentialité | https://guillaumechr.github.io/molkky-board-site/privacy.html (fr : `/fr/confidentialite.html`) |
| URL d'assistance | https://guillaumechr.github.io/molkky-board-site/ |
| Copyright | 2026 Yogi Studio |
| Chiffrement (export) | Aucun : `ITSAppUsesNonExemptEncryption = false` dans l'`Info.plist`, la question n'est plus posée |

## Confidentialité de l'app (App Privacy, « étiquette nutritionnelle »)

- **Collecte de données : « Non, nous ne collectons aucune donnée depuis cette app »** (*Data Not Collected*).
- Vrai pour la version iOS : aucune connexion réseau, aucun SDK tiers ; les parties, profils et photos restent sur
  l'iPhone ; une sauvegarde ou un partage n'a lieu que si l'utilisateur le choisit, vers l'app qu'il choisit.
- Permissions affichées par iOS : appareil photo (photo de joueur ou du moment, facultative) et ajout à la photothèque
  (« Enregistrer l'image » depuis la feuille de partage). La photothèque elle-même n'est jamais lue (sélecteur système).

### Marche à suivre dans App Store Connect

App Store Connect › Apps › Molkky Board › **Confidentialité de l'app** (*App Privacy*) :

1. **URL de la politique de confidentialité** : `https://guillaumechr.github.io/molkky-board-site/privacy.html` ›
   Enregistrer.
2. **Commencer** (*Get Started*) › « Est-ce que vous ou vos partenaires tiers collectez des données depuis cette
   app ? » › **Non, nous ne collectons aucune donnée depuis cette app** › Enregistrer.
3. **Publier** (*Publish*) : l'étiquette affichée sur la fiche devient « Aucune donnée collectée ».

Pourquoi « Non » est exact, d'après la définition d'Apple (« collecter » = transmettre des données hors de l'appareil
de façon à ce que le développeur ou ses partenaires y aient accès plus longtemps que le temps de répondre à la
requête, page *App Privacy Details*) :

- l'app iOS n'ouvre aucune connexion réseau et n'embarque aucun SDK tiers (AboutLibraries : 81 bibliothèques, toutes
  open source, aucune de mesure) ;
- **« Écrire à Yogi Studio » / « Poser une question »** ouvrent l'app d'e-mail de l'iPhone par un lien `mailto:` :
  l'app ne transmet rien elle-même, la personne voit et envoie le message. C'est une demande d'assistance facultative,
  hors de la fonction principale, que la page d'Apple range dans la **divulgation facultative** (*optional disclosure*,
  exemple cité : « customer service requests ») ;
- **sauvegarde et partage** : fichier ou image remis à l'app que la personne choisit (Fichiers, Messages…), rien ne
  passe par Yogi Studio ;
- **données d'Apple** (rapports de plantage et commentaires TestFlight, App Analytics) : « You are not responsible
  for disclosing data collected by Apple ». Si un jour l'app lit elle-même ces données ou en ajoute, revoir l'étiquette.

À revoir avant d'ajouter sur iOS : partie à côté (réseau local, toujours sans collecte), rapports de plantage dans
l'app, comptes (phase 4, collecte réelle : e-mail, pseudo, parties).

### Manifeste de confidentialité (`iosApp/iosApp/PrivacyInfo.xcprivacy`)

Distinct de l'étiquette : depuis le 2024-05-01, App Store Connect refuse une app qui utilise une *required reason
API* sans la déclarer dans ce fichier. Déclaré : aucun suivi, aucun domaine de suivi, aucune donnée collectée, et
trois catégories d'API avec leur raison :

| Catégorie | Raison | Usage dans l'app |
|---|---|---|
| UserDefaults | CA92.1 | langue de l'app (`AppleLanguages`), lue et écrite par l'app seule |
| Horodatage des fichiers | C617.1 | SQLite embarqué et DataStore, fichiers du conteneur de l'app |
| Temps depuis le démarrage | 35F9.1 | temps écoulé (animations, horloges de Compose et de Kotlin/Native), jamais envoyé |

L'espace disque n'est pas utilisé. Si App Store Connect envoie un e-mail « ITMS-91053 » après un envoi, il nomme la
catégorie manquante : l'ajouter ici avec la raison qui correspond à l'usage réel.

## Notes pour l'examen (App Review Information)

> No account or sign-in. The app works fully offline on a single iPhone. To try it: New game › add two players ›
> Start the game › tap the fallen pins › OK. Sharing creates an image on the device and opens the iOS share sheet.
> Mölkky® is a registered trademark of Tactic Games Oy; this independent app is not affiliated with Tactic Games.

Contact : yogistudiofr@gmail.com (le téléphone demandé par Apple est saisi par le porteur du projet, pas ici).

## Anglais (en-US)

**Sous-titre (30 max)** — 27 caractères
Mölkky score keeper & rules

**Mots-clés (100 max, séparés par des virgules, sans espace)** — 96 caractères
molkky,score,keeper,skittles,finnish,lawn,game,scoreboard,counter,tally,outdoor,yard,family,team

**Texte promotionnel (170 max)**
The scoreboard for your Mölkky games: the app applies the rules, fixes mistakes without fuss and brings every throw to life. No account, no ads, works offline.

**Description (4000 max)** — 3113 caractères

Molkky Board is the score keeper for your Mölkky games, the Finnish skittles lawn game: the app runs the scoreboard so everyone can keep their eyes on the pins. The app applies the rules, fixes mistakes without fuss and brings every throw to life.

Fast, mistake-proof scoring
• Two ways to enter a throw: tap the fallen pins, or type the points of the throw (0 to 12) on the quick pad.
• A preview before you confirm ("+7 → 38"): nothing is saved until you tap OK, so no turn is skipped by accident.
• Entered a throw wrong? Edit or delete any throw, even several rounds later: scores, drops back to 25, eliminations and the winner are all recalculated.
• Undo the last throw with a single tap.

Every rule, applied for you
• Exactly 50 points, back to 25 if you go over, out after three misses in a row.
• Solo or team play, with a throwing order you set by drag and drop and can still change between rounds.
• Someone arrives late? Add them mid-game. Someone has to leave? Remove them.
• Advanced rules: target score, what happens when you go over, what happens after three misses, and a family mode to balance skill levels.
• The round number is always on screen, and the full scoreboard is one tap away.
• Two-set matches with the official tie-break, the Mölkkout.

Four ways to play
• Classic: the official rules, or your own variants.
• Sudden death: going over 50 knocks you out on the spot.
• Mölkkout duel: two sides, five pins, a few throws.
• Killer: everyone gets a pin and a few lives. Knock down your own pin to become a killer, then aim at the others'. Last one standing wins.

New to the game?
• Built-in help with search: using the app, rules with simple animated diagrams, and frequently asked questions.
• The starting formation of the pins and the throwing distance, at a glance.
• A guided first game with a few tips, no video to watch.

Every throw becomes a moment
• Animations for victories, eliminations and the famous "12!".
• Optional offline voice announcements: "Léa to throw, needs 7".
• Named teams with their own color and emblem, building up their track record game after game.
• A Hall of Fame for players and teams: wins, fastest win, perfect game, and more records and badges.
• Statistics and a complete history of your games.
• Your best moments as an image, created on your iPhone and ready to share, with or without a photo of the moment.

Reliable, even in bright sunlight
• The game is saved after every throw: if the app closes, you pick up right where you left off.
• Large text sizes, light or dark theme, a high-contrast "Bright sunlight" mode, and the screen stays on.
• Works fully offline. In English and French.

Your privacy, respected
• No advertising, no trackers, no audience measurement tools.
• No account and no data collected: your games stay on your iPhone.
• Nothing leaves your iPhone unless you choose to share it.
• Free software under the GNU GPL v3: the source code is public.

Molkky Board is an independent app published by Yogi Studio. It is not affiliated with or endorsed by Tactic Games. Mölkky® is a registered trademark of Tactic Games Oy.

## Français (fr-FR)

**Sous-titre (30 max)** — 25 caractères
Score et règles du Mölkky

**Mots-clés (100 max)** — 93 caractères
molkky,score,compteur,quilles,finlandaises,jeu,plein,air,jardin,famille,équipe,tableau,partie

**Texte promotionnel (170 max)**
Le tableau de score de vos parties de Mölkky : l'app applique les règles, corrige les erreurs sans histoire et fait vivre chaque lancer. Sans compte ni pub, hors ligne.

**Description (4000 max)** — 3322 caractères

Molkky Board est le compteur de points de vos parties de Mölkky, le jeu de quilles finlandaises : l'app tient le tableau des scores, et tout le monde garde les yeux sur les quilles. Elle applique les règles, corrige les erreurs sans histoire et fait vivre chaque lancer.

Une saisie rapide et sans erreur
• Deux façons de saisir : toucher les quilles tombées, ou taper directement les points du lancer (0 à 12) sur le pavé rapide.
• Un aperçu avant validation (« +7 → 38 ») : rien n'est enregistré sans « Valider », donc pas de tour sauté par erreur.
• Un lancer mal saisi ? Corrigez ou supprimez n'importe quel lancer, même plusieurs tours plus tard : scores, retours à 25, éliminations et vainqueur sont recalculés.
• Le dernier lancer s'annule d'un simple tap.

Toutes les règles, appliquées pour vous
• 50 points exactement, retour à 25 en cas de dépassement, élimination après trois ratés consécutifs.
• En solo ou en équipes, avec un ordre de passage réglé par glisser-déposer et modifiable entre deux tours.
• Un joueur arrive en retard ? Ajoutez-le en cours de partie. Un autre doit partir ? Retirez-le.
• Règles avancées : objectif, dépassement, ratés, et un mode famille pour équilibrer les niveaux.
• Le tour est toujours affiché, le tableau des scores à un tap.
• Matchs en deux manches avec le départage officiel, le Mölkkout.

Quatre façons de jouer
• Classique : les règles officielles, ou vos propres variantes.
• Mort subite : dépasser 50 élimine sur-le-champ.
• Duel mölkkout : à deux, cinq quilles, quelques lancers.
• Killer : une quille et des vies chacun. Faites tomber la vôtre pour devenir tueur, puis visez celles des autres. Le dernier en vie gagne.

Pour découvrir le jeu
• Une aide intégrée avec recherche : mode d'emploi, règles en schémas animés, questions fréquentes.
• La formation de départ des quilles et la distance de lancer, d'un coup d'œil.
• Une première partie guidée en quelques bulles, sans vidéo à regarder.

Chaque lancer devient un moment
• Animations de victoire, d'élimination et du fameux « 12 ! ».
• Annonces vocales hors ligne, au choix : « Au tour de Léa, il lui faut 7 ».
• Équipes nommées, avec couleur, emblème et palmarès.
• Hall of Fame des joueurs et des équipes : victoires, victoire la plus rapide, partie parfaite, autres records et badges.
• Statistiques et historique complet de vos parties.
• Vos plus beaux moments en image, créée sur votre iPhone et prête à partager, avec ou sans photo du moment.

Fiable, même en plein soleil
• La partie est enregistrée à chaque lancer : si l'app se ferme, vous reprenez là où vous en étiez.
• Des scores lisibles avec les grandes tailles de texte, un thème clair ou sombre, un mode « Plein soleil » à fort contraste et l'écran maintenu allumé.
• Fonctionne entièrement hors ligne. En français et en anglais.

Respect de votre vie privée
• Aucune publicité, aucun traceur, aucun outil de mesure d'audience.
• Aucun compte, aucune donnée collectée : vos parties restent sur votre iPhone.
• Rien ne quitte votre iPhone, sauf ce que vous choisissez de partager.
• Logiciel libre sous licence GNU GPL v3 : le code source est public.

Molkky Board est une application indépendante, éditée par Yogi Studio. Elle n'est ni affiliée à Tactic Games ni approuvée par cette société. Mölkky® est une marque déposée de Tactic Games Oy.

## Captures d'écran

- Format : iPhone 6,3 pouces, **1206 × 2622**, RVB sans transparence (taille demandée par App Store Connect ; 1179 × 2556 aussi acceptée).
  Pas d'iPad (l'app est réservée à l'iPhone).
- Fichiers prêts : `docs/store/app-store/screenshots/{en,fr}/01…07` (jeu, Killer en sombre, fin de partie et courbe,
  tableau des scores, Hall of Fame, Plein soleil, vignette de partage). À glisser dans l'ordre, par langue.
- Produites comme celles du Play Store : écrans Compose capturés par Roborazzi au format de l'iPhone (430 × 932 dp
  à 3x, variantes `*_ios`, sans pastille de connexion), puis mis en page avec une accroche :
  ```
  ./gradlew -Proborazzi.test.record=true :feature:game:testAndroidHostTest --tests '*StoreScreenshotTest'
  python3 -I tools/store/compose_screenshots.py --app-store
  ```
  Les écrans étant ceux de Compose Multiplatform, ils sont dessinés à l'identique sur iPhone.

## Avant la première soumission (checklist)

- [x] Clé d'API App Store Connect créée et rangée (décision du porteur du projet), premier build envoyé par le
      workflow « TestFlight » et testé sur l'iPhone du porteur du projet.
- [x] Captures 6,3 pouces, 1206 × 2622 (en, fr), envoyées dans App Store Connect (2026-12-26).
- [x] Description française prête à coller.
- [x] Étiquette de confidentialité « Data Not Collected » remplie et publiée (2026-12-25).
- [x] Lien « Noter sur l'App Store » ajouté dans À propos une fois l'identifiant Apple de l'app connu
      (`PlatformUi.storeLink`).
- [x] Version 1.1.0 (build 2) soumise à la vérification d'Apple par le porteur du projet (2026-12-26). Le build 2
      n'a ni le manifeste de confidentialité ni le lien « Noter sur l'App Store » : ils viendront avec le build 3.
