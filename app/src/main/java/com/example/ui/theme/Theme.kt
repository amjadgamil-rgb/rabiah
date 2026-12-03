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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.FontSizePreference
import com.example.data.model.ThemePreference

@Immutable
data class RabiaExtendedColors(
    val isDark: Boolean,
    val cardBorder: Color,
    val surfaceElevated: Color,
    val gold: Color,
    val success: Color,
    val hifzBlue: Color,
    val reviewOrange: Color,
    val errorRed: Color,
    val excusedSlate: Color,
    val mushafHighlight: Color,
    val holidayBg: Color,
    val holidayBorder: Color,
    val presentCardTint: Color
)

val LocalRabiaColors = staticCompositionLocalOf {
    RabiaExtendedColors(
        isDark = true,
        cardBorder = DarkBorder,
        surfaceElevated = DarkSurfaceElevated,
        gold = MatteGold,
        success = SemanticSuccess,
        hifzBlue = SemanticHifzBlue,
        reviewOrange = SemanticReviewOrange,
        errorRed = SemanticErrorRed,
        excusedSlate = SemanticExcusedSlate,
        mushafHighlight = MushafHighlightDark,
        holidayBg = HolidayAmberDark,
        holidayBorder = HolidayAmberBorder,
        presentCardTint = Color(0xFF0F241D)
    )
}

private val RabiaDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF103328),
    onPrimaryContainer = DarkPrimarySoft,
    secondary = MatteGold,
    onSecondary = Color(0xFF1C1504),
    secondaryContainer = Color(0xFF2D2510),
    onSecondaryContainer = MatteGoldSoft,
    tertiary = SemanticHifzBlue,
    onTertiary = Color(0xFF071B30),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF182824),
    error = SemanticErrorRed,
    onError = Color(0xFF2B0707),
    errorContainer = Color(0xFF3A1315),
    onErrorContainer = Color(0xFFFCA5A5)
)

private val RabiaLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFB38B1D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF785A0B),
    tertiary = Color(0xFF2563EB),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFE5ECE9),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

private val RabiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RabiaBinKabTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    language: AppLanguage = AppLanguage.AR,
    fontSizePreference: FontSizePreference = FontSizePreference.NORMAL,
    content: @Composable () -> Unit
) {
    val isDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) RabiaDarkColorScheme else RabiaLightColorScheme
    val extendedColors = if (isDark) {
        RabiaExtendedColors(
            isDark = true,
            cardBorder = DarkBorder,
            surfaceElevated = DarkSurfaceElevated,
            gold = MatteGold,
            success = SemanticSuccess,
            hifzBlue = SemanticHifzBlue,
            reviewOrange = SemanticReviewOrange,
            errorRed = SemanticErrorRed,
            excusedSlate = SemanticExcusedSlate,
            mushafHighlight = MushafHighlightDark,
            holidayBg = HolidayAmberDark,
            holidayBorder = HolidayAmberBorder,
            presentCardTint = Color(0xFF0F261E)
        )
    } else {
        RabiaExtendedColors(
            isDark = false,
            cardBorder = LightBorder,
            surfaceElevated = LightSurfaceElevated,
            gold = Color(0xFFB38B1D),
            success = Color(0xFF16A34A),
            hifzBlue = Color(0xFF2563EB),
            reviewOrange = Color(0xFFEA580C),
            errorRed = Color(0xFFDC2626),
            excusedSlate = Color(0xFF64748B),
            mushafHighlight = MushafHighlightLight,
            holidayBg = HolidayAmberLight,
            holidayBorder = HolidayAmberBorder,
            presentCardTint = Color(0xFFECFDF5)
        )
    }

    val layoutDir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalRabiaColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildRabiaTypography(fontSizePreference.scale),
            shapes = RabiaShapes,
            content = content
        )
    }
}
