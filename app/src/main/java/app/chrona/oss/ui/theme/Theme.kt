package app.chrona.oss.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import app.chrona.oss.data.prefs.ThemeMode

@Immutable
data class ChronaExtendedColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassBorder: Color,
    val hairline: Color,
    val tonal: Color,
    val tonalStrong: Color,
    val textTertiary: Color,
    val bannerSurface: Color,
    val bannerBorder: Color,
    val bannerText: Color,
    val sage: Color,
    val sageContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val coral: Color,
    val coralContainer: Color,
    val violet: Color,
    val violetContainer: Color
)

private val LightExtended = ChronaExtendedColors(
    isDark = false,
    glassSurface = ChronaColors.LightGlass,
    glassBorder = ChronaColors.LightGlassBorder,
    hairline = ChronaColors.LightHairline,
    tonal = ChronaColors.LightTonal,
    tonalStrong = ChronaColors.LightTonalStrong,
    textTertiary = ChronaColors.LightTextTertiary,
    bannerSurface = ChronaColors.BannerLight,
    bannerBorder = ChronaColors.BannerBorderLight,
    bannerText = Color.White,
    sage = ChronaColors.SageLight,
    sageContainer = ChronaColors.SageContainerLight,
    amber = ChronaColors.AmberLight,
    amberContainer = ChronaColors.AmberContainerLight,
    coral = ChronaColors.CoralLight,
    coralContainer = ChronaColors.CoralContainerLight,
    violet = ChronaColors.VioletLight,
    violetContainer = ChronaColors.VioletContainerLight
)

private val DarkExtended = ChronaExtendedColors(
    isDark = true,
    glassSurface = ChronaColors.DarkGlass,
    glassBorder = ChronaColors.DarkGlassBorder,
    hairline = ChronaColors.DarkHairline,
    tonal = ChronaColors.DarkTonal,
    tonalStrong = ChronaColors.DarkTonalStrong,
    textTertiary = ChronaColors.DarkTextTertiary,
    bannerSurface = ChronaColors.BannerDark,
    bannerBorder = ChronaColors.BannerBorderDark,
    bannerText = Color(0xFFEAF6FF),
    sage = ChronaColors.SageDark,
    sageContainer = ChronaColors.SageContainerDark,
    amber = ChronaColors.AmberDark,
    amberContainer = ChronaColors.AmberContainerDark,
    coral = ChronaColors.CoralDark,
    coralContainer = ChronaColors.CoralContainerDark,
    violet = ChronaColors.VioletDark,
    violetContainer = ChronaColors.VioletContainerDark
)

val LocalChronaColors = staticCompositionLocalOf { DarkExtended }

private val ChronaLightScheme = lightColorScheme(
    primary = ChronaColors.AccentLight,
    onPrimary = Color.White,
    primaryContainer = ChronaColors.AccentContainerLight,
    onPrimaryContainer = ChronaColors.AccentLight,
    background = ChronaColors.LightCanvas,
    onBackground = ChronaColors.LightTextPrimary,
    surface = ChronaColors.LightSurface,
    onSurface = ChronaColors.LightTextPrimary,
    surfaceVariant = ChronaColors.LightTonal,
    onSurfaceVariant = ChronaColors.LightTextSecondary,
    outline = ChronaColors.LightHairline,
    error = ChronaColors.CoralLight
)

private val ChronaDarkScheme = darkColorScheme(
    primary = ChronaColors.AccentDark,
    onPrimary = Color(0xFF041C2B),
    primaryContainer = ChronaColors.AccentContainerDark,
    onPrimaryContainer = ChronaColors.AccentDark,
    background = ChronaColors.DarkCanvas,
    onBackground = ChronaColors.DarkTextPrimary,
    surface = ChronaColors.DarkSurface,
    onSurface = ChronaColors.DarkTextPrimary,
    surfaceVariant = ChronaColors.DarkTonal,
    onSurfaceVariant = ChronaColors.DarkTextSecondary,
    outline = ChronaColors.DarkHairline,
    error = ChronaColors.CoralDark
)

@Composable
fun ChronaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }

    val context = LocalContext.current
    val baseScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dark -> ChronaDarkScheme
        else -> ChronaLightScheme
    }

    val colorScheme = if (themeMode == ThemeMode.AMOLED) {
        baseScheme.copy(
            background = ChronaColors.AmoledCanvas,
            surface = Color(0xFF0E1015)
        )
    } else {
        baseScheme
    }

    val extended = if (dark) DarkExtended else LightExtended

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !dark
            insetsController.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalChronaColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ChronaTypography,
            shapes = ChronaShapes,
            content = content
        )
    }
}

object ChronaTokens {
    val colors: ChronaExtendedColors
        @Composable get() = LocalChronaColors.current
}
