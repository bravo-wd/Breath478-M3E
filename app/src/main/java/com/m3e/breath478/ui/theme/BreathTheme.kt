package com.m3e.breath478.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.m3e.breath478.data.AppLanguage
import com.m3e.breath478.data.PulseColorSeed
import com.m3e.breath478.data.ThemeMode

val ColorScheme.isLight: Boolean
    get() = background.luminance() > 0.5f

private val OrionLight = lightColorScheme(
    primary = Color(0xFF4C4ECD),
    onPrimary = Color(0xFFFBF7FF),
    primaryContainer = Color(0xFFE1E0FF),
    onPrimaryContainer = Color(0xFF0A085B),
    inversePrimary = Color(0xFF8083FF),
    secondary = Color(0xFF5C5D78),
    onSecondary = Color(0xFFFBF7FF),
    secondaryContainer = Color(0xFFE5E4FA),
    onSecondaryContainer = Color(0xFF3E3F59),
    tertiary = Color(0xFF456900),
    onTertiary = Color(0xFFEFFFD1),
    tertiaryContainer = Color(0xFFCCFE82),
    onTertiaryContainer = Color(0xFF283E00),
    background = Color(0xFFFCF8FE),
    onBackground = Color(0xFF1D1D24),
    surface = Color(0xFFFCF8FE),
    onSurface = Color(0xFF1D1D24),
    surfaceVariant = Color(0xFFE4E1ED),
    onSurfaceVariant = Color(0xFF5F5E68),
    surfaceTint = Color(0xFF4C4ECD),
    inverseSurface = Color(0xFF0E0E12),
    inverseOnSurface = Color(0xFF9E9CA2),
    error = Color(0xFFA8364B),
    onError = Color(0xFFFFF7F7),
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF6E0523),
    outline = Color(0xFF7B7984),
    outlineVariant = Color(0xFFC8C5D2),
    surfaceBright = Color(0xFFFCF8FE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2FB),
    surfaceContainer = Color(0xFFF0ECF6),
    surfaceContainerHigh = Color(0xFFEAE7F1),
    surfaceContainerHighest = Color(0xFFE4E1ED),
    surfaceDim = Color(0xFFDBD8E4)
)

private val OrionDark = darkColorScheme(
    primary = Color(0xFFC0C1FF),
    onPrimary = Color(0xFF201F8C),
    primaryContainer = Color(0xFF3435A8),
    onPrimaryContainer = Color(0xFFE2E0FF),
    inversePrimary = Color(0xFF4C4ECD),
    secondary = Color(0xFFC5C4E3),
    onSecondary = Color(0xFF2E2F47),
    secondaryContainer = Color(0xFF2E2F45),
    onSecondaryContainer = Color(0xFFDAD9F5),
    tertiary = Color(0xFFD6FF94),
    onTertiary = Color(0xFF263B00),
    tertiaryContainer = Color(0xFF395700),
    onTertiaryContainer = Color(0xFFCCFE82),
    background = Color(0xFF0E0E12),
    onBackground = Color(0xFFE7E4F0),
    surface = Color(0xFF0E0E12),
    onSurface = Color(0xFFE7E4F0),
    surfaceVariant = Color(0xFF25252E),
    onSurfaceVariant = Color(0xFFACAAB5),
    surfaceTint = Color(0xFFC0C1FF),
    inverseSurface = Color(0xFFFCF8FE),
    inverseOnSurface = Color(0xFF303036),
    error = Color(0xFFF97386),
    onError = Color(0xFF490013),
    errorContainer = Color(0xFF6E1426),
    onErrorContainer = Color(0xFFFFC2CA),
    outline = Color(0xFF76747F),
    outlineVariant = Color(0xFF484750),
    surfaceBright = Color(0xFF2C2B34),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF131318),
    surfaceContainer = Color(0xFF191920),
    surfaceContainerHigh = Color(0xFF1F1F26),
    surfaceContainerHighest = Color(0xFF25252E),
    surfaceDim = Color(0xFF0E0E12)
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF006591),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE8FF),
    onPrimaryContainer = Color(0xFF002438),
    secondary = Color(0xFF4F606E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD2E5F5),
    onSecondaryContainer = Color(0xFF0B1D29),
    tertiary = Color(0xFF8C3B4B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9DF),
    onTertiaryContainer = Color(0xFF3B0715),
    background = Color(0xFFF8F9FD),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF8F9FD),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFDDE3EB),
    onSurfaceVariant = Color(0xFF565E66),
    error = Color(0xFFA83836),
    onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF6E0A12),
    outline = Color(0xFF757B82),
    outlineVariant = Color(0xFFC0C7CE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4F9),
    surfaceContainer = Color(0xFFEAEEF4),
    surfaceContainerHigh = Color(0xFFE3E9EF),
    surfaceContainerHighest = Color(0xFFDDE3EB)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF89CEFF),
    onPrimary = Color(0xFF00344D),
    primaryContainer = Color(0xFF004C6E),
    onPrimaryContainer = Color(0xFFCDE8FF),
    secondary = Color(0xFFB5C9D8),
    onSecondary = Color(0xFF20333F),
    secondaryContainer = Color(0xFF283D4C),
    onSecondaryContainer = Color(0xFFD2E5F5),
    tertiary = Color(0xFFFFB2BF),
    onTertiary = Color(0xFF541423),
    tertiaryContainer = Color(0xFF6E2434),
    onTertiaryContainer = Color(0xFFFFD9DF),
    background = Color(0xFF0B0F11),
    onBackground = Color(0xFFDFE6EE),
    surface = Color(0xFF0B0F11),
    onSurface = Color(0xFFDFE6EE),
    surfaceVariant = Color(0xFF20272C),
    onSurfaceVariant = Color(0xFFA5ACB3),
    error = Color(0xFFFA746F),
    onError = Color(0xFF490006),
    errorContainer = Color(0xFF7A1C1E),
    onErrorContainer = Color(0xFFFFC5C2),
    outline = Color(0xFF6F767D),
    outlineVariant = Color(0xFF42494F),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0F1418),
    surfaceContainer = Color(0xFF151A1E),
    surfaceContainerHigh = Color(0xFF1B2025),
    surfaceContainerHighest = Color(0xFF20272C)
)

private val ForestLight = lightColorScheme(
    primary = Color(0xFF196D33),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA8F5B1),
    onPrimaryContainer = Color(0xFF002109),
    secondary = Color(0xFF4D654E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD0EACE),
    onSecondaryContainer = Color(0xFF0D2010),
    tertiary = Color(0xFF865400),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDB7),
    onTertiaryContainer = Color(0xFF2B1700),
    background = Color(0xFFF8FAF3),
    onBackground = Color(0xFF191D18),
    surface = Color(0xFFF8FAF3),
    onSurface = Color(0xFF191D18),
    surfaceVariant = Color(0xFFDDE5D9),
    onSurfaceVariant = Color(0xFF535D52),
    error = Color(0xFFA73B21),
    onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFFDAD2),
    onErrorContainer = Color(0xFF6E1400),
    outline = Color(0xFF757D73),
    outlineVariant = Color(0xFFBAC3B7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5EC),
    surfaceContainer = Color(0xFFEBEFE6),
    surfaceContainerHigh = Color(0xFFE5EAE0),
    surfaceContainerHighest = Color(0xFFDDE5D9)
)

private val ForestDark = darkColorScheme(
    primary = Color(0xFF8CD996),
    onPrimary = Color(0xFF003915),
    primaryContainer = Color(0xFF005323),
    onPrimaryContainer = Color(0xFFA8F5B1),
    secondary = Color(0xFFB4CEB3),
    onSecondary = Color(0xFF203622),
    secondaryContainer = Color(0xFF2B432D),
    onSecondaryContainer = Color(0xFFD0EACE),
    tertiary = Color(0xFFFFBA68),
    onTertiary = Color(0xFF472A00),
    tertiaryContainer = Color(0xFF653E00),
    onTertiaryContainer = Color(0xFFFFDDB7),
    background = Color(0xFF0B0E0A),
    onBackground = Color(0xFFE0E5DC),
    surface = Color(0xFF0B0E0A),
    onSurface = Color(0xFFE0E5DC),
    surfaceVariant = Color(0xFF212620),
    onSurfaceVariant = Color(0xFFA3ACA0),
    error = Color(0xFFFD795A),
    onError = Color(0xFF4A0A00),
    errorContainer = Color(0xFF771D0A),
    onErrorContainer = Color(0xFFFFC7BA),
    outline = Color(0xFF6D766B),
    outlineVariant = Color(0xFF40473E),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF10140F),
    surfaceContainer = Color(0xFF151914),
    surfaceContainerHigh = Color(0xFF1B201A),
    surfaceContainerHighest = Color(0xFF212620)
)

private fun ColorScheme.oled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = lerp(Color.Black, surfaceContainerLow, 0.50f),
    surfaceContainer = lerp(Color.Black, surfaceContainer, 0.72f),
    surfaceContainerHigh = lerp(Color.Black, surfaceContainerHigh, 0.78f),
    surfaceContainerHighest = lerp(Color.Black, surfaceContainerHighest, 0.84f)
)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object PulseCurveShapes {
    val CardCorner = 28.dp
    val CardRound = RoundedCornerShape(28.dp)
    val HeroRound = RoundedCornerShape(28.dp)
    val InnerRound = RoundedCornerShape(20.dp)
    val SheetTop = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BreathTheme(
    colorSeed: PulseColorSeed = PulseColorSeed.ORION,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isOled: Boolean = false,
    appLanguage: AppLanguage = AppLanguage.SYSTEM,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val strings = remember(appLanguage, config) {
        AppStrings.resolve(context, appLanguage)
    }
    val sysDark = isSystemInDarkTheme()
    val isDarkActive = when (themeMode) {
        ThemeMode.SYSTEM -> sysDark
        ThemeMode.DARK -> true
    }

    val colorScheme = remember(colorSeed, isDarkActive, isOled, sysDark) {
        val base = when (colorSeed) {
            PulseColorSeed.DYNAMIC -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (isDarkActive) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                } else {
                    if (isDarkActive) OrionDark else OrionLight
                }
            }
            PulseColorSeed.ORION -> if (isDarkActive) OrionDark else OrionLight
            PulseColorSeed.OCEAN -> if (isDarkActive) OceanDark else OceanLight
            PulseColorSeed.FOREST -> if (isDarkActive) ForestDark else ForestLight
        }
        if (isDarkActive && isOled) base.oled() else base
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = ExpressiveShapes,
            typography = Typography(),
            content = content
        )
    }
}
