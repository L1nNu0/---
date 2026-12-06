package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AndroidEra
import com.example.model.ThemePreference

@Immutable
data class NianLunEraStyle(
    val era: AndroidEra,
    val isDark: Boolean,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val inputRadius: Dp,
    val fabRadius: Dp,
    val topBarBg: Color,
    val topBarFg: Color,
    val topBarAccentLine: Color?,
    val navBg: Color,
    val navIndicatorBg: Color,
    val navIndicatorFg: Color,
    val navUnselectedFg: Color,
    val fabBg: Color,
    val fabFg: Color,
    val cardBorderColor: Color,
    val cardBorderWidth: Dp,
    val cardElevation: Dp
)

val LocalNianLunStyle = staticCompositionLocalOf {
    buildEraStyle(AndroidEra.M3, false, M3LightScheme)
}

// ============================================================================
// 1. Material You (Android 12–16)
// ============================================================================
val M3LightScheme = lightColorScheme(
    primary = Color(0xFF34693F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB6F1BC),
    onPrimaryContainer = Color(0xFF00210A),
    secondary = Color(0xFF516351),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD4E8D1),
    onSecondaryContainer = Color(0xFF0F1F11),
    tertiary = Color(0xFF8B5E34),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBF),
    onTertiaryContainer = Color(0xFF301400),
    background = Color(0xFFF6FBF2),
    onBackground = Color(0xFF181D17),
    surface = Color(0xFFFBFDF7),
    onSurface = Color(0xFF181D17),
    surfaceVariant = Color(0xFFE7EFE2),
    onSurfaceVariant = Color(0xFF424940),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F8EE),
    surfaceContainer = Color(0xFFEEF5E9),
    surfaceContainerHigh = Color(0xFFE2ECD9),
    outline = Color(0xFF72796F),
    outlineVariant = Color(0xFFC2C9BD),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

val M3DarkScheme = darkColorScheme(
    primary = Color(0xFF9AD4A1),
    onPrimary = Color(0xFF003915),
    primaryContainer = Color(0xFF1B5129),
    onPrimaryContainer = Color(0xFFB6F1BC),
    secondary = Color(0xFFB8CCB6),
    onSecondary = Color(0xFF243424),
    secondaryContainer = Color(0xFF3A4B3A),
    onSecondaryContainer = Color(0xFFD4E8D1),
    tertiary = Color(0xFFF0BC8E),
    onTertiary = Color(0xFF4B2806),
    tertiaryContainer = Color(0xFF633D18),
    onTertiaryContainer = Color(0xFFFFDCBF),
    background = Color(0xFF101510),
    onBackground = Color(0xFFE1E4DC),
    surface = Color(0xFF1A2119),
    onSurface = Color(0xFFE1E4DC),
    surfaceVariant = Color(0xFF252E24),
    onSurfaceVariant = Color(0xFFC2C9BD),
    surfaceContainerLowest = Color(0xFF0C100C),
    surfaceContainerLow = Color(0xFF141A14),
    surfaceContainer = Color(0xFF1C231B),
    surfaceContainerHigh = Color(0xFF262E25),
    outline = Color(0xFF8C9388),
    outlineVariant = Color(0xFF3D463C),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

// ============================================================================
// 2. Material Design 2 (Android 9–11)
// ============================================================================
private val M2LightScheme = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2E3FC),
    onPrimaryContainer = Color(0xFF174EA6),
    secondary = Color(0xFF00897B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0F2F1),
    onSecondaryContainer = Color(0xFF004D40),
    tertiary = Color(0xFFF29900),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF7E0),
    onTertiaryContainer = Color(0xFFB06000),
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF202124),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF202124),
    surfaceVariant = Color(0xFFEEEEEE),
    onSurfaceVariant = Color(0xFF5F6368),
    surfaceContainer = Color(0xFFF8F9FA),
    surfaceContainerHigh = Color(0xFFE8F0FE),
    outline = Color(0xFF9AA0A6),
    outlineVariant = Color(0xFFDADCE0),
    error = Color(0xFFD93025),
    errorContainer = Color(0xFFFCE8E6),
    onErrorContainer = Color(0xFFA50E0E)
)

private val M2DarkScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0D294D),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFD2E3FC),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF00332C),
    secondaryContainer = Color(0xFF193D3A),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = Color(0xFFFDD663),
    onTertiary = Color(0xFF3E2D00),
    tertiaryContainer = Color(0xFF49380E),
    onTertiaryContainer = Color(0xFFFEF7E0),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFF9AA0A6),
    surfaceContainer = Color(0xFF242424),
    surfaceContainerHigh = Color(0xFF2D2D2D),
    outline = Color(0xFF5F6368),
    outlineVariant = Color(0xFF3C4043),
    error = Color(0xFFF28B82),
    errorContainer = Color(0xFF5C1916),
    onErrorContainer = Color(0xFFFCE8E6)
)

// ============================================================================
// 3. Material Design 1 (Android 5–8)
// ============================================================================
private val M1LightScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFFFF8F00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFECB3),
    onSecondaryContainer = Color(0xFFE65100),
    tertiary = Color(0xFF00838F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB2EBF2),
    onTertiaryContainer = Color(0xFF006064),
    background = Color(0xFFEEEEEE),
    onBackground = Color(0xFF212121),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF212121),
    surfaceVariant = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF757575),
    surfaceContainer = Color(0xFFFAFAFA),
    surfaceContainerHigh = Color(0xFFE8F5E9),
    outline = Color(0xFFBDBDBD),
    outlineVariant = Color(0xFFE0E0E0),
    error = Color(0xFFC62828),
    errorContainer = Color(0xFFFFCDD2),
    onErrorContainer = Color(0xFFB71C1C)
)

private val M1DarkScheme = darkColorScheme(
    primary = Color(0xFF4CAF50),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFFFB300),
    onSecondary = Color(0xFF212121),
    secondaryContainer = Color(0xFF5D4037),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = Color(0xFF26C6DA),
    onTertiary = Color(0xFF00363D),
    tertiaryContainer = Color(0xFF006064),
    onTertiaryContainer = Color(0xFFB2EBF2),
    background = Color(0xFF212121),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF303030),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF424242),
    onSurfaceVariant = Color(0xFFBDBDBD),
    surfaceContainer = Color(0xFF2A2A2A),
    surfaceContainerHigh = Color(0xFF383838),
    outline = Color(0xFF757575),
    outlineVariant = Color(0xFF424242),
    error = Color(0xFFEF5350),
    errorContainer = Color(0xFF6B1515),
    onErrorContainer = Color(0xFFFFCDD2)
)

// ============================================================================
// 4. Android Holo (Android 4.0–4.4)
// ============================================================================
private val HoloLightScheme = lightColorScheme(
    primary = Color(0xFF0099CC),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCEBF5),
    onPrimaryContainer = Color(0xFF005C7A),
    secondary = Color(0xFF669900),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4F2C4),
    onSecondaryContainer = Color(0xFF385400),
    tertiary = Color(0xFFFF8800),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE8CC),
    onTertiaryContainer = Color(0xFF804400),
    background = Color(0xFFE5E5E5),
    onBackground = Color(0xFF1A1A1A),
    surface = Color(0xFFF7F7F7),
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFDCDCDC),
    onSurfaceVariant = Color(0xFF555555),
    surfaceContainer = Color(0xFFEAEAEA),
    surfaceContainerHigh = Color(0xFFD6EEF7),
    outline = Color(0xFF999999),
    outlineVariant = Color(0xFFC4C4C4),
    error = Color(0xFFCC0000),
    errorContainer = Color(0xFFFFD6D6),
    onErrorContainer = Color(0xFF660000)
)

private val HoloDarkScheme = darkColorScheme(
    primary = Color(0xFF33B5E5),
    onPrimary = Color(0xFF001B26),
    primaryContainer = Color(0xFF0C3A4C),
    onPrimaryContainer = Color(0xFF8CE0FF),
    secondary = Color(0xFF99CC00),
    onSecondary = Color(0xFF192400),
    secondaryContainer = Color(0xFF2D3D00),
    onSecondaryContainer = Color(0xFFD9FF66),
    tertiary = Color(0xFFFFBB33),
    onTertiary = Color(0xFF2A1D00),
    tertiaryContainer = Color(0xFF4D3600),
    onTertiaryContainer = Color(0xFFFFE099),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF0F4F8),
    surface = Color(0xFF141A20),
    onSurface = Color(0xFFF0F4F8),
    surfaceVariant = Color(0xFF1D242B),
    onSurfaceVariant = Color(0xFF9AA7B2),
    surfaceContainer = Color(0xFF11161A),
    surfaceContainerHigh = Color(0xFF1E2C36),
    outline = Color(0xFF4B5864),
    outlineVariant = Color(0xFF28333D),
    error = Color(0xFFFF4444),
    errorContainer = Color(0xFF4D0D0D),
    onErrorContainer = Color(0xFFFFCACA)
)

// ============================================================================
// 5. Android Classic (Android 2.3 Gingerbread)
// ============================================================================
private val ClassicLightScheme = lightColorScheme(
    primary = Color(0xFF689F38),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEDC8),
    onPrimaryContainer = Color(0xFF33691E),
    secondary = Color(0xFFEF6C00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE0B2),
    onSecondaryContainer = Color(0xFFE65100),
    tertiary = Color(0xFF5D4037),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD7CCC8),
    onTertiaryContainer = Color(0xFF3E2723),
    background = Color(0xFFD8D8D8),
    onBackground = Color(0xFF1A1A1A),
    surface = Color(0xFFF4F4F4),
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFCFCFCF),
    onSurfaceVariant = Color(0xFF4F4F4F),
    surfaceContainer = Color(0xFFE3E3E3),
    surfaceContainerHigh = Color(0xFFDFF0B6),
    outline = Color(0xFF808080),
    outlineVariant = Color(0xFFA8A8A8),
    error = Color(0xFFC62828),
    errorContainer = Color(0xFFFFCDD2),
    onErrorContainer = Color(0xFF7F0000)
)

private val ClassicDarkScheme = darkColorScheme(
    primary = Color(0xFFA4C639),
    onPrimary = Color(0xFF141C00),
    primaryContainer = Color(0xFF38490A),
    onPrimaryContainer = Color(0xFFDDF294),
    secondary = Color(0xFFFF9800),
    onSecondary = Color(0xFF1A0E00),
    secondaryContainer = Color(0xFF523000),
    onSecondaryContainer = Color(0xFFFFD180),
    tertiary = Color(0xFFBCAAA4),
    onTertiary = Color(0xFF261712),
    tertiaryContainer = Color(0xFF3E2723),
    onTertiaryContainer = Color(0xFFEFEBE9),
    background = Color(0xFF141414),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF262626),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF323232),
    onSurfaceVariant = Color(0xFFB3B3B3),
    surfaceContainer = Color(0xFF1D1D1D),
    surfaceContainerHigh = Color(0xFF2E3818),
    outline = Color(0xFF666666),
    outlineVariant = Color(0xFF444444),
    error = Color(0xFFEF5350),
    errorContainer = Color(0xFF5A1616),
    onErrorContainer = Color(0xFFFFCDD2)
)

private fun buildEraStyle(era: AndroidEra, isDark: Boolean, scheme: ColorScheme): NianLunEraStyle {
    return when (era) {
        AndroidEra.M3 -> NianLunEraStyle(
            era = era,
            isDark = isDark,
            cardRadius = 24.dp,
            buttonRadius = 999.dp,
            inputRadius = 14.dp,
            fabRadius = 18.dp,
            topBarBg = if (isDark) Color(0xFF141A14) else scheme.surface,
            topBarFg = scheme.onSurface,
            topBarAccentLine = null,
            navBg = scheme.surfaceContainer,
            navIndicatorBg = scheme.primaryContainer,
            navIndicatorFg = scheme.onPrimaryContainer,
            navUnselectedFg = scheme.onSurfaceVariant,
            fabBg = scheme.primaryContainer,
            fabFg = scheme.onPrimaryContainer,
            cardBorderColor = scheme.outlineVariant,
            cardBorderWidth = 1.dp,
            cardElevation = 1.dp
        )
        AndroidEra.M2 -> NianLunEraStyle(
            era = era,
            isDark = isDark,
            cardRadius = 12.dp,
            buttonRadius = 8.dp,
            inputRadius = 8.dp,
            fabRadius = 28.dp,
            topBarBg = if (isDark) Color(0xFF1F1F1F) else Color(0xFFFFFFFF),
            topBarFg = scheme.onSurface,
            topBarAccentLine = scheme.outlineVariant,
            navBg = if (isDark) Color(0xFF1F1F1F) else Color(0xFFFFFFFF),
            navIndicatorBg = scheme.primaryContainer.copy(alpha = 0.5f),
            navIndicatorFg = scheme.primary,
            navUnselectedFg = scheme.onSurfaceVariant,
            fabBg = scheme.primary,
            fabFg = scheme.onPrimary,
            cardBorderColor = scheme.outlineVariant,
            cardBorderWidth = 1.dp,
            cardElevation = 2.dp
        )
        AndroidEra.M1 -> NianLunEraStyle(
            era = era,
            isDark = isDark,
            cardRadius = 4.dp,
            buttonRadius = 3.dp,
            inputRadius = 3.dp,
            fabRadius = 28.dp,
            topBarBg = if (isDark) Color(0xFF1B5E20) else Color(0xFF2E7D32),
            topBarFg = Color(0xFFFFFFFF),
            topBarAccentLine = null,
            navBg = if (isDark) Color(0xFF262626) else Color(0xFFFFFFFF),
            navIndicatorBg = scheme.primary.copy(alpha = 0.16f),
            navIndicatorFg = scheme.primary,
            navUnselectedFg = scheme.onSurfaceVariant,
            fabBg = scheme.secondary,
            fabFg = scheme.onSecondary,
            cardBorderColor = Color.Transparent,
            cardBorderWidth = 0.dp,
            cardElevation = 4.dp
        )
        AndroidEra.HOLO -> NianLunEraStyle(
            era = era,
            isDark = isDark,
            cardRadius = 2.dp,
            buttonRadius = 2.dp,
            inputRadius = 2.dp,
            fabRadius = 2.dp,
            topBarBg = if (isDark) Color(0xFF0D1115) else Color(0xFFDDDDDD),
            topBarFg = if (isDark) Color(0xFFF0F4F8) else Color(0xFF222222),
            topBarAccentLine = Color(0xFF33B5E5),
            navBg = if (isDark) Color(0xFF0D1115) else Color(0xFFDCDCDC),
            navIndicatorBg = Color(0xFF33B5E5).copy(alpha = 0.22f),
            navIndicatorFg = if (isDark) Color(0xFF33B5E5) else Color(0xFF007DA6),
            navUnselectedFg = scheme.onSurfaceVariant,
            fabBg = scheme.primary,
            fabFg = scheme.onPrimary,
            cardBorderColor = scheme.outlineVariant,
            cardBorderWidth = 1.dp,
            cardElevation = 0.dp
        )
        AndroidEra.CLASSIC -> NianLunEraStyle(
            era = era,
            isDark = isDark,
            cardRadius = 6.dp,
            buttonRadius = 5.dp,
            inputRadius = 4.dp,
            fabRadius = 8.dp,
            topBarBg = if (isDark) Color(0xFF262626) else Color(0xFF3B3B3B),
            topBarFg = Color(0xFFFFFFFF),
            topBarAccentLine = Color(0xFFA4C639),
            navBg = if (isDark) Color(0xFF1A1A1A) else Color(0xFF2E2E2E),
            navIndicatorBg = Color(0xFFA4C639),
            navIndicatorFg = Color(0xFF111111),
            navUnselectedFg = Color(0xFFD0D0D0),
            fabBg = Color(0xFFEF6C00),
            fabFg = Color(0xFFFFFFFF),
            cardBorderColor = scheme.outlineVariant,
            cardBorderWidth = 1.dp,
            cardElevation = 2.dp
        )
    }
}

@Composable
fun NianLunTheme(
    era: AndroidEra = AndroidEra.M3,
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        era == AndroidEra.M3 && useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        era == AndroidEra.M3 -> if (darkTheme) M3DarkScheme else M3LightScheme
        era == AndroidEra.M2 -> if (darkTheme) M2DarkScheme else M2LightScheme
        era == AndroidEra.M1 -> if (darkTheme) M1DarkScheme else M1LightScheme
        era == AndroidEra.HOLO -> if (darkTheme) HoloDarkScheme else HoloLightScheme
        era == AndroidEra.CLASSIC -> if (darkTheme) ClassicDarkScheme else ClassicLightScheme
        else -> if (darkTheme) M3DarkScheme else M3LightScheme
    }

    val eraStyle = buildEraStyle(era, darkTheme, colorScheme)
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(eraStyle.inputRadius / 2),
        small = RoundedCornerShape(eraStyle.inputRadius),
        medium = RoundedCornerShape(eraStyle.cardRadius),
        large = RoundedCornerShape(eraStyle.cardRadius),
        extraLarge = RoundedCornerShape(eraStyle.cardRadius)
    )

    CompositionLocalProvider(LocalNianLunStyle provides eraStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NianLunTypography,
            shapes = shapes,
            content = content
        )
    }
}
