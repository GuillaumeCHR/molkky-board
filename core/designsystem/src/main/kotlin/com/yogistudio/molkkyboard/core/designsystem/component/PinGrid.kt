package com.yogistudio.molkkyboard.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.theme.MBMotion

/** Formation de départ officielle, vue du lanceur (rangée du fond en haut). */
val PIN_FORMATION: List<List<Int>> = listOf(listOf(7, 9, 8), listOf(5, 11, 12, 6), listOf(3, 10, 4), listOf(1, 2))

/** Les cinq quilles du Mölkkout, alignées et vues du lanceur : 6, 4, 12, 10, 8 (montrées côte à côte). */
val MOLKKOUT_FORMATION: List<List<Int>> = listOf(listOf(6, 4, 12, 10, 8))

/** Hauteur d'une quille par rapport à sa largeur, et décalage vertical entre deux rangées (en hauteur de quille). */
private const val PIN_RATIO = 1.3f
private const val ROW_STEP = 0.62f
private const val COLUMN_STEP = 1.08f
private val MIN_PIN = 44.dp
private val MAX_PIN = 92.dp

/**
 * Les 12 quilles dans la formation officielle. La taille des quilles s'adapte à la place disponible (largeur et
 * hauteur) : la grille tient toujours sans défilement, avec des cibles tactiles aussi grandes que possible.
 *
 * @param highlighted quilles mises en avant.
 * @param visible quilles affichées (`null` : toutes) ; les autres gardent leur place, invisibles (placement pas à pas).
 * @param pinModifier modificateur propre à chaque quille (description TalkBack de sa position, par exemple).
 * @param formation quilles par rangée, du fond vers le lanceur ([PIN_FORMATION] par défaut).
 * @param owners propriétaire de chaque quille attribuée (Killer) ; les autres gardent la couleur du bois.
 */
@Composable
fun PinGrid(
    knocked: Set<Int>,
    onToggle: (pin: Int, knocked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Set<Int> = emptySet(),
    visible: Set<Int>? = null,
    pinModifier: (Int) -> Modifier = { Modifier },
    formation: List<List<Int>> = PIN_FORMATION,
    owners: Map<Int, PinOwner> = emptyMap(),
) {
    // La grille a sa propre taille : elle est centrée dans la place qu'on lui donne.
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val rows = formation.size
        val widest = formation.maxOf { it.size }
        val byWidth = maxWidth / (1 + (widest - 1) * COLUMN_STEP)
        val byHeight = maxHeight / (PIN_RATIO * (1 + (rows - 1) * ROW_STEP))
        val pin: Dp = minOf(byWidth, byHeight).coerceIn(MIN_PIN, MAX_PIN)
        Layout(
            content = {
                formation.flatten().forEach { number ->
                    val shown = visible == null || number in visible
                    val appear by animateFloatAsState(
                        if (shown) 1f else 0f,
                        animationSpec = MBMotion.bouncy(),
                        label = "appear",
                    )
                    PinView(
                        modifier =
                            pinModifier(number).graphicsLayer {
                                alpha = appear.coerceIn(0f, 1f)
                                scaleX = appear
                                scaleY = appear
                            },
                        number = number,
                        knocked = number in knocked,
                        onToggle = { onToggle(number, it) },
                        enabled = enabled && shown,
                        highlighted = number in highlighted,
                        size = pin,
                        owner = owners[number],
                    )
                }
            },
        ) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
            val pinWidth = pin.roundToPx()
            val pinHeight = (pin * PIN_RATIO).roundToPx()
            val stepX = (pinWidth * COLUMN_STEP).toInt()
            val stepY = (pinHeight * ROW_STEP).toInt()
            val width = pinWidth + (widest - 1) * stepX
            val height = pinHeight + (rows - 1) * stepY
            layout(width, height) {
                var index = 0
                formation.forEachIndexed { row, pins ->
                    val rowWidth = pinWidth + (pins.size - 1) * stepX
                    pins.indices.forEach { col ->
                        placeables[index++].place((width - rowWidth) / 2 + col * stepX, row * stepY)
                    }
                }
            }
        }
    }
}
