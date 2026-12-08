package com.example.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.domain.AppTranslations
import java.util.Locale

private val ColorBorderMuted = BorderSubtle.copy(alpha = 0.6f)

val LocalAppIsEs = compositionLocalOf { false }
val LocalAppLanguage = compositionLocalOf { AppLanguage.EN }
val LocalAppLocale = compositionLocalOf { Locale.ENGLISH }
val LocalThemeAccent = compositionLocalOf { LimeAccent }
val LocalThemeAccentContainer = compositionLocalOf { LimeContainer }
val LocalOnAccent = compositionLocalOf { OnLime }
val LocalGradientCards = compositionLocalOf { true }

@Composable
fun tr(en: String, es: String): String = AppTranslations.translate(en, es, LocalAppLanguage.current)

data class ThemePalette(
    val accent: Color,
    val accentContainer: Color,
    val onAccent: Color
)

fun paletteForPreset(preset: AppThemePreset): ThemePalette = when (preset) {
    AppThemePreset.LIME -> ThemePalette(LimeAccent, LimeContainer, OnLime)
    AppThemePreset.ICE_BLUE -> ThemePalette(IceBlue, IceBlueContainer, ObsidianBg)
    AppThemePreset.AMBER -> ThemePalette(AmberAccent, AmberContainer, OnLime)
    AppThemePreset.CORAL -> ThemePalette(RoseRed, RoseContainer, TextPrimary)
    AppThemePreset.EMERALD -> ThemePalette(EmeraldGood, Color(0xFF0E301D), OnLime)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OpenGymTheme(
    language: AppLanguage = AppLanguage.SYSTEM,
    themePreset: AppThemePreset = AppThemePreset.LIME,
    gradientCards: Boolean = true,
    content: @Composable () -> Unit
) {
    val baseConfig = LocalConfiguration.current
    val baseContext = LocalContext.current
    val systemLocale = remember(baseConfig) {
        val sysLocale = android.content.res.Resources.getSystem().configuration.locales.let {
            if (!it.isEmpty) it[0] else null
        }
        val cfgLocale = if (!baseConfig.locales.isEmpty) baseConfig.locales[0] else null
        sysLocale ?: cfgLocale ?: Locale.getDefault()
    }
    val effectiveLanguage = remember(language, systemLocale) {
        AppTranslations.resolveEffectiveLanguage(language, systemLocale)
    }
    val resolvedLocale = remember(effectiveLanguage) {
        AppTranslations.toLocale(effectiveLanguage)
    }
    val isEs = effectiveLanguage == AppLanguage.ES
    val layoutDirection = if (effectiveLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val palette = paletteForPreset(themePreset)
    val scheme = remember(themePreset) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentContainer,
            onPrimaryContainer = palette.accent,
            secondary = AmberAccent,
            onSecondary = OnLime,
            secondaryContainer = AmberContainer,
            onSecondaryContainer = AmberAccent,
            tertiary = IceBlue,
            onTertiary = ObsidianBg,
            tertiaryContainer = IceBlueContainer,
            onTertiaryContainer = IceBlue,
            background = ObsidianBg,
            onBackground = TextPrimary,
            surface = SurfaceCard,
            onSurface = TextPrimary,
            surfaceVariant = SurfaceElevated,
            onSurfaceVariant = TextSecondary,
            surfaceContainerLowest = ObsidianBg,
            surfaceContainerLow = SurfaceCard,
            surfaceContainer = SurfaceElevated,
            surfaceContainerHigh = SurfaceHighest,
            outline = BorderSubtle,
            outlineVariant = ColorBorderMuted,
            error = RoseRed,
            onError = TextPrimary,
            errorContainer = RoseContainer,
            onErrorContainer = RoseRed
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppIsEs provides isEs,
        LocalAppLanguage provides effectiveLanguage,
        LocalAppLocale provides resolvedLocale,
        LocalThemeAccent provides palette.accent,
        LocalThemeAccentContainer provides palette.accentContainer,
        LocalOnAccent provides palette.onAccent,
        LocalGradientCards provides gradientCards
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
