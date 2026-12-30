package com.laos225001.sochitieu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val cardBorder: Color
)

private val LightFinanceColors = FinanceColors(
    income = IncomeGreenLight,
    incomeContainer = IncomeGreenBgLight,
    expense = ExpenseCoralLight,
    expenseContainer = ExpenseCoralBgLight,
    heroStart = HeroStartLight,
    heroMid = HeroMidLight,
    heroEnd = HeroEndLight,
    cardBorder = OutlineVariantLight
)

private val DarkFinanceColors = FinanceColors(
    income = IncomeGreenDark,
    incomeContainer = IncomeGreenBgDark,
    expense = ExpenseCoralDark,
    expenseContainer = ExpenseCoralBgDark,
    heroStart = HeroStartDark,
    heroMid = HeroMidDark,
    heroEnd = HeroEndDark,
    cardBorder = OutlineVariantDark
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }

private val LightColorScheme = lightColorScheme(
    primary = JadePrimaryLight,
    onPrimary = JadeOnPrimaryLight,
    primaryContainer = JadePrimaryContainerLight,
    onPrimaryContainer = JadeOnPrimaryContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = AmberOnSecondaryLight,
    secondaryContainer = AmberSecondaryContainerLight,
    onSecondaryContainer = AmberOnSecondaryContainerLight,
    tertiary = SlateTertiaryLight,
    onTertiary = SlateOnTertiaryLight,
    tertiaryContainer = SlateTertiaryContainerLight,
    onTertiaryContainer = SlateOnTertiaryContainerLight,
    background = SurfaceCanvasLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceCanvasLight,
    onSurface = OnSurfaceLight,
    surfaceContainerLowest = SurfaceCardLight,
    surfaceContainerLow = SurfaceCardLight,
    surfaceContainer = SurfaceCardLight,
    surfaceContainerHigh = SurfaceVariantLight,
    surfaceContainerHighest = SurfaceVariantLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ExpenseCoralLight,
    onError = Color.White,
    errorContainer = ExpenseCoralBgLight,
    onErrorContainer = ExpenseCoralLight
)

private val DarkColorScheme = darkColorScheme(
    primary = JadePrimaryDark,
    onPrimary = JadeOnPrimaryDark,
    primaryContainer = JadePrimaryContainerDark,
    onPrimaryContainer = JadeOnPrimaryContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = AmberOnSecondaryDark,
    secondaryContainer = AmberSecondaryContainerDark,
    onSecondaryContainer = AmberOnSecondaryContainerDark,
    tertiary = SlateTertiaryDark,
    onTertiary = SlateOnTertiaryDark,
    tertiaryContainer = SlateTertiaryContainerDark,
    onTertiaryContainer = SlateOnTertiaryContainerDark,
    background = SurfaceCanvasDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceCanvasDark,
    onSurface = OnSurfaceDark,
    surfaceContainerLowest = SurfaceCardDark,
    surfaceContainerLow = SurfaceCardDark,
    surfaceContainer = SurfaceCardDark,
    surfaceContainerHigh = SurfaceVariantDark,
    surfaceContainerHighest = SurfaceVariantDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ExpenseCoralDark,
    onError = Color(0xFF490D0A),
    errorContainer = ExpenseCoralBgDark,
    onErrorContainer = ExpenseCoralDark
)

private val SoChiTieuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SoChiTieuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financeColors = if (darkTheme) DarkFinanceColors else LightFinanceColors

    CompositionLocalProvider(LocalFinanceColors provides financeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SoChiTieuTypography,
            shapes = SoChiTieuShapes,
            content = content
        )
    }
}

object SoChiTieuTheme {
    val financeColors: FinanceColors
        @Composable get() = LocalFinanceColors.current
}
