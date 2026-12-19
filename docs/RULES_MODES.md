# Molkky Board — Modes de jeu

Fiches des modes de jeu de Molkky Board (`CLAUDE.md`, « Modes de jeu (variantes) — après la V1 »). Seul le
**Mölkkout** est une règle officielle ; les autres sont des **règles maison** rédigées par nous : l'app l'indique
(« règle maison, à adapter entre vous »). Les points marqués ⚠ sont des choix à valider.

Principes communs à tous les modes (`MODES_AUDIT.md`, `SCORING_SPEC.md` § 19) :
- le mode est choisi à la création de la partie et reste fixe pendant la manche ; on peut en changer entre deux
  manches (écran de fin, « Revanche ») ;
- un lancer garde toujours son résultat brut ; tout se recalcule depuis le journal (annulation, correction et
  suppression d'un lancer, joueurs ajoutés ou retirés comme en classique, sauf mention contraire) ;
- les victoires comptent tous modes confondus, avec un filtre par mode ; les records actuels (victoire la plus
  rapide, partie parfaite…) restent propres au mode classique ;
- un téléphone qui ne connaît pas le mode ne peut pas rejoindre la partie (« Mettez Molkky Board à jour pour
  rejoindre cette partie en mode Killer »).

---

## 1. Mort subite *(règle maison)*

**En une phrase** : les règles classiques, mais dépasser 50 élimine sur-le-champ.

**Règles**
- Décompte, ordre de passage, objectif de 50 exactement : comme en classique.
- Un lancer qui ferait dépasser 50 **élimine** l'équipe au lieu de la ramener à 25.
- Ratés consécutifs avant élimination : **3** par défaut, réglable de 1 à 3.
- Fin : la première équipe à 50 exactement gagne ; si toutes les autres sont éliminées (par dépassement ou par les
  ratés), la dernière en jeu gagne.

**Options de règles**
- Réglables : nombre de ratés (1 à 3), règlement IMO (règle des 37, fautes).
- ⚠ Masquées, car sans objet ou contraires au mode : conséquence d'un dépassement, conséquence des ratés (toujours
  l'élimination), objectif (toujours 50), « rejoindre un score », mode famille (scores de départ, objectifs
  personnels, exemptions). On garde un mode lisible et comparable d'une partie à l'autre ; le mode famille reste
  disponible en classique.

**À l'écran**
- Saisie : quilles ou pavé rapide.
- Un dépassement joue l'animation d'élimination avec un tampon **« Dépassé ! »** au lieu de « Éliminé ».
- Aperçu avant « Valider » : « +9 → dépassé, éliminé ».
- Tension avant la sanction (validé le 2026-12-11, remplace le coach supprimé) : dès qu'un lancer peut faire
  dépasser 50 (39 points ou plus), la carte du joueur actif bat comme un cœur avec « Dernière ligne droite ·
  au-delà de 50 = éliminé ». Elle s'ajoute à « Dernière chance · 1 raté = éliminé » à un raté de l'élimination.

**Classement** : comme en classique ; les équipes éliminées sont classées de la dernière éliminée à la première.

---

## 2. Duel mölkkout *(règle officielle)*

**En une phrase** : un défi rapide à deux, sur cinq quilles, en quelques lancers.

**Installation** : 5 quilles seulement, **6, 4, 12, 10 et 8**, dans cet ordre, alignées l'une derrière l'autre et
espacées d'une longueur de mölkky, la première à 3,50 m de la zone de lancer. Le schéma de placement de l'app en a
une version dédiée.

**Règles** (mêmes que le Mölkkout de fin de match, `RULES.md` § 7, `SCORING_SPEC.md` § 11)
- **Deux** joueurs ou équipes exactement.
- **Tirage au sort** de l'équipe qui commence, fait par l'app au lancement et enregistré dans la partie
  (l'organisateur peut aussi choisir).
- Lancers par équipe : **3** pour un joueur seul (validé le 2026-12-11, règlement IMO), 2 chacun pour une équipe de
  deux, 1 chacun à partir de trois. Ordre alterné `A B B A A B…`.
- Une quille renversée est **relevée à sa position initiale** ; décompte habituel (quille seule = son numéro,
  plusieurs quilles = leur nombre).
- Ni objectif de 50, ni retour à 25, ni élimination par les ratés.
- L'équipe qui a le plus de points à la fin des lancers gagne. **Égalité** : chaque joueur relance une fois, dans
  la même alternance, et on recommence tant que l'égalité persiste.

**Options de règles** : aucune ; « Règles avancées » est masqué.

**Joueurs en cours de partie** : ⚠ pas d'ajout ni de retrait ni de changement d'ordre pendant un duel (il dure
quelques minutes, et le nombre de lancers dépend de la taille des équipes au départ).

**À l'écran**
- Saisie : quilles (la grille montre les 5 quilles en ligne) ou pavé rapide (0, 1 à 5 quilles, ou une seule des
  quilles 4, 6, 8, 10, 12).
- Bandeau « Lancer 2 sur 3 » à la place des ratés ; totaux des deux équipes en grand ; « Tour supplémentaire » en
  cas d'égalité.
- Pas de courbe de la partie (quelques lancers seulement) : l'écran de fin montre le détail des lancers.

**Classement propre** : meilleur total en mölkkout, à nombre de lancers égal (onglet du Hall of Fame).

---

## 3. Killer *(règle maison)*

**En une phrase** : chacun a sa quille et des vies ; faites tomber votre quille pour devenir tueur, puis visez celles
des autres.

**Participants** : 2 à 12 joueurs ou équipes ; une quille et un capital de vies par joueur ou par équipe.

**Départ**
- Chaque participant reçoit une **quille attribuée**, unique, par un **tirage au sort animé** fait par l'app et
  enregistré dans la partie ; l'organisateur peut aussi les attribuer à la main. Aucun lancer avant l'attribution.
- **3 vies** chacun (réglable de 1 à 5).
- Les quilles sont placées en formation de départ et relevées là où elles tombent, comme en classique.

**Règles**
- **Devenir tueur** : un participant devient tueur dès que **sa** quille tombe lors d'un de ses lancers, seule ou
  avec d'autres. Avant cela, faire tomber sa propre quille ne coûte rien (validé le 2026-12-11).
  ⚠ Le lancer qui arme ne tue pas encore : les quilles adverses tombées avec la sienne ne retirent rien ; le tueur
  agit à partir de son lancer suivant.
- **Tuer** : quand un tueur lance, chaque quille d'un adversaire encore en jeu qui tombe retire **une vie** à son
  propriétaire. Plusieurs quilles adverses retirent plusieurs vies, éventuellement à plusieurs adversaires.
- **Se blesser** : un tueur qui fait tomber sa propre quille perd une vie (option activée par défaut).
- **Quilles neutres** : celles qui ne sont attribuées à personne, ou à un participant éliminé ou parti, ne font
  rien.
- **Ratés** : trois lancers consécutifs sans quille tombée font perdre **une vie** (au lieu d'éliminer) ; le
  compteur repart alors à zéro.
- **Élimination** : à 0 vie. **Victoire** : le dernier en vie.
- ⚠ **Coup double fatal** : si le lanceur perd sa dernière vie (en se blessant) dans le lancer qui élimine son
  dernier adversaire, c'est **l'adversaire qui gagne** : le lanceur est éliminé le premier.
- ⚠ **Tous touchés d'un coup** : si le même lancer enlève aussi la dernière vie de plusieurs adversaires, ils sortent
  dans l'ordre de passage ; le dernier de cet ordre reste seul en vie et gagne.
- Il n'y a pas de score à 50 ; les points du lancer ne servent qu'aux statistiques.

**Options de règles** : nombre de vies (1 à 5), « Se blesser » (oui par défaut). Les options de la partie classique
sont masquées.

**Joueurs en cours de partie**
- Un joueur peut rejoindre une équipe existante (il partage sa quille et ses vies) ou partir comme en classique ; une
  équipe qui part libère sa quille, qui devient neutre.
- ⚠ Pas de **nouveau participant** en cours de partie (il n'aurait pas de quille) : il attend la manche suivante.

**À l'écran**
- Saisie : **quilles obligatoire** (le mode doit savoir lesquelles tombent) ; la bascule vers le pavé rapide est
  désactivée, avec une phrase d'explication.
- Chaque carte montre la quille attribuée, les vies restantes (petites quilles-vies) et un badge **« Tueur »**.
- Sur la grille, les quilles attribuées prennent la couleur de leur propriétaire.
- Aperçu avant « Valider » : « −1 vie Léa, −1 vie Tom », « Tueur ! », « −1 vie (blessé) ». Tant que le lanceur n'est
  pas tueur : « Pas encore tueur : aucun effet », et sa carte rappelle
  « Faites tomber la quille 7 pour devenir tueur » (retour du test).
- Animations : tirage au sort des quilles, « Tueur ! » quand un participant s'arme, une petite quille-vie qui tombe
  de la carte à chaque vie perdue, élimination habituelle à 0 vie.
- Pas de courbe de la partie (il n'y a pas de score) ; l'écran de fin montre les vies retirées par chacun.

**Corrections** : tout est recalculé. Si une correction fait qu'un participant n'était finalement pas encore tueur,
les vies qu'il a retirées ensuite sont rendues.

**Classements propres** *(pas encore faits)* : victoires en Killer ; plus grand nombre de vies retirées en une partie.
