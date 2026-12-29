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
data class ShiftPayExtendedColors(
    val dayShiftBg: Color,
    val dayShiftFg: Color,
    val nightShiftBg: Color,
    val nightShiftFg: Color,
    val holidayRowBg: Color,
    val absentRowBg: Color,
    val summaryBarBg: Color,
    val summaryBarFg: Color,
    val summaryBarMuted: Color,
    val overtimeAccent: Color,
    val presentAccent: Color,
    val absentAccent: Color,
)

private val LightExtendedColors = ShiftPayExtendedColors(
    dayShiftBg = DayShiftBgLight,
    dayShiftFg = DayShiftFgLight,
    nightShiftBg = NightShiftBgLight,
    nightShiftFg = NightShiftFgLight,
    holidayRowBg = HolidayRowBgLight,
    absentRowBg = AbsentRowAccentLight,
    summaryBarBg = SummaryBarBgLight,
    summaryBarFg = SummaryBarFgLight,
    summaryBarMuted = SummaryBarMutedLight,
    overtimeAccent = AmberTertiaryLight,
    presentAccent = EmeraldPrimaryLight,
    absentAccent = CrimsonErrorLight,
)

private val DarkExtendedColors = ShiftPayExtendedColors(
    dayShiftBg = DayShiftBgDark,
    dayShiftFg = DayShiftFgDark,
    nightShiftBg = NightShiftBgDark,
    nightShiftFg = NightShiftFgDark,
    holidayRowBg = HolidayRowBgDark,
    absentRowBg = AbsentRowAccentDark,
    summaryBarBg = SummaryBarBgDark,
    summaryBarFg = SummaryBarFgDark,
    summaryBarMuted = SummaryBarMutedDark,
    overtimeAccent = AmberTertiaryDark,
    presentAccent = EmeraldPrimaryDark,
    absentAccent = CrimsonErrorDark,
)

val LocalShiftPayColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSlateContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = OnAmberTertiaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    error = CrimsonErrorLight,
    onError = OnCrimsonErrorLight,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = OnCrimsonContainerLight,
    background = PaperBackgroundLight,
    onBackground = OnSurfaceLight,
    surface = CardSurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSlateContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    error = CrimsonErrorDark,
    onError = OnCrimsonErrorDark,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = OnCrimsonContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = OnSurfaceDark,
    surface = CardSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
)

val ShiftPayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun ShiftPayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalShiftPayColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShiftPayTypography,
            shapes = ShiftPayShapes,
            content = content,
        )
    }
}

object ShiftPayThemeDefaults {
    val colors: ShiftPayExtendedColors
        @Composable get() = LocalShiftPayColors.current
}
