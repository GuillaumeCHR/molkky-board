# Plan de test — Duel mölkkout (téléphone)

Version de debug de la branche `feature/modes-de-jeu`. Cocher une réponse par question.

1. Création : avec trois joueurs et « Duel mölkkout », le lancement est bloqué avec « Le duel se joue à deux… ». ☐ Oui ☐ Non
2. Avec deux joueurs (ou deux équipes), le duel se lance ; « Règles » n'affiche que le texte du Mölkkout, sans format de match. ☐ Oui ☐ Non
3. Écran de jeu : la carte « Qui commence ? » remplace les quilles ; « Raté » et « Valider » sont inactifs. ☐ Oui ☐ Non
4. « 🎲 Tirer au sort » : l'étiquette « X commence ! » apparaît dans sa couleur, puis la grille des 5 quilles (6, 4, 12, 10, 8). ☐ Oui ☐ Non
5. Choisir une équipe à la main fonctionne aussi. ☐ Oui ☐ Non
6. L'ordre suit A B B A A B ; la carte affiche « Lancer N sur 3 ». ☐ Oui ☐ Non
7. Pavé rapide : 7, 9 et 11 sont estompés et inactifs. ☐ Oui ☐ Non
8. Égalité après la série : « Tour supplémentaire · lancer 1 sur 1 », jusqu'au départage. ☐ Oui ☐ Non
9. Fin : animation de victoire avec le total du vainqueur, « Victoire 20 à 14 », pas de courbe. ☐ Oui ☐ Non
10. Déroulé : la ligne « Tirage au sort · X commence » apparaît ; corriger un lancer recalcule le vainqueur. ☐ Oui ☐ Non
11. Le menu ne propose pas « Gérer les joueurs » ; le bouton Quilles montre les 5 quilles alignées. ☐ Oui ☐ Non
12. Partie à côté : l'invité voit « L'organisateur tire au sort… » puis le même résultat que l'hôte. ☐ Oui ☐ Non
13. Revanche : nouveau tirage proposé. ☐ Oui ☐ Non
14. Historique : badge « Duel mölkkout » ; Hall of Fame : la victoire compte, aucun record. ☐ Oui ☐ Non
