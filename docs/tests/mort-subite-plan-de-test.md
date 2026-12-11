# Plan de test sur téléphone — Mort subite (branche `feature/modes-de-jeu`, 2026-12-11)

Premier mode de jeu (`docs/RULES_MODES.md` § 1). Une session courte : deux parties de Mort subite, puis un
contrôle rapide que le mode Classique n'a pas bougé.

**Comment répondre** : fais les étapes, note une lettre par question. En revenant dans Claude Code, dis
« retour du test » : je te poserai les questions une à une, avec « Pas testé » et un commentaire libre.
Durée estimée : 15 à 20 min. 10 questions.

---

## 0. Préparation
- Installe la version de debug : `! adb install -r app/build/outputs/apk/debug/app-debug.apk`.
- C'est une version de développement (`.debug`) : elle s'installe à côté de la 1.0 du Play Store, sans y toucher.

## 1. Création de partie
Étapes : Nouvelle partie, 2 ou 3 joueurs, section « Mode de jeu » › Mort subite.
- **Q1** Section « Mode de jeu » (cartes Classique / Mort subite, mention « Règle maison ») :
  A. Claire · B. Mal placée (où la voudrais-tu ?) · C. Textes à revoir · D. Pas testé
- **Q2** Les règles n'offrent plus que « Ratés de suite avant élimination » (1, 2, 3) et le règlement IMO :
  A. Suffisant · B. Il manque un réglage (lequel ?) · C. Pas testé

## 2. En jeu
Étapes : choisis 2 ratés, lance la partie ; amène un joueur vers 40-45 (saisie rapide, c'est plus vite).
- **Q3** Titre « Mort subite » en haut de l'écran de jeu :
  A. Utile · B. Je préfère « Partie » · C. Pas testé
- **Q4** Tension dès qu'un lancer peut faire dépasser 50 (carte qui bat, bandeau « Dernière ligne droite ·
  au-delà de 50 = éliminé ») :
  A. Bon moment · B. Trop tôt (dès 39) · C. Trop insistant · D. Pas testé
- **Q5** Aperçu « +9 · dépassé, éliminé ! » avant de valider un lancer qui dépasse :
  A. Clair · B. Pas assez visible · C. Pas testé
- **Q6** Dépassement validé : tampon « Dépassé ! » (sans les points de ratés), puis « Pourquoi ? » :
  A. Bien · B. Je préfère le tampon « Éliminé » · C. Texte de « Pourquoi ? » à revoir · D. Pas testé
- **Q7** Annuler ce lancer (bouton ↶) : le tampon se décolle, le joueur revient en jeu à son score :
  A. Oui · B. Non (que se passe-t-il ?) · C. Pas testé
- **Q8** Deux ratés de suite éliminent bien (réglage de l'étape 2), avec le tampon « Éliminé » habituel :
  A. Oui · B. Non · C. Pas testé

## 3. Fin de partie et ailleurs
- **Q9** Quand le dernier joueur restant gagne sans atteindre 50, l'écran de fin affiche « Dernier en jeu · tour N »
  (et plus « 50 en N lancers », un défaut qui existait aussi en Classique) ; la courbe montre la croix
  d'élimination :
  A. Correct · B. Incorrect · C. Pas testé
- **Q10** Historique : badge « Mort subite » sur la partie ; Règles du jeu › « Modes de jeu » › fiche Mort subite ;
  une partie Classique se joue comme avant (retour à 25) :
  A. Tout est bon · B. Un point ne va pas (lequel ?) · C. Pas testé
