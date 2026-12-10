package com.example.ui.theme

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
data class VaultPalette(
    val isDark: Boolean,
    val canvas: Color,
    val card: Color,
    val well: Color,
    val ink: Color,
    val inkMuted: Color,
    val border: Color,
    val hairline: Color,
    val shadow: Color,
    val brand: Color,
    val brandOn: Color,
    val brandSoft: Color,
    val brandInk: Color,
    val sky: Color,
    val skySoft: Color,
    val positive: Color,
    val positiveSoft: Color,
    val negative: Color,
    val negativeSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val bannerPositive: Color,
    val bannerWarning: Color,
    val bannerBrand: Color,
    val pillActiveBg: Color,
    val pillActiveText: Color
)

private val ObsidianDarkVaultPalette = VaultPalette(
    isDark = true,
    canvas = CarbonCanvas,
    card = CarbonCard,
    well = CarbonWell,
    ink = CarbonInk,
    inkMuted = CarbonInkMuted,
    border = CarbonBorder,
    hairline = CarbonHairline,
    shadow = CarbonHardShadow,
    brand = VaultMint,
    brandOn = VaultMintOnPrimary,
    brandSoft = VaultMintSoft,
    brandInk = VaultMintInk,
    sky = VaultSky,
    skySoft = VaultSkySoft,
    positive = MintSignal,
    positiveSoft = MintSignalSoft,
    negative = CoralSignal,
    negativeSoft = CoralSignalSoft,
    warning = AmberSignal,
    warningSoft = AmberSignalSoft,
    bannerPositive = BannerPositiveBg,
    bannerWarning = BannerWarningBg,
    bannerBrand = BannerBrandBg,
    pillActiveBg = VaultMint,
    pillActiveText = VaultMintOnPrimary
)

private val MistLightVaultPalette = VaultPalette(
    isDark = false,
    canvas = MistCanvas,
    card = MistCard,
    well = MistWell,
    ink = MistInk,
    inkMuted = MistInkMuted,
    border = MistBorder,
    hairline = MistHairline,
    shadow = MistHardShadow,
    brand = VaultMintLight,
    brandOn = VaultMintLightOnPrimary,
    brandSoft = VaultMintLightSoft,
    brandInk = VaultMintLightInk,
    sky = VaultSkyLight,
    skySoft = VaultSkyLightSoft,
    positive = CreditMint,
    positiveSoft = CreditMintContainer,
    negative = DebitCrimson,
    negativeSoft = DebitCrimsonContainer,
    warning = WarningAmber,
    warningSoft = WarningAmberContainer,
    bannerPositive = CreditMintContainer,
    bannerWarning = WarningAmberContainer,
    bannerBrand = VaultSkyLightSoft,
    pillActiveBg = VaultMintLight,
    pillActiveText = VaultMintLightOnPrimary
)

val LocalVaultColors = staticCompositionLocalOf { ObsidianDarkVaultPalette }

object VaultTheme {
    val colors: VaultPalette
        @Composable get() = LocalVaultColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = VaultMint,
    onPrimary = VaultMintOnPrimary,
    primaryContainer = VaultMintSoft,
    onPrimaryContainer = VaultMintInk,
    secondary = VaultSky,
    onSecondary = VaultSkyOnPrimary,
    secondaryContainer = VaultSkySoft,
    onSecondaryContainer = VaultSkyInk,
    tertiary = AmberSignal,
    onTertiary = CarbonCanvas,
    tertiaryContainer = AmberSignalSoft,
    onTertiaryContainer = AmberSignal,
    background = CarbonCanvas,
    onBackground = CarbonInk,
    surface = CarbonCard,
    onSurface = CarbonInk,
    surfaceVariant = CarbonWell,
    onSurfaceVariant = CarbonInkMuted,
    surfaceContainerLow = CarbonCard,
    surfaceContainer = CarbonWell,
    surfaceContainerHigh = CarbonWell,
    outline = CarbonBorder,
    outlineVariant = CarbonHairline,
    error = CoralSignal,
    onError = CarbonCanvas,
    errorContainer = CoralSignalSoft,
    onErrorContainer = CoralSignal
)

private val LightColorScheme = lightColorScheme(
    primary = VaultMintLight,
    onPrimary = VaultMintLightOnPrimary,
    primaryContainer = VaultMintLightSoft,
    onPrimaryContainer = VaultMintLightInk,
    secondary = VaultSkyLight,
    onSecondary = VaultSkyLightOnPrimary,
    secondaryContainer = VaultSkyLightSoft,
    onSecondaryContainer = VaultSkyLightInk,
    tertiary = WarningAmber,
    onTertiary = MistCard,
    tertiaryContainer = WarningAmberContainer,
    onTertiaryContainer = MistInk,
    background = MistCanvas,
    onBackground = MistInk,
    surface = MistCard,
    onSurface = MistInk,
    surfaceVariant = MistWell,
    onSurfaceVariant = MistInkMuted,
    surfaceContainerLow = MistCard,
    surfaceContainer = MistWell,
    surfaceContainerHigh = MistCard,
    outline = MistBorder,
    outlineVariant = MistHairline,
    error = DebitCrimson,
    onError = MistCard,
    errorContainer = DebitCrimsonContainer,
    onErrorContainer = DebitCrimson
)

val KashShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun KashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val vaultPalette = if (darkTheme) ObsidianDarkVaultPalette else MistLightVaultPalette

    CompositionLocalProvider(LocalVaultColors provides vaultPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = KashShapes,
            content = content
        )
    }
}
