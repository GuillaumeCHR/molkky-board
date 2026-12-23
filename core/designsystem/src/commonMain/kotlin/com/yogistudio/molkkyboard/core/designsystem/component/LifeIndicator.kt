package com.yogistudio.molkkyboard.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.resources.Res
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_lives
import com.yogistudio.molkkyboard.core.designsystem.theme.MBMotion
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import org.jetbrains.compose.resources.pluralStringResource

/**
 * Vies restantes (Killer) : de petites quilles, pleines tant que la vie est là. Quand [lives] baisse, la quille-vie
 * bascule et tombe ; il n'en reste que le contour.
 */
@Composable
fun LifeIndicator(
    lives: Int,
    total: Int,
    modifier: Modifier = Modifier,
    pinHeight: Dp = 24.dp,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val description = pluralStringResource(Res.plurals.ds_lives, lives, lives, total)
    Row(
        modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(pinHeight / 6),
    ) {
        repeat(total) { index -> LifePin(alive = index < lives, height = pinHeight, color = color) }
    }
}

@Composable
private fun LifePin(alive: Boolean, height: Dp, color: Color) {
    val outline = MaterialTheme.colorScheme.outline
    val fall by animateFloatAsState(
        targetValue = if (alive) 0f else 1f,
        animationSpec = if (MolkkyBoardTheme.reducedMotion) snap() else MBMotion.gentle(),
        label = "life",
    )
    Canvas(Modifier.size(width = height * LIFE_RATIO, height = height)) {
        val path = lifePath(size)
        drawPath(path, outline, style = Stroke(1.5.dp.toPx()))
        if (fall >= 1f) return@Canvas
        translate(top = fall.coerceAtLeast(0f) * size.height * FALL_HEIGHTS) {
            rotate(fall * FALL_ANGLE, pivot = Offset(size.width / 2, size.height)) {
                drawPath(path, color, alpha = (1f - fall).coerceIn(0f, 1f))
            }
        }
    }
}

/** Silhouette d'une quille : sommet biseauté, pied droit. */
private fun lifePath(size: Size): Path =
    Path().apply {
        moveTo(0f, size.height * BEVEL)
        lineTo(size.width, 0f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }

private const val LIFE_RATIO = 0.46f
private const val BEVEL = 0.2f
private const val FALL_HEIGHTS = 1.2f
private const val FALL_ANGLE = 75f
