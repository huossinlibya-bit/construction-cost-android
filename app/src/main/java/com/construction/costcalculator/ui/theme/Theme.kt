package com.construction.costcalculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PrimaryTeal = Color(0xFF0F6B5D)
val OnPrimaryWhite = Color(0xFFFFFFFF)
val PrimaryContainerMint = Color(0xFFC8F0E5)
val OnPrimaryContainerDark = Color(0xFF00201A)

val SecondaryAmber = Color(0xFFD97706)
val SecondaryContainerWarm = Color(0xFFFFEDD5)
val OnSecondaryContainerDark = Color(0xFF431407)

val BackgroundLight = Color(0xFFF6F8F7)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFE9EFEC)
val OutlineLight = Color(0xFFCBD5D1)

val BackgroundDark = Color(0xFF0F1413)
val SurfaceDark = Color(0xFF18201E)
val SurfaceVariantDark = Color(0xFF24302D)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerMint,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryAmber,
    onSecondary = OnPrimaryWhite,
    secondaryContainer = SecondaryContainerWarm,
    onSecondaryContainer = OnSecondaryContainerDark,
    background = BackgroundLight,
    onBackground = Color(0xFF111816),
    surface = SurfaceWhite,
    onSurface = Color(0xFF111816),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF40504B),
    outline = OutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5AD4BE),
    onPrimary = Color(0xFF00382E),
    primaryContainer = Color(0xFF005145),
    onPrimaryContainer = Color(0xFFC8F0E5),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF422006),
    background = BackgroundDark,
    onBackground = Color(0xFFE2EAE7),
    surface = SurfaceDark,
    onSurface = Color(0xFFE2EAE7),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFB5C4BF)
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun ConstructionCostTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
