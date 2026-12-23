package com.yogistudio.molkkyboard.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.yogistudio.molkkyboard.core.designsystem.resources.Res
import com.yogistudio.molkkyboard.core.designsystem.resources.bricolage_grotesque_bold
import com.yogistudio.molkkyboard.core.designsystem.resources.bricolage_grotesque_extrabold
import com.yogistudio.molkkyboard.core.designsystem.resources.inter_bold
import com.yogistudio.molkkyboard.core.designsystem.resources.inter_medium
import com.yogistudio.molkkyboard.core.designsystem.resources.inter_regular
import com.yogistudio.molkkyboard.core.designsystem.resources.inter_semibold
import org.jetbrains.compose.resources.Font

/** Titres et scores. Graisses figées (700, 800) extraites de la police variable, sous-ensemble latin. */
val BricolageGrotesque: FontFamily
    @Composable get() {
        val bold = Font(Res.font.bricolage_grotesque_bold, FontWeight.Bold)
        val extraBold = Font(Res.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold)
        return remember(bold, extraBold) { FontFamily(bold, extraBold) }
    }

/** Texte courant. */
val Inter: FontFamily
    @Composable get() {
        val regular = Font(Res.font.inter_regular, FontWeight.Normal)
        val medium = Font(Res.font.inter_medium, FontWeight.Medium)
        val semiBold = Font(Res.font.inter_semibold, FontWeight.SemiBold)
        val bold = Font(Res.font.inter_bold, FontWeight.Bold)
        return remember(regular, medium, semiBold, bold) { FontFamily(regular, medium, semiBold, bold) }
    }

/** Chiffres tabulaires : un score qui change ne fait pas « sauter » la mise en page. */
private const val TABULAR = "tnum"

private fun FontFamily.display(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.ExtraBold) =
    TextStyle(
        fontFamily = this,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = TABULAR,
    )

private fun FontFamily.text(size: Int, lineHeight: Int, weight: FontWeight, letterSpacing: Double = 0.0) =
    TextStyle(
        fontFamily = this,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.em,
    )

internal fun materialTypography(
    displayFamily: FontFamily,
    textFamily: FontFamily,
) = with(displayFamily) {
    Typography(
        displayLarge = display(57, 60),
        displayMedium = display(45, 50),
        displaySmall = display(36, 42),
        headlineLarge = display(32, 38, FontWeight.Bold),
        headlineMedium = display(28, 34, FontWeight.Bold),
        headlineSmall = display(24, 30, FontWeight.Bold),
        titleLarge = textFamily.text(22, 28, FontWeight.SemiBold),
        titleMedium = textFamily.text(16, 24, FontWeight.SemiBold),
        titleSmall = textFamily.text(14, 20, FontWeight.SemiBold),
        bodyLarge = textFamily.text(16, 24, FontWeight.Normal),
        bodyMedium = textFamily.text(14, 20, FontWeight.Normal),
        bodySmall = textFamily.text(12, 16, FontWeight.Normal),
        labelLarge = textFamily.text(14, 20, FontWeight.SemiBold, letterSpacing = 0.01),
        labelMedium = textFamily.text(12, 16, FontWeight.SemiBold, letterSpacing = 0.02),
        labelSmall = textFamily.text(11, 16, FontWeight.Medium, letterSpacing = 0.03),
    )
}

/** Styles propres à l'application. */
@Immutable
class MBTypography(
    displayFamily: FontFamily,
) {
    /** Score du joueur actif : 104 sp (minimum demandé : 96 sp). */
    val scoreHero: TextStyle = displayFamily.display(104, 104)
    val scoreLarge: TextStyle = displayFamily.display(48, 52)
    val scoreSmall: TextStyle = displayFamily.display(24, 28)

    /** Libellés des gros boutons d'action. */
    val action: TextStyle = displayFamily.display(22, 26, FontWeight.Bold).copy(letterSpacing = 0.em)

    /** Numéro gravé sur une quille. */
    val pinNumber: TextStyle = displayFamily.display(20, 22, FontWeight.ExtraBold).copy(letterSpacing = 0.em)
}
