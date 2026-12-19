# Spécification du moteur de score

> Contrat du futur module `core:scoring` (Kotlin pur). Chaque ligne d'un tableau deviendra un test
> JUnit. Les règles d'origine sont dans [`RULES.md`](RULES.md) ; les points d'interprétation
> sont marqués ⚠.

## 1. Modèle

### 1.1 Configuration (`GameConfig`)

| Champ | Type | « Classique » (défaut) | « Tournoi IMO » |
|---|---|---|---|
| `targetScore` | Int | 50 | 50 |
| `overshoot` | `ResetTo(n)` · `Stay` · `Bounce` | `ResetTo(25)` | `ResetTo(25)` |
| `missLimit` | Int ≥ 1 | 3 | 3 |
| `onMissLimit` | `Eliminate` · `ResetScore(n)` · `Nothing` | `Eliminate` | `Eliminate` |
| `rule37` | Boolean (seuil 37 → 25) | false | true |
| `faultsCountAsMiss` | Boolean | true | true |
| `endCondition` | `FirstToTarget` · `PlayForPlaces` | `FirstToTarget` | `FirstToTarget` |
| `eliminationSetScore` | `Keep` · `WinnerTargetLoserZero` | `Keep` | `WinnerTargetLoserZero` |
| `catchUpReset` | Boolean (rejoindre un score fait redescendre l'autre) | false | false |

`ResetTo(n)` ramène au score `n` ; `Stay` garde le score d'avant le lancer ; `Bounce` donne
`target − (score + points − target)`.

### 1.2 État d'une manche (`SetState`, immuable)

```
SetState(
  teams:      List<TeamState>   // ordre de passage
  turn:       TeamId?           // équipe qui doit lancer (null si terminée)
  status:     IN_PROGRESS | FINISHED
  ranking:    List<TeamId>      // rempli à la fin (1er, 2e, …)
  log:        List<Event>       // journal accepté
)
TeamState(id, players: List<PlayerId>, nextPlayerIdx, score, misses, eliminated, finishedRank?, pendingForfeit)
```

### 1.3 Événements (entrée du moteur)

```
Throw(team, player, pins: Set<Int>)      // pins vide = raté
Fault(team, player, kind)                // kind ∈ TRESPASS, DROPPED, TIMEOUT, ABSENT, WRONG_PLAYER
WrongTeam(offendingTeam, player, pins)   // ⚠ avancé : lancer d'une équipe hors de son tour
Undo                                     // retire le dernier événement saisi
Abandon                                  // la manche est abandonnée (statut ABANDONED)
Correct(index, replacement: Event)       // remplace un événement passé (organisateur)
```

### 1.4 Invariants

- **Fonction pure** : `reduce(state, event) → Result<SetState, Error>`. L'état n'est jamais modifié sur place.
- **Rejeu** : `state == fold(initial(config, teams), log)`. Undo et correction reconstruisent l'état
  en rejouant le journal (pas de « calcul inverse »).
- Les événements dérivés (lancer perdu automatiquement après `WrongTeam`) ne sont **pas** stockés
  dans le journal ; ils sont recalculés au rejeu.
- Le score d'une équipe est toujours compris entre 0 et `targetScore`.

### 1.5 Points d'un lancer

```
points(pins) = 0             si pins vide
             = la valeur     si |pins| = 1
             = |pins|        si |pins| ≥ 2
```

## 2. Notation des cas

Sauf mention contraire : configuration « Classique », 2 équipes d'un joueur, **A** (Alice) puis **B** (Bruno).
`A 30/1` = A a 30 points et 1 raté consécutif. `→ B` = B doit lancer ensuite. `✗A` = A éliminé.
`{7}` = la quille 7 seule ; `{}` = raté.

## 3. Points d'un lancer (`P`)

| ID | État | Lancer | Résultat | Note |
|---|---|---|---|---|
| P1 | A 0/0 | A `{7}` | A 7/0 → B | une quille = sa valeur |
| P2 | A 0/0 | A `{12, 4}` | A 2/0 → B | plusieurs quilles = leur nombre |
| P3 | A 0/0 | A `{3, 5}` | A 2/0 | pas 8 |
| P4 | A 0/0 | A `{1}` | A 1/0 | |
| P5 | A 0/0 | A `{1..12}` | A 12/0 | toutes les quilles |
| P6 | A 0/0 | A `{}` | A 0/1 → B | raté |
| P7 | A 10/2 | A `{2}` | A 12/0 | un lancer réussi remet le compteur à 0 |

## 4. Score cible et dépassement (`O`)

| ID | État | Lancer | Résultat | Note |
|---|---|---|---|---|
| O1 | A 45/0 | A `{5}` | A 50, **FINISHED**, classement [A, B], turn = null | exactement 50 |
| O2 | A 45/0 | A `{6}` | A **25**/0 → B | 51 > 50 |
| O3 | A 45/0 | A `{6, 7}` | A 47/0 | 2 quilles = 2 pts |
| O4 | A 40/0 | A `{12}` | A 25/0 | 52 |
| O5 | A 49/0 | A `{2, 3}` | A 25/0 | 51 |
| O6 | A 48/0 | A `{1, 2}` | A 50, FINISHED | 50 via plusieurs quilles |
| O7 | A 38/0 | A `{12}` | A 50, FINISHED | |
| O8 | A 45/**2** | A `{9}` | A 25/**0** | le dépassement n'est pas un raté |
| O9 | A 50, FINISHED | B `{3}` | Erreur `SET_FINISHED` | aucun lancer après la fin |
| O10 | A 20/0 | A `{5}` | A 25/0 | atteindre 25 normalement est sans effet particulier |

## 5. Ratés et élimination (`E`)

| ID | Équipes | État | Lancer | Résultat |
|---|---|---|---|---|
| E1 | A, B | A 30/2, B 12/0 | A `{}` | ✗A ; **FINISHED**, classement [B, A] (B gagne avec 12) |
| E2 | A, B, C | A 30/2, tour de A | A `{}` | ✗A → B ; la manche continue, l'ordre devient B, C, B, C… |
| E3 | A, B, C | ✗A, B 40/2, C 10/0 | B `{}` | ✗B ; FINISHED, classement [C, B, A] (éliminés classés du dernier au premier éliminé) |
| E4 | A, B | A 30/1 | A `{}` puis B `{4}` puis A `{}` | ✗A (2 → 3 ratés) |
| E5 | A, B | A 30/1 | A `{}`, B…, A `{1}`, B…, A `{}` | A 31/1 : les ratés doivent être consécutifs |
| E6 | équipes A=[Alice, Arthur], B=[Bruno] | A 0/0 | Alice `{}`, Bruno `{3}`, Arthur `{}`, Bruno `{3}`, Alice `{}` | ✗A : **le compteur est celui de l'équipe** |
| E7 | A, B, preset IMO | A 30/2, B 12/0 | A `{}` | ✗A ; résultat de manche : B **50**, A **0** (`WinnerTargetLoserZero`) ; les scores en direct restent 30/12 dans le journal |

## 6. Ordre de passage (`T`)

| ID | Configuration | Séquence attendue des lanceurs |
|---|---|---|
| T1 | A=[Alice, Arthur], B=[Bruno, Béa, Benoît] | Alice, Bruno, Arthur, Béa, Alice, Benoît, Arthur, Bruno, … (chaque équipe fait tourner ses propres joueurs) |
| T2 | A, B, C ; ✗B au 2e tour | …, A, C, A, C, … |
| T3 | A, B, C ; A atteint 50 (`FirstToTarget`) | fin immédiate : B et C ne lancent pas |
| T4 | Lancer saisi pour une équipe dont ce n'est pas le tour (sans `WrongTeam`) | Erreur `NOT_YOUR_TURN` **à la saisie** (v2 : contrôle d'entrée, voir § 15.2) |
| T5 | Lancer saisi par un joueur qui n'appartient pas à l'équipe | Erreur `UNKNOWN_PLAYER` **à la saisie** (v2) |
| T6 | Lancer saisi par un coéquipier qui n'est pas le lanceur attendu (hors faute `WRONG_PLAYER`) | Erreur `NOT_YOUR_TURN` **à la saisie** (v2) |

## 7. Fautes (`F`)

| ID | Config | État | Événement | Résultat |
|---|---|---|---|---|
| F1 | Classique | A 30/0 | `Fault(A, TRESPASS)` | A 30/**1** → B (mordu = raté) |
| F2 | IMO (rule37) | A 40/0 | `Fault(A, TRESPASS)` | A **25**/1 |
| F3 | IMO | A **37**/0 | `Fault(A, TRESPASS)` | A 25/1 (seuil inclus) |
| F4 | IMO | A 36/0 | `Fault(A, TRESPASS)` | A 36/1 |
| F5 | IMO | A 40/2 | `Fault(A, TRESPASS)` | A 25/3 → ✗A |
| F6 | IMO | A 40/0 | `Fault(A, DROPPED)` | A 40/1 (la règle des 37 ne s'applique pas) |
| F7 | IMO | A 40/0 | `Fault(A, TIMEOUT)` / `Fault(A, ABSENT)` | A 40/1 |
| F8 | IMO, A=[Alice, Arthur] | tour d'Alice, A 40/0 | `Fault(A, Arthur, WRONG_PLAYER)` | A 25/1 ; le prochain lanceur de A est **Arthur** (on avance comme si Alice avait lancé) |
| F9 | `faultsCountAsMiss = false` | A 30/1 | `Fault(A, TRESPASS)` | A 30/1 → B (lancer perdu, compteur inchangé) |
| F10 ⚠ | IMO | tour de A ; B 40/0 | `WrongTeam(B, {5})` | les points ne comptent pas ; B **25**/0 (règle des 37), `B.pendingForfeit = 1` ; toujours **tour de A** |
| F11 ⚠ | suite de F10 | A lance `{3}` | A +3 ; tour de B → le moteur applique automatiquement le lancer perdu : B 25/**1**, le joueur de B suivant est consommé → tour de A |
| F12 ⚠ | Classique, même cas que F10 | B 40/0 | `WrongTeam(B, {5})` | B 40/0, pendingForfeit = 1 (pas de règle des 37) |

## 8. Undo et correction (`U`)

| ID | Journal avant | Action | Résultat |
|---|---|---|---|
| U1 | …, A `{9}` (45 → 25) | Undo | A 45/x, tour de A, journal sans le dernier lancer |
| U2 | …, A `{5}` (victoire) | Undo | status IN_PROGRESS, A 45, tour de A, classement vide |
| U3 | …, A `{}` (élimination) | Undo | A n'est plus éliminé, A x/2, tour de A |
| U4 | vide | Undo | Erreur `NOTHING_TO_UNDO`, état inchangé |
| U5 | e1, e2, e3 | Undo, Undo | état = `fold(initial, [e1])` |
| U6 ⚠ | …, `WrongTeam(B…)`, A `{3}` (+ lancer perdu automatique de B) | Undo | retire A `{3}` **et** le lancer perdu dérivé ; état = juste après F10 |
| U7 | e1…e5 | `Correct(2, Throw(A, {8}))` | rejeu de e1, e2′, e3…e5 ; scores recalculés en cascade |
| U8 | e1…e5 | `Correct(3, …)` qui ferait gagner la manche dès e3 (e4, e5 deviendraient des lancers après la fin) | Erreur `CORRECTION_INVALIDATES_LOG` ; journal inchangé |
| U9 | — | pour tout journal valide L : `fold(L + e) puis Undo == fold(L)` | propriété (test paramétré / property-based) |

## 9. Variantes (`V`)

| ID | Option | État | Lancer | Résultat |
|---|---|---|---|---|
| V1 | `overshoot = ResetTo(0)` | A 45 | `{9}` | A 0 |
| V2 | `overshoot = Stay` | A 45 | `{9}` | A 45, compteur de ratés remis à 0 |
| V3 | `overshoot = Bounce` | A 45 | `{9}` | A 46 (50 − 4) |
| V4 | `onMissLimit = Nothing` | A 30/2 | `{}` | A 30/3, pas éliminé ; `{}` → 30/4 (compteur conservé pour les stats) |
| V5 | `onMissLimit = ResetScore(0)` | A 30/2 | `{}` | A **0/0**, toujours en jeu |
| V6 | `onMissLimit = ResetScore(25)` | A 40/2 | `{}` | A 25/0 |
| V7 | `targetScore = 30`, `ResetTo(15)` | A 25 | `{6}` | A 15 |
| V8 | `missLimit = 4` | A 30/3 | `{}` | ✗A |
| V9 | `endCondition = PlayForPlaces`, A, B, C | A 45 | A `{5}` | A 1er, **la manche continue** entre B et C ; A est sauté |
| V10 | suite de V9 | C 48 | C `{1, 2}` | C 2e ; il ne reste que B → FINISHED, classement [A, C, B] |
| V11 | `PlayForPlaces`, A 1er, B, C | ✗B | — | FINISHED, classement [A, C, B] |
| V12 | `catchUpReset = true` | A 20, B 30 | A `{10}` | A 30, **B 25** |
| V13 | `catchUpReset = true` | A 20, B 30 | A `{12}` | A 32, B 30 (pas d'effet sans égalité exacte) |

## 10. Match en plusieurs manches (`M`)

`MatchConfig(setsToWin = 2, firstStarter, nextStarter: Alternate | LoserStarts | DecisiveByPoints, tieBreak: Molkkout | None)`.
« Classique » : `DecisiveByPoints` + `Molkkout` ; « Tournoi IMO » : `Alternate`.

| ID | Config | Manches jouées | Résultat attendu |
|---|---|---|---|
| M1 | setsToWin 2 | A gagne, A gagne | match FINISHED, vainqueur A, pas de 3e manche |
| M2 | `DecisiveByPoints` | M1 : A 50–B 32 ; M2 : A 41–B 50 | 3e manche, **A commence** (91 > 82) |
| M3 | `DecisiveByPoints` | M1 : A 50–B 40 ; M2 : A 40–B 50 | égalité 90–90 → `MolkkoutRequired` ; le vainqueur du Mölkkout commence |
| M4 | `Alternate`, firstStarter A | — | M1 : A, M2 : B, M3 : A |
| M5 | `LoserStarts` | M1 gagnée par A | M2 : B commence |
| M6 | 3 équipes, `Alternate` | — | la première équipe tourne : A, B, C, A… ; l'ordre relatif est conservé |
| M7 | preset IMO | M1 gagnée par élimination de B (A avait 30) | points de manche enregistrés : A 50, B 0 |
| M8 | — | composition / ordre des joueurs modifiés entre deux manches | accepté. ~~Refusé pendant une manche~~ : **remplacé en v2** par les événements de joueurs (§ 15.5) |

## 11. Mölkkout (`K`)

Quilles possibles : {4, 6, 8, 10, 12}. Remises en place après chaque lancer ; aucune règle de 50 ni
d'élimination. Lancers par équipe : `T = 3` (1 joueur), `4` (2 joueurs, 2 chacun), `n` (n ≥ 3, 1 chacun).
Séquence de `2T` lancers : l'équipe du lancer *k* (k = 0…2T−1) est **A** si `⌊(k+1)/2⌋` est pair, sinon **B**.

| ID | Cas | Résultat attendu |
|---|---|---|
| K1 | équipes de 1 | `A B B A A B` |
| K2 | équipes de 2 (A1, A2 / B1, B2) | `A B B A A B B A` ; les joueurs alternent dans leur équipe |
| K3 | équipes de 3 | `A B B A A B` |
| K4 | équipes de 4 | `A B B A A B B A` |
| K5 | lancer `{12}` / `{6, 4}` / `{}` | 12 / 2 / 0 |
| K6 | lancer `{7}` | Erreur `INVALID_PIN` (la 7 n'est pas sur le terrain) |
| K7 | totaux 20–14 après tous les lancers | vainqueur A |
| K8 ⚠ | totaux 18–18 | tour supplémentaire : chaque joueur relance une fois (même alternance) ; comparaison à la fin du tour, on répète tant qu'il y a égalité |

## 12. Validation (`X`)

| ID | Entrée | Résultat |
|---|---|---|
| X1 | `Throw(A, {13})` ou `{0}` | `INVALID_PIN` |
| X2 | quilles en double (liste `[4, 4]` dans la représentation brute) | `DUPLICATE_PIN` |
| X3 | création avec moins de 2 équipes | `NOT_ENOUGH_TEAMS` |
| X4 | équipe sans joueur | `EMPTY_TEAM` |
| X5 | même joueur dans deux équipes | `PLAYER_IN_MULTIPLE_TEAMS` |
| X6 | `targetScore < 1`, `ResetTo(n)` avec n ≥ target, `missLimit < 1` | `INVALID_CONFIG` |
| X7 | tout événement sur une manche FINISHED (sauf Undo / Correct) | `SET_FINISHED` |

## 13. Statut et éligibilité aux records (`S`)

> Ajouté le 2026-10-25 avec le Hall of Fame (voir `ARCHITECTURE.md` § 10). Ces drapeaux sont dérivés
> du journal effectif : ils ne sont jamais stockés.

| ID | Journal effectif | Résultat |
|---|---|---|
| S1 | …, A atteint 50 | `FINISHED`, `corrected = false`, éligible aux records |
| S2 | …, `Abandon` | `ABANDONED`, plus aucun lancer accepté (`SET_FINISHED`), non éligible |
| S3 | …, `Correct(k, …)`, …, victoire | **v2** : `FINISHED`, correction **pendant** la partie → éligible (voir § 15.6) |
| S4 | …, lancer, `Undo`, …, victoire | `FINISHED`, `corrected = false` (un Undo n'est pas une correction) |
| S5 | `Abandon` sur une manche FINISHED | Erreur `SET_FINISHED` |
| S6 | `Abandon` puis `Undo` | la manche redevient `IN_PROGRESS` |

## 14. Précisions d'implémentation (J1, 2026-10-25)

Choix faits en codant `core:scoring`, là où la spec ci-dessus laissait une marge. Tous sont couverts par des tests.

- **Undo et Correct ciblent un identifiant** (`EventId`, UUID) plutôt qu'un index : plus sûr pour la
  synchronisation. `Undo(target)` n'est accepté que si `target` est le dernier événement du journal effectif
  (sinon `NOTHING_TO_UNDO`) ; le remplaçant d'une correction garde l'identifiant de l'événement corrigé, qu'on
  peut donc annuler ensuite.
- **Erreurs ajoutées** : `DUPLICATE_TEAM` (même équipe deux fois), `UNKNOWN_TEAM`, `INVALID_EVENT`
  (`WrongTeam` par l'équipe dont c'est le tour, ou par une équipe éliminée ou déjà classée), `UNKNOWN_EVENT`
  (correction d'un événement absent du journal effectif).
- **Classement en fin de manche** : vainqueur(s), puis les équipes encore en lice par score décroissant (à
  égalité, ordre de passage), puis les éliminées de la dernière à la première éliminée.
- **Rebond** : le score ne descend jamais sous 0.
- **Rejoindre un score** (`catchUpReset`) : l'équipe rejointe redescend à la moitié de sa cible (25 pour 50),
  seulement si elle est encore en lice et au-dessus de cette moitié (sinon ce serait un bonus).
- **Lancer perdu** (`WrongTeam`) : il suit l'option `faultsCountAsMiss` comme les autres fautes ; s'il y en a
  plusieurs, un seul est consommé par tour.
- **Surcharges par équipe** (mode handicap, préparé pour le backlog) : score de départ, cible, exemption de la
  sanction des ratés (le compteur continue). Toute surcharge rend la partie `handicap`, donc non `isStandard`.
- **Match** : l'ordre de la 1re manche est l'ordre des équipes fourni (la première commence) ;
  `DecisiveByPoints` n'a d'effet qu'à deux équipes, sinon on alterne ; un point de manche manquant compte 0.
- **Mölkkout** : deux équipes seulement. Si les tailles diffèrent, chaque équipe lance `max(T)` fois et ses
  joueurs tournent ; un tour supplémentaire compte `max(taille)` lancers par équipe.

## 15. Moteur v2 (prompt du 2026-10-25 soir, décisions validées le même jour)

Nouvelles exigences : corriger **ou supprimer** n'importe quel lancer passé, deux modes de saisie, joueurs
ajoutés, retirés ou réordonnés en cours de partie, records exclus seulement si la partie est modifiée
**après sa fin**, ordre de la manche suivante paramétrable, règles injectées sous forme de stratégie.

### 15.1 Modèle

```
Throw(id, result: ThrowResult, by: PlayerId?)      // le lanceur est déduit de la position (15.2)
ThrowResult = Pins(pins: List<Int>)                 // mode « Quilles » : alimente les stats par quille
            | Points(value: Int, kind: SCORE | SINGLE_PIN | PIN_COUNT)   // mode « Rapide » (SCORE depuis la 0.8.5)
Fault(id, kind, by: PlayerId?)                      // WRONG_PLAYER : by = le joueur fautif (obligatoire)
WrongTeam(id, team, player, result)                 // inchangé : l'équipe fautive est explicite
Delete(id, target)                                  // supprime n'importe quel événement du journal effectif
AddPlayer(id, player, team)                         // team existante : fin de sa rotation ; sinon nouvelle équipe en fin d'ordre
RemovePlayer(id, player)                            // quitte la partie ; équipe vide → « partie » (LEFT)
Reorder(id, teams: List<TeamId>, players: Map<TeamId, List<PlayerId>>)   // entre deux tours seulement
```

`TeamState` gagne `turns` (tours joués, fautes et lancers perdus compris ; `WrongTeam` ne compte pas) et
`left` (équipe partie). Les règles de score (dépassement, sanction des ratés, règle des 37, rattrapage…) sont
une **stratégie** injectée dans `reduce` ; depuis le 2026-12-11, c'est l'interface `GameMode` (§ 19), dont
`ClassicMode` implémente `GameConfig`. Les futures variantes (« Killer », mort subite…) seront d'autres modes sur le
même journal.

### 15.2 Attribution par position (`A`)

Un lancer appartient au joueur dont c'est le tour **à sa position dans le journal effectif**. Le champ `by`
n'est vérifié qu'**à la saisie** (`checkInput`) : un téléphone ne peut pas saisir pour un autre joueur que le
lanceur attendu. Au rejeu, il est ignoré.

| ID | Journal | Action | Résultat |
|---|---|---|---|
| A1 | A, B, C ; A `{5}`, A `{5}` saisi deux fois par erreur (le 2e est attribué à B), C `{3}` (attribué à A) | `Delete(2e lancer)` | B n'a rien lancé ; `{3}` est réattribué à **B** ; tour de C |
| A2 | même journal | `Correct(2e lancer, Throw({7}))` | le lancer de B vaut 7 ; rien d'autre ne change |
| A3 | tour d'Alice | `checkInput(Throw(by = Bruno))` | `NOT_YOUR_TURN` (T4–T6 deviennent des contrôles de saisie) |
| A4 | `by` absent (saisie locale) | `Throw({4})` | attribué au lanceur courant |

### 15.3 Saisie rapide (`Q`)

| ID | Lancer | Points | Note |
|---|---|---|---|
| Q1 | `Points(7, SINGLE_PIN)` | 7 | une quille seule |
| Q2 | `Points(7, PIN_COUNT)` | 7 | sept quilles |
| Q3 | `Points(0, …)` | 0 | raté |
| Q4 | `Points(1, PIN_COUNT)` | erreur `INVALID_POINTS` | une seule quille vaut sa valeur : saisir en `SINGLE_PIN` |
| Q5 | `Points(13, …)` | erreur `INVALID_POINTS` | |
| Q6 | partie mixte `Pins` / `Points` | même score | les stats par quille ne comptent que les lancers `Pins` |
| Q7 | `Points(1, SCORE)`, `Points(7, SCORE)`, `Points(12, SCORE)` | 1, 7, 12 | saisie directe : le joueur a compté ses points lui-même |
| Q8 | `Points(13, SCORE)`, `Points(-1, SCORE)` | erreur `INVALID_POINTS` | |
| Q9 | 45 puis `Points(9, SCORE)` ; trois `Points(0, …)` de suite | retour à 25 ; 3 ratés, élimination | dépassement et ratés inchangés par la saisie directe |

**Saisie directe (0.8.5).** L'écran ne demande plus « quille seule / nombre de quilles » : le pavé enregistre
`Points(n, SCORE)` (et 0 = raté, enregistré comme `Pins([])`). Un `SCORE` de 12 déclenche le « 12 ! » de la quille
seule, jamais le « Strike ! » (on ne sait pas comment le 12 a été obtenu). Les anciens `SINGLE_PIN` / `PIN_COUNT`
restent lus, rejoués et affichés tels quels ; corrigés, ils deviennent des `SCORE`. Le protocole de la partie à côté
passe en version 2 : un téléphone resté en version 1 est refusé avec « version incompatible ».

### 15.4 Suppression (`D`)

| ID | Journal | Action | Résultat |
|---|---|---|---|
| D1 | A `{9}` (45 → 25), … | `Delete(ce lancer)` | A reste à 45 ; tout est recalculé ; le retour à 25 disparaît |
| D2 | … 3e raté consécutif de A (élimination) … | `Delete(un des ratés)` | A n'est plus éliminé ; la suite est rejouée |
| D3 | … lancer gagnant de A … | `Delete(lancer gagnant)` | statut `IN_PROGRESS`, la partie reprend (l'écran de fin se referme) |
| D4 | … | `Delete(lancer)` qui ferait gagner une autre équipe plus tôt, la suite devenant postérieure à la fin | erreur `CORRECTION_INVALIDATES_LOG`, journal inchangé |
| D5 | — | `Delete(inconnu)` | erreur `UNKNOWN_EVENT` |

### 15.5 Joueurs en cours de partie (`L`)

Un **tour** est terminé quand toutes les équipes en lice ont le même nombre de `turns`.

| ID | État | Action | Résultat |
|---|---|---|---|
| L1 | A, B ; tour 3 en cours | `AddPlayer(Chloé, C)` (nouvelle équipe) | C démarre à 0 (ou au score de départ du mode famille), **en fin d'ordre** ; ses `turns` valent le minimum des équipes en lice : elle lance à la fin du tour en cours |
| L2 | A = [Alice, Arthur] | `AddPlayer(Anna, A)` | Anna s'ajoute **à la fin de la rotation** de A |
| L3 | A, B, C ; tour de B | `RemovePlayer(Bruno)` (seul dans B) | B est **partie** (`left`), retirée du tour ; le tour passe à C ; classée **dernière, « partie »** |
| L4 | A, B | `RemovePlayer(Bruno)` | il ne reste que A : **A gagne** ; classement [A, B] |
| L5 | A = [Alice, Arthur], prochain lanceur Arthur | `RemovePlayer(Arthur)` | la rotation de A continue avec Alice |
| L6 | fin d'un tour (tous à égalité de `turns`) | `Reorder([C, A, B], …)` | accepté ; C lance, puis A, puis B ; dans chaque équipe, le premier de la nouvelle liste lance ensuite |
| L7 | en plein tour | `Reorder(…)` | erreur `NOT_BETWEEN_ROUNDS` |
| L8 | — | `Reorder` qui n'est pas une permutation des équipes en lice (ou des joueurs d'une équipe) | erreur `INVALID_EVENT` |
| L9 | — | `AddPlayer` d'un joueur déjà présent | erreur `PLAYER_IN_MULTIPLE_TEAMS` |

Classement final : vainqueur(s), équipes en lice par score, éliminées (de la dernière à la première), puis
équipes **parties** (de la dernière à la première partie).

### 15.6 Records : modification après la fin (`R`, remplace S3)

`modifiedAfterFinish` est vrai dès qu'un `Correct` ou un `Delete` est accepté **alors que la manche était
terminée**, ou qu'un `Undo` est accepté sur une manche terminée **sauf** l'annulation immédiate du lancer
gagnant (l'`Undo` qui suit directement, dans le journal brut, l'événement qui a terminé la manche).
Éligible aux records = `FINISHED` ∧ ¬`ABANDONED` ∧ ¬`modifiedAfterFinish`.

| ID | Journal | Résultat |
|---|---|---|
| R1 | …, `Correct(k)` pendant la partie, …, victoire | éligible (`hasCorrections = true`, affiché « corrigée en cours de partie ») |
| R2 | …, victoire, `Undo` immédiat, …, victoire | éligible |
| R3 | …, victoire, `Correct(k)` (la manche reste gagnée) | **non éligible** |
| R4 | …, victoire, `Delete(lancer gagnant)`, …, nouvelle victoire | non éligible |
| R5 | …, victoire, `Abandon` | refusé (`SET_FINISHED`) |

### 15.7 Ordre de la manche suivante (`N`)

`NextStarter` : `Same` (ordre identique), `Rotate` (la 1re équipe passe en dernier ; ex-`Alternate`),
`LoserFirst` (le dernier du classement commence, ordre relatif conservé), `WinnerLast` (le vainqueur joue en
dernier, ordre relatif conservé), `DecisiveByPoints` (inchangé).

| ID | Manche précédente (ordre A, B, C ; classement) | Option | Ordre suivant |
|---|---|---|---|
| N1 | [B, C, A] | `Same` | A, B, C |
| N2 | [B, C, A] | `Rotate` | B, C, A |
| N3 | [B, C, A] | `LoserFirst` | A, B, C (A est dernier) |
| N4 | [B, C, A] | `WinnerLast` | C, A, B |
| N5 | 2 équipes, A gagne | `WinnerLast` | B, A |

## 16. Tour courant (`W`, spécification du 2026-10-26)

Définition : `RULES.md` § 6.1. Le numéro du tour est **dérivé** : il n'est ni saisi ni stocké dans le journal,
et sort du rejeu comme le reste de l'état.

```
SetState.round: Int            // tour en cours, à partir de 1
LogEntry.round: Int            // tour pendant lequel l'événement a eu lieu (déroulé groupé par tour)

après chaque événement accepté :
  si la manche est encore IN_PROGRESS : round = 1 + min(turns des équipes en lice)
  sinon (l'événement a terminé la manche) : round inchangé (= tour de l'événement décisif)
LogEntry.round = SetState.round juste avant l'événement
```

`turns` compte déjà les lancers, fautes et lancers perdus, mais pas `WrongTeam` (§ 15.1). Une équipe en lice
n'est ni éliminée, ni classée (« jouer les places »), ni partie. Conséquence : `betweenRounds` ⇔ toutes les
équipes en lice ont `turns = round − 1` (personne n'a encore lancé dans le tour).

Notation : `A✓` = A a lancé dans le tour en cours. Ordre A, B, C, préréglage Classique, sauf mention.

| ID | État | Événement | Résultat |
|---|---|---|---|
| W1 | début de manche | — | `round = 1`, tour de A |
| W2 | tour 1, A✓ B✓ | C lance | `round = 2`, tour de A |
| W3 | tour 3, A✓ ; B à 2 ratés | B rate (✗B) | `round = 3`, tour de C ; après C, `round = 4` avec A et C seulement |
| W4 | tour 3, A✓ B✓ ; C à 2 ratés | C rate (✗C) | `round = 4` tout de suite, tour de A |
| W5 | tour 2, A✓ | `Fault(B, TRESPASS)` | le lancer de B est consommé ; tour de C, `round = 2` |
| W6 | tour 2, A✓ | `WrongTeam(C, {4})` | `round = 2`, toujours tour de B ; le lancer perdu de C sera consommé à son passage, dans ce tour |
| W7 | tour 3, A✓ | `AddPlayer(Dana, D)` (nouvelle équipe) | D a `turns = 2` : `round = 3`, D lance après C ; puis `round = 4` |
| W8 | tour 3 terminé (`round = 4`, personne n'a lancé) | `AddPlayer(Dana, D)` | D a `turns = 3` : `round = 4`, D lance en dernier dans ce tour |
| W9 | A = [Alice, Arthur], tour 2, A✓ | `AddPlayer(Anna, A)` | `round` inchangé (2) |
| W10 | tour 2, A✓ B✓, tour de C | `RemovePlayer(C…)` (C part) | `round = 3`, tour de A |
| W11 | tour 2, A✓ | `RemovePlayer(A…)` | `round = 2` ; le tour se termine après B et C |
| W12 | 3 lancers t1 (A), t2 (B), t3 (C) : `round = 2` | `Delete(t3)` | `round = 1`, tour de C (on revient au tour précédent) |
| W13 | tour 3 : ✗B, puis C lance ; tour 4, A✓ | `Correct(3e raté de B → {5})` | B n'est plus éliminé ; par position, le lancer suivant reste celui de C, puis A au tour 4 : `round = 4`, tour de **B** |
| W14 | C éliminé au tour 3 (son 3e raté) ; A et B ont lancé au tour 4 : `round = 5`, tour de A | `Correct(3e raté de C → {5})` | C revient avec 3 tours joués : `round = 4`, tour de C (on revient au tour 4) |
| W15 | tour 6, A à 45 | A `{5}` (victoire) | `FINISHED`, `round = 6` (« victoire au tour 6 ») |
| W16 | 2 équipes, ordre B, A ; tour 3 ; B à 2 ratés | B rate (✗B, A gagne) | `FINISHED`, `round = 3` |
| W17 | 2 équipes, tour 2 terminé : `round = 3`, personne n'a lancé | `RemovePlayer(B…)` (A gagne) | `FINISHED`, `round = 3` (valeur d'avant l'événement) |
| W18 | `PlayForPlaces`, tour 5, A atteint 50 (1re place) | — | A n'est plus en lice : le tour 5 se termine après B et C, puis `round = 6` sans A |
| W19 | tour 4 | `Abandon` | `ABANDONED`, `round = 4` |
| W20 | `Reorder` | — | accepté seulement si `betweenRounds` (L6, L7) ; ne change pas `round` |
| W21 | déroulé de W2 puis A lance | `describe` | entrées A, B, C : `round = 1` ; entrée A suivante : `round = 2` |
| W22 | Mölkkout | — | sans effet sur `round` de la manche ; le Mölkkout garde son compteur (`MolkkoutState.round`, affiché « Mölkkout — tour N+1 ») |
| W23 | journal quelconque | rejeu | `round` est le même après `replay` qu'après une suite de `reduce` (propriété testée) |

Choix à valider (⚠) :
1. **Fin de manche** : `round` est le tour de l'événement décisif, même si cet événement est un départ
   survenu entre deux tours (W17 : on affiche le tour qui allait commencer).
2. **Ajout en retard** : la nouvelle équipe rejoint le tour en cours (W7) plutôt que d'attendre le suivant.
3. **Mölkkout** : décompte séparé, la manche reste figée à son dernier tour (W22).

## 17. Modes Officiel et Ludique (`G`, décision du 2026-10-26)

Définition : `RULES.md` § 8.1. Le mode n'est **pas stocké** : il se déduit de `GameConfig`, ce qui évite
toute incohérence entre le mode affiché et les règles appliquées.

```
GameConfig.Classic        // Officiel (par défaut)
GameConfig.ImoTournament  // Officiel + « Règlement de tournoi IMO »
GameConfig.Playful        // Ludique par défaut : Classic + onMissLimit = Nothing + faultsCountAsMiss = false

GameConfig.mode = OFFICIAL  si config ∈ { Classic, ImoTournament } (surcharges par équipe comprises : aucune)
                = PLAYFUL   sinon
GameConfig.isStandard ⇔ mode == OFFICIAL      // records « purs » (remplace « cible 50 et retour à 25 »)
```

| ID | Configuration | `mode` | `isStandard` |
|---|---|---|---|
| G1 | `Classic` | OFFICIAL | oui |
| G2 | `ImoTournament` | OFFICIAL | oui |
| G3 | `Playful` | PLAYFUL | non |
| G4 | `Classic` + `onMissLimit = Nothing` | PLAYFUL | non (était « standard » avant le § 17) |
| G5 | `Classic` + surcharge d'une équipe (mode famille) | PLAYFUL | non |
| G6 | `Classic` + `targetScore = 40` | PLAYFUL | non |
| G7 | `Classic` + `rule37 = true` seul (sans le 50/0) | PLAYFUL | non : l'IMO est un tout |
| G8 | `Playful` dont on désactive toutes les exceptions | OFFICIAL | oui |

| ID | Configuration et état | Événement | Résultat |
|---|---|---|---|
| G9 | `Playful`, A à 2 ratés | A rate | A 3 ratés, **pas** éliminée, `misses = 3` (le compteur continue pour les stats) |
| G10 | `Playful`, A 30/0 | `Fault(A, TRESPASS)` | A 30/**0**, lancer perdu (F9) |


## 18. Série de scores par tour (`S`, courbe de la partie, spécification du 2026-11-02)

`scoreSeries(config, lineup, effectiveLog)` rejoue le journal effectif et relève le score de l'équipe concernée après
chaque passage (lancer, faute, lancer de la mauvaise équipe). Rien n'est stocké : une correction ou une suppression
redessine la courbe, et tous les téléphones d'une partie à côté obtiennent la même série. Elle alimente la courbe de
l'écran de fin (un point par tour : le score à la fin du tour, avec la marque la plus forte du tour) et la « course
vers 50 » du mini-reel (les passages dans l'ordre du journal).

- Départ : tour 0, au score de départ (mode famille compris). Une équipe ajoutée en cours de manche part de son score
  de départ à la fin du tour précédant son arrivée ; une équipe qui part s'arrête au tour de son départ (`LEFT`).
- Marques : `RESET` (le score retombe : retour à 25, à 0 ou à la moitié), `ELIMINATED`, `WIN` ; une victoire acquise
  par l'élimination des autres est marquée sur le dernier point du vainqueur.
- Axe : de 0 à la plus haute cible de la partie (mode famille compris).
- Moment fort (zoom de l'animation) : une remontée si le vainqueur a été mené d'au moins 15 points (tour du plus
  grand retard), sinon la plus forte chute, sinon la première élimination ; jamais le point gagnant.

| # | Cas | Attendu |
|---|---|---|
| S1 | A : 12, 12, 12, 12, 2 contre des 1 | A : 0, 12, 24, 36, 48, 50 aux tours 0 à 5, victoire marquée ; passages A, B, A, B… ; pas de moment fort |
| S2 | A : 12, 12, 12, 9 puis 9 | tour 5 : 25, marqué `RESET` ; moment fort (A, tour 5, chute) |
| S3 | trois ratés de C (trois équipes) | C : quatre points à 0, le dernier `ELIMINATED` ; moment fort (C, tour 3) |
| S4 | B éliminé par trois ratés | `ELIMINATED` sur B, `WIN` sur le dernier point de A |
| S5 | D ajouté après le tour 1, marque 7 au tour 2 | D : (tour 1, 0), (tour 2, 7) |
| S6 | C retiré pendant le tour 2 | dernier point de C : (tour 2, 6, `LEFT`) |
| S7 | correction du premier lancer de S1 (12 → 3) | A : 0, 3, 15, 27, 39, 41 ; plus de vainqueur |
| S8 | B mène 36 à 3 au tour 3, A gagne ensuite | moment fort : remontée (A, tour 3) |
| S9 | mode famille : B part de 20, cible 40 | B : 20, 25 ; axe jusqu'à 50 |
| S10 | aucune saisie | un point de départ par équipe, 0 tour, aucun passage |

## 19. Socle des modes de jeu (`M`, étape A du 2026-12-11, `MODES_AUDIT.md`)

Le mode de jeu est une **stratégie** `GameMode` résolue à partir de `GameConfig.gameMode` (identifiant et version de
ses règles ; `classic` v1 par défaut). Le moteur garde ce qui est commun à tous les modes : journal, Undo / Correct /
Delete, ordre de passage et tour courant, joueurs ajoutés, retirés ou réordonnés, fautes et lancers perdus, fin de
manche et classement. Le mode décide :

- de l'effet d'un lancer régulier, à partir du **résultat brut** (`ThrowResult`), sur **toutes** les équipes ;
- de l'effet d'un raté et d'une faute ;
- de la condition de victoire et du critère de classement des équipes restantes ;
- de la saisie exigée (`ANY` ou `PINS`) ;
- de l'état propre à chaque équipe (`TeamState.modeState` : vies, quille attribuée…), recalculé au rejeu ;
- de l'effet d'un tirage au sort (`Draw`, journalisé par l'autorité avec son résultat).

Après le lancer, le moteur enregistre les nouvelles éliminations (le lanceur d'abord, puis dans l'ordre de passage),
puis la victoire du lanceur, ou la fin de manche s'il ne reste qu'une équipe en lice. Le mode classique se comporte
exactement comme avant : tous les cas des §§ 1 à 18 sont inchangés.

| # | Cas | Attendu |
|---|---|---|
| M1 | configuration par défaut | mode `classic` v1, seul mode connu |
| M2 | partie classique écrite en JSON | le champ `gameMode` n'apparaît pas : fichier identique à la 1.0 |
| M3 | mode inconnu, ou `classic` en version 2 | `start` et `replay` refusent (`UNKNOWN_MODE`) ; jamais joué en classique |
| M4 | le mode refuse la configuration | `INVALID_CONFIG` |
| M5 | `Draw` en mode classique | refusé (`INVALID_EVENT`), ignoré au rejeu |
| M6 | `Draw` en JSON | aller-retour exact (`pins`, `starter`) |
| M7 | tirage « B commence », puis correction d'un lancer | le tirage est rejoué tel quel, jamais refait |
| M8 | mode `PINS`, lancer saisi au pavé (ou faute de mauvaise équipe au pavé) | `INPUT_NOT_ALLOWED` |
| M9 | état initial du mode | posé au départ et pour une équipe ajoutée en cours de manche ; nul en classique |
| M10 | un lancer qui touche deux adversaires | les deux sont modifiés ; une seule élimination enregistrée |
| M11 | raté éliminant l'avant-dernière équipe | la dernière gagne |
| M12 | A, B, C éliminés d'un même lancer de A | ordre d'élimination A, B, C ; classement D, C, B, A |
| M13 | critère de classement du mode (score croissant) | appliqué aux équipes restantes à la fin de la manche |
| M14 | mode classique | victoire, dépassement, raté et élimination inchangés |

Hors moteur : une sauvegarde qui ne contient que des parties classiques garde la version 1 (lisible par la 1.0),
sinon elle passe en version 2, que la 1.0 refuse ; une partie d'un mode inconnu est écartée à la restauration.
En partie à côté, chaque invité annonce les modes qu'il connaît (`JoinRequest.modes`, classique seul en 1.0) ;
l'hôte refuse un téléphone qui ne connaît pas le mode de la partie (`JOIN_REJECTED`, motif « version », avec le
mode). Un tirage au sort n'est proposé que par l'organisateur.


## 20. Mort subite (`D`, mode `sudden-death` v1, `RULES_MODES.md` § 1)

Mode classique dont le dépassement élimine. Configuration acceptée : celle des règles officielles (avec ou sans
règlement IMO), `missLimit` de 1 à 3 ; refusée (`INVALID_CONFIG`) avec une autre cible, une autre sanction des ratés,
« rejoindre un score » ou des surcharges du mode famille. `config.overshoot` est ignoré.

| # | Cas | Attendu |
|---|---|---|
| D1 | A à 45 lance 5 | 50, A gagne |
| D2 | A à 45 lance 9 (3 équipes) | A éliminée, score inchangé (45), ratés inchangés ; tour de B |
| D3 | A à 45 lance 9 (2 équipes) | A éliminée, B gagne ; classement B, A |
| D4 | `missLimit` 1 : A rate | A éliminée |
| D5 | `missLimit` 4, ou cible 40, ou mode famille | `INVALID_CONFIG` |
| D6 | correction du lancer de D2 (9 → 5) | A gagne ; l'élimination disparaît |
| D7 | règle des 37 (IMO) : A à 40 fait un mordu | 25, comme en classique |
| D8 | B éliminé par dépassement, puis A éliminée par trois ratés (3 équipes) | C gagne ; classement C, A, B |
| D9 | records | une partie en Mort subite n'est jamais « standard » (hors records classiques) |

## 21. Duel mölkkout (`U`, mode `molkkout` v1, `RULES_MODES.md` § 2)

Le duel se joue sur le journal de manche ordinaire (annulation, correction, partie à côté et historique comme pour
toute partie), avec deux ajouts au socle : le mode choisit l'équipe qui lance ensuite (ordre `A B B A…`, au lieu de
l'alternance simple) et les quilles autorisées ({4, 6, 8, 10, 12}). ⚠ Choix technique : le Mölkkout de fin de match
garde son moteur et sa table actuels (§ 11) ; il pourra passer sur ce mode plus tard.

Configuration : exactement 2 équipes, règles officielles sans option (`INVALID_CONFIG` sinon). État par équipe : total et lancers faits.
Le premier événement doit être un tirage `Draw(Starter)` ; un lancer avant le tirage est refusé (`INVALID_EVENT`).

| # | Cas | Attendu |
|---|---|---|
| U1 | 3 équipes | `INVALID_CONFIG` |
| U2 | lancer avant le tirage, ou second tirage | `INVALID_EVENT` |
| U3 | tirage « B commence », équipes d'un joueur | ordre `B A A B B A` |
| U4 | équipes de 2 (A1, A2 / B1, B2), A commence | `A B B A A B B A`, joueurs alternés dans chaque équipe |
| U5 | lancer `{12}` / `{6, 4}` / `{}` | 12 / 2 / 0 ; un 0 ne compte pas comme raté, aucune élimination |
| U6 | lancer `{7}` ; pavé rapide 7 ; pavé rapide « 3 » | `INVALID_PIN` ; `INVALID_POINTS` ; accepté (3 quilles) ⚠ le pavé ne distingue pas 4 = « la quille 4 » de 4 = « quatre quilles » : la valeur saisie est les points, ce qui suffit |
| U7 | totaux 20–14 après les 6 lancers | A gagne ; classement A, B |
| U8 | totaux 18–18 | tour supplémentaire (1 lancer par joueur, même alternance), comparé à la fin du tour, répété tant que l'égalité dure |
| U9 | correction d'un lancer qui supprime l'égalité de U8, avant tout lancer supplémentaire | le vainqueur est désigné à la fin des lancers réglementaires ; si un lancer du tour supplémentaire est déjà joué, la correction est refusée (`CORRECTION_INVALIDATES_LOG`, comme § 8 U8) : on supprime d'abord ce lancer |
| U10 | `AddPlayer`, `RemovePlayer`, `Reorder`, `WrongTeam` | `INVALID_EVENT` |
| U11 | fautes (mordu…) | lancer perdu à 0 point, sans autre effet ; une faute sur le dernier lancer décide aussi du duel |

## 22. Killer (`Z`, mode `killer` v1, `RULES_MODES.md` § 3)

Options propres : vies (1 à 5, 3 par défaut), « se blesser » (oui par défaut). Saisie `PINS` obligatoire.
État par équipe : quille attribuée, vies, tueur ou non. Le premier événement doit être un tirage `Draw(Pins)` qui
attribue une quille distincte (1 à 12) à chaque équipe.

| # | Cas | Attendu |
|---|---|---|
| Z1 | 13 équipes ; tirage incomplet ou avec deux fois la même quille | `INVALID_CONFIG` ; `INVALID_EVENT` |
| Z2 | lancer avant le tirage | `INVALID_EVENT` |
| Z3 | A (quille 5) fait tomber {5} | A devient tueur, ne perd rien |
| Z4 | A, non tueur, fait tomber {5, 7} où 7 est à B | A devient tueur, B ne perd rien (le lancer qui arme ne tue pas) |
| Z5 | A tueur fait tomber {7, 9} (B a 7, C a 9) | B et C perdent une vie chacun |
| Z6 | A tueur fait tomber {5, 7} | A perd une vie (blessé), B une vie ; option « se blesser » désactivée : seul B |
| Z7 | A tueur fait tomber {3} (quille de personne) | rien ; le lancer n'est pas un raté |
| Z8 | trois ratés de A (3 vies) | A à 2 vies, ratés remis à 0 |
| Z9 | B à 1 vie touché par A tueur (3 équipes) | B éliminé ; sa quille devient neutre |
| Z10 | dernier adversaire éliminé | A gagne ; classement par élimination inverse |
| Z11 | A tueur à 1 vie fait tomber {5, 7}, B à 1 vie | A éliminé d'abord : B, seul encore en vie, garde sa dernière vie et gagne (coup double fatal) |
| Z12 | correction du lancer qui avait armé A (Z3 : {5} → {6}) | A n'est plus tueur ; les vies retirées ensuite par A sont rendues |
| Z13 | nouveau participant (`AddPlayer` d'une nouvelle équipe) | `INVALID_EVENT` ; un joueur rejoint une équipe existante sans problème |
| Z14 | équipe partie | sa quille devient neutre ; si un seul participant reste, il gagne |
| Z15 | classement final des participants restants | par vies restantes décroissantes |
| Z16 | lancer saisi au pavé rapide | `INPUT_NOT_ALLOWED` |
| Z17 | A tueur à 1 vie fait tomber sa quille et celles de tous les adversaires restants, tous à 1 vie | A éliminé, puis les adversaires dans l'ordre de passage ; le dernier de cet ordre reste seul en vie et gagne ⚠ |

Les vies restantes sont le **score** de l'équipe (`TeamState.score`) : classement, bandeau, historique et notification
les montrent sans cas particulier. Aucun tour de score n'est tracé (pas de courbe).
