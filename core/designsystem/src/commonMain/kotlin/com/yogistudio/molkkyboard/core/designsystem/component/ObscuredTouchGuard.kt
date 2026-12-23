package com.yogistudio.molkkyboard.core.designsystem.component

import androidx.compose.runtime.Composable

/**
 * Protection contre le tapjacking (MASVS-PLATFORM) : tant que ce composable est affiché, la fenêtre ignore les touchers
 * reçus alors qu'une autre app la recouvre (`filterTouchesWhenObscured`). À placer sur les actions sensibles :
 * accepter un téléphone dans la partie, supprimer toutes les données. Dans une boîte de dialogue, il protège la
 * fenêtre de la boîte elle-même. Sans effet sur une plateforme où une autre app ne peut pas recouvrir la fenêtre.
 */
@Composable
expect fun ObscuredTouchGuard()
