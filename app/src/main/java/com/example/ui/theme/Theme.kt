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

private val EditorialLightVaultPalette = VaultPalette(
    isDark = false,
    canvas = EditorialCanvas,
    card = EditorialCard,
    well = EditorialWell,
    ink = EditorialInk,
    inkMuted = EditorialInkMuted,
    border = EditorialBorder,
    hairline = EditorialHairline,
    shadow = EditorialShadow,
    brand = VaultIndigo,
    brandOn = VaultIndigoOnPrimary,
    brandSoft = VaultIndigoSoft,
    brandInk = VaultIndigoInk,
    sky = VaultEmerald,
    skySoft = VaultEmeraldSoft,
    positive = CreditMint,
    positiveSoft = CreditMintContainer,
    negative = DebitCrimson,
    negativeSoft = DebitCrimsonContainer,
    warning = WarningAmber,
    warningSoft = WarningAmberContainer,
    bannerPositive = LightBannerPositiveBg,
    bannerWarning = LightBannerWarningBg,
    bannerBrand = LightBannerBrandBg,
    pillActiveBg = VaultIndigo,
    pillActiveText = VaultIndigoOnPrimary
)

private val MidnightSlateDarkVaultPalette = VaultPalette(
    isDark = true,
    canvas = SlateDarkCanvas,
    card = SlateDarkCard,
    well = SlateDarkWell,
    ink = SlateDarkInk,
    inkMuted = SlateDarkInkMuted,
    border = SlateDarkBorder,
    hairline = SlateDarkHairline,
    shadow = SlateDarkShadow,
    brand = VaultIndigoDark,
    brandOn = VaultIndigoDarkOnPrimary,
    brandSoft = VaultIndigoDarkSoft,
    brandInk = VaultIndigoDarkInk,
    sky = VaultEmeraldDark,
    skySoft = VaultEmeraldDarkSoft,
    positive = MintSignal,
    positiveSoft = MintSignalSoft,
    negative = CoralSignal,
    negativeSoft = CoralSignalSoft,
    warning = AmberSignal,
    warningSoft = AmberSignalSoft,
    bannerPositive = BannerPositiveBg,
    bannerWarning = BannerWarningBg,
    bannerBrand = BannerBrandBg,
    pillActiveBg = VaultIndigoDark,
    pillActiveText = VaultIndigoDarkOnPrimary
)

val LocalVaultColors = staticCompositionLocalOf { EditorialLightVaultPalette }

object VaultTheme {
    val colors: VaultPalette
        @Composable get() = LocalVaultColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = VaultIndigo,
    onPrimary = VaultIndigoOnPrimary,
    primaryContainer = VaultIndigoSoft,
    onPrimaryContainer = VaultIndigoInk,
    secondary = VaultEmerald,
    onSecondary = VaultEmeraldOnPrimary,
    secondaryContainer = VaultEmeraldSoft,
    onSecondaryContainer = VaultEmeraldInk,
    tertiary = WarningAmber,
    onTertiary = EditorialCard,
    tertiaryContainer = WarningAmberContainer,
    onTertiaryContainer = EditorialInk,
    background = EditorialCanvas,
    onBackground = EditorialInk,
    surface = EditorialCard,
    onSurface = EditorialInk,
    surfaceVariant = EditorialWell,
    onSurfaceVariant = EditorialInkMuted,
    surfaceContainerLow = EditorialCard,
    surfaceContainer = EditorialWell,
    surfaceContainerHigh = EditorialCard,
    outline = EditorialBorder,
    outlineVariant = EditorialHairline,
    error = DebitCrimson,
    onError = EditorialCard,
    errorContainer = DebitCrimsonContainer,
    onErrorContainer = DebitCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = VaultIndigoDark,
    onPrimary = VaultIndigoDarkOnPrimary,
    primaryContainer = VaultIndigoDarkSoft,
    onPrimaryContainer = VaultIndigoDarkInk,
    secondary = VaultEmeraldDark,
    onSecondary = VaultEmeraldDarkOnPrimary,
    secondaryContainer = VaultEmeraldDarkSoft,
    onSecondaryContainer = VaultEmeraldDarkInk,
    tertiary = AmberSignal,
    onTertiary = SlateDarkCanvas,
    tertiaryContainer = AmberSignalSoft,
    onTertiaryContainer = AmberSignal,
    background = SlateDarkCanvas,
    onBackground = SlateDarkInk,
    surface = SlateDarkCard,
    onSurface = SlateDarkInk,
    surfaceVariant = SlateDarkWell,
    onSurfaceVariant = SlateDarkInkMuted,
    surfaceContainerLow = SlateDarkCard,
    surfaceContainer = SlateDarkWell,
    surfaceContainerHigh = SlateDarkWell,
    outline = SlateDarkBorder,
    outlineVariant = SlateDarkHairline,
    error = CoralSignal,
    onError = SlateDarkCanvas,
    errorContainer = CoralSignalSoft,
    onErrorContainer = CoralSignal
)

val KashShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val vaultPalette = if (darkTheme) MidnightSlateDarkVaultPalette else EditorialLightVaultPalette

    CompositionLocalProvider(LocalVaultColors provides vaultPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = KashShapes,
            content = content
        )
    }
}
