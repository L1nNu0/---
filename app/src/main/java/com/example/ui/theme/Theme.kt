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
import com.example.model.ThemePreference

@Immutable
data class NianLunEraStyle(
    val isDark: Boolean,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val inputRadius: Dp,
    val fabRadius: Dp,
    val topBarBg: Color,
    val topBarFg: Color,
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
    buildMaterialYouStyle(false, M3LightScheme)
}

// ============================================================================
// Material You (Material 3) Nature Organic Palette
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

private fun buildMaterialYouStyle(isDark: Boolean, scheme: ColorScheme): NianLunEraStyle {
    return NianLunEraStyle(
        isDark = isDark,
        cardRadius = 24.dp,
        buttonRadius = 999.dp,
        inputRadius = 14.dp,
        fabRadius = 18.dp,
        topBarBg = scheme.surface,
        topBarFg = scheme.onSurface,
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
}

@Composable
fun NianLunTheme(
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
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> M3DarkScheme
        else -> M3LightScheme
    }

    val style = buildMaterialYouStyle(darkTheme, colorScheme)
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )

    CompositionLocalProvider(LocalNianLunStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NianLunTypography,
            shapes = shapes,
            content = content
        )
    }
}
