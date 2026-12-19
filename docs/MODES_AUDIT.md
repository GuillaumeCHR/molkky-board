# Audit du socle pour les modes de jeu (étape 1)

Date : 2026-12-11. Version auditée : 1.0.0 (build 17).

> **État au 2026-12-11 : étape A faite** (A-1, A-2, A-3, A-4, A-5, A-7, A-8 ; cas M1–M14 de `SCORING_SPEC.md` § 19).
> Restent pour plus tard : A-6 (champ d'annonce, avec le mode « Avec annonce ») et A-9 (mode dans les statistiques,
> courbe masquée, moments partageables, avec le premier mode). Choix faits en cours de route : la version du protocole
> reste 2 (chaque invité annonce les modes qu'il connaît, les téléphones en 1.0 restent compatibles en classique) ;
> la sauvegarde ne passe en version 2 que si elle contient une partie non classique.
>
> **Étape B** : Mort subite faite le 2026-12-11, Duel mölkkout le 2026-12-12, Killer le 2026-12-19. Les trois sont à
> tester sur téléphone.

Référence : `CLAUDE.md`, section « Modes de jeu (variantes) — après la V1 ».

Objectif : vérifier que le moteur, le stockage, le protocole et l'interface peuvent accueillir les modes prévus
(Mölkkout, Mort subite, Killer, 50 zap, Avec annonce, Impair perd, Bingo des 12) **sans refonte**, et lister
les adaptations à faire avant le premier mode (étape A).

## 1. Ce qui est déjà prêt

| Élément | État | Où |
|---|---|---|
| Journal en ajout seul, rejeu complet, Undo / Correct / Delete | ✅ commun à tout mode | `core:scoring` `Replay.kt` |
| Résultat brut du lancer conservé (quilles ou points saisis), points jamais stockés | ✅ | `ThrowResult` dans `Events.kt` |
| Stratégie de règles injectable | 🟡 elle existe (`ScoringRules`), mais elle ne connaît que le score | `ScoringRules.kt` |
| Effet d'un lancer sur les adversaires | ✅ crochet `afterOpponentScored` (sert déjà à « rejoindre un score ») | `ScoringRules.kt` |
| Ratés paramétrables (limite, sanction, exemption) | ✅ `missLimit`, `MissPenalty` | `GameConfig.kt` |
| Tour courant, ajout, retrait et réordonnancement des joueurs | ✅ communs | `SetEngine.kt` |
| Mölkkout (départage à 5 quilles, solo à 3 lancers, tours supplémentaires) | ✅ moteur à part, déjà joué en fin de match | `Molkkout.kt` |
| Refus d'un téléphone d'une autre version (`JoinRejection.VERSION`) | ✅ | `core:sync` `Protocol.kt` |
| Validation des propositions partagée entre l'hôte et le futur serveur | ✅ elle s'appuie sur `replay` | `Validation.kt` |
| Records limités aux règles officielles (`isStandard`) | ✅ | `core:stats` `Summary.kt` |

## 2. Écarts à combler (étape A)

### A-1. Le mode de jeu n'est enregistré nulle part (bloquant)
- `GameConfig` ne porte pas de mode. `replay` et `start` utilisent `StandardRules` par défaut, et aucun appelant ne passe
  d'autre stratégie. Une partie Killer rejouée depuis la base serait recalculée en mode classique.
- **À faire** : ajouter à `GameConfig` un champ `mode` (identifiant et version, « classic » v1 par défaut) et résoudre la
  stratégie à partir de ce champ dans `start` et `replay`, au lieu de la passer en paramètre.
- **Piège** : tous nos décodeurs JSON ont `ignoreUnknownKeys = true`. Une version 1.0 qui lirait une partie Killer
  (restauration d'une sauvegarde, partie à côté) **ignorerait le champ en silence** et la traiterait comme une partie
  classique. Il faut un refus explicite des modes inconnus :
  - dans la partie à côté, en augmentant `PROTOCOL_VERSION`, ce qui exclut les téléphones en 1.0 ;
  - dans les sauvegardes, en refusant une partie dont le mode est inconnu (elle est comptée « écartée »).
- `GameConfig.mode` (le mode de règles Officiel / Ludique) et `isStandard` comparent la configuration entière à
  `Classic` / `ImoTournament`. Le nouveau champ ne doit pas casser cette égalité, et une partie hors mode classique
  ne doit jamais être `isStandard`.

### A-2. L'état d'une équipe ne contient que score et ratés (bloquant pour Killer et Bingo)
- `TeamState` contient `score`, `misses` et `eliminated`. Il n'y a pas de place pour des vies, une quille attribuée, le
  statut « tueur » ou une grille de 12 cases.
- **À faire** : ajouter un état propre au mode dans `TeamState`, sous la forme d'une interface scellée sérialisable,
  vide en mode classique. Le moteur le transporte sans l'interpréter.

### A-3. La stratégie ne reçoit que des points, pas le lancer brut (bloquant pour Killer, Impair perd, Annonce, Bingo)
- `scoreAfterThrow(config, team, points: Int)` : le moteur calcule `points` avant d'appeler la stratégie, et un 0
  part directement en raté sans la consulter.
- **À faire** : remplacer `ScoringRules` par une interface `GameMode` qui reçoit le `ThrowResult` complet et l'état de
  toute la manche, et qui renvoie le nouvel état. Elle doit pouvoir toucher plusieurs équipes (Killer : vies
  retirées à plusieurs adversaires ; 50 zap : plusieurs victimes). `StandardRules` en devient la première
  implémentation. Les cas de `SCORING_SPEC.md` doivent rester verts sans aucun changement (non-régression).

### A-4. Pas de condition de victoire ni de classement par mode
- `finish()` classe les équipes restantes par score. `hasWon` ne regarde que la cible.
- **À faire** : le mode fournit la condition de fin et le critère de classement (score, vies restantes, cases cochées).

### A-5. Pas d'événement de tirage au sort
- Rien dans le journal ne permet d'enregistrer un tirage : quilles attribuées en Killer, équipe qui commence un duel
  mölkkout.
- **À faire** : ajouter un `PlayEvent` `Draw` produit par l'autorité (le téléphone hôte) avec son résultat. Une correction
  ne refait jamais le tirage. La validation (`core:sync`) doit le réserver à l'organisateur.

### A-6. Pas de champ propre au mode sur un lancer
- `Throw` contient `id`, `result` et `by`. Le mode « Avec annonce » a besoin d'un champ `announce`.
- **À faire** : ajouter un champ optionnel générique sur `Throw`, null par défaut. Les anciens journaux restent lisibles.
  On peut repousser ce point au mode Annonce (P3).

### A-7. La saisie exigée n'est pas déclarée
- Le mode Rapide est toujours disponible. Killer, Annonce et Impair perd ont besoin de savoir quelles quilles sont tombées.
- **À faire** : le mode déclare la saisie qu'il exige. L'écran de jeu masque alors la bascule vers le pavé rapide et
  explique pourquoi, et le moteur refuse un `ThrowResult.Points` (nouvelle erreur `INPUT_NOT_ALLOWED`).

### A-8. L'interface dépend directement des règles standard
- `GameViewModel.kt:673` appelle `StandardRules.scoreAfterThrow` pour l'aperçu « +7 → 38 ».
- Le bandeau, le tableau des scores, la tension avant la sanction et les annonces vocales lisent `score` et `misses`
  (7 fichiers dans `feature:game`, 4 dans `feature:share`, 2 dans `feature:history`, 4 dans `core:stats`).
- **À faire** : calculer l'aperçu en simulant le lancer avec `reduce`, ce qui donne le bon résultat pour n'importe
  quel mode. L'état d'affichage générique (score, vies, badge) sera ajouté avec le premier mode qui en a besoin,
  pas avant.

### A-9. Statistiques, courbe et partage
- `scoreSeries` (la courbe) suppose qu'il y a un score : le mode déclare s'il peut l'afficher (pas en Killer).
- Victoires tous modes confondus avec un filtre par mode : `Summary` doit porter le mode de la partie.
- Les moments partageables sont propres au mode classique : chaque mode pourra déclarer les siens plus tard.

## 3. Coût estimé par mode, une fois l'étape A faite

| Mode | Ce qu'il demande en plus du socle | Coût |
|---|---|---|
| **Mort subite** | Un dépassement qui élimine (`Overshoot.Eliminate`), limite de ratés de 1 à 3 (existe déjà), tampon « Dépassé ! » | très faible |
| **Duel mölkkout** | Moteur déjà écrit ; il faut un écran de création, le tirage de l'équipe qui commence (A-5) et une grille de 5 quilles en ligne | faible |
| **50 zap** | Crochet `afterOpponentScored` (déjà là pour « rejoindre un score »), avec un retour à 0 et plusieurs victimes possibles | faible |
| **Killer** | État propre (A-2), lancer brut (A-3), tirage (A-5), classement par vies (A-4), saisie par quilles imposée (A-7), cartes et grille colorées | élevé |
| **Bingo des 12** | Grille de 12 cases (A-2), victoire à grille complète (A-4) | moyen |
| **Impair perd** | Lancer brut (A-3), tour de dispersion, plancher à 0 | moyen |
| **Avec annonce** | Champ sur le lancer (A-6), interface « J'annonce » | moyen |

Remarque : Mort subite ne touche ni l'état des équipes ni le journal. Le prendre en premier permet de valider la
mécanique du mode (identifiant stocké, refus des modes inconnus, protocole, sélecteur à la création) sur un cas simple
avant d'attaquer Killer.

## 4. Proposition

1. **Étape A** : A-1, A-2, A-3, A-4, A-5, A-7 et A-8 (aperçu), sans aucun changement visible. Toute la suite de tests
   actuelle doit rester verte, avec la couverture du moteur maintenue (100 % des lignes, ≥ 97 % des branches).
   Il faudra une nouvelle version du protocole, et une version de base Room seulement si une colonne s'ajoute (a priori
   non : le mode va dans `configJson`).
2. **Étape B**, dans l'ordre : Mort subite → Duel mölkkout → Killer. Chaque mode passe par sa fiche
   `docs/RULES_MODES.md`, sa section de `SCORING_SPEC.md`, une validation, puis le code.
3. Points à trancher avant l'étape B (spec) :
   - le nombre de lancers en duel mölkkout solo : `Molkkout.kt` en donne 3, conformément à l'IMO, déjà retenu en phase 1 ;
   - Killer : se blesser sur sa propre quille avant d'être tueur ? (Proposition : non, on devient tueur.) Une quille
     attribuée qui tombe avec d'autres arme-t-elle aussi son propriétaire ? (La spec dit oui.) ;
   - Mort subite : « le coach signale la zone de danger dès 38 points », or le coach est supprimé. Proposition : à la
     place, la tension avant la sanction quand un dépassement reste possible au prochain lancer.
