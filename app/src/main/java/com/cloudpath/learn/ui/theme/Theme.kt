package com.cloudpath.learn.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Brand tokens beyond Material's scheme. */
@Immutable
data class Brand(
    val heroStart: Color,
    val heroEnd: Color,
    val textMuted: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val codeBg: Color,
    val codeText: Color,
    val tipBg: Color,
    val tipAccent: Color,
)

private val LightBrand = Brand(
    heroStart = Color(0xFF0B1F3A), heroEnd = Color(0xFF15407A),
    textMuted = Color(0xFF5E6B7D), divider = Color(0xFFE3E8EF),
    success = Color(0xFF12A150), warning = Color(0xFFE59500),
    codeBg = Color(0xFF0F1724), codeText = Color(0xFFD6E2F5),
    tipBg = Color(0xFFEAF2FF), tipAccent = Color(0xFF2F6FED),
)
private val DarkBrand = Brand(
    heroStart = Color(0xFF13294B), heroEnd = Color(0xFF1C4C8F),
    textMuted = Color(0xFF8E9AAD), divider = Color(0xFF242D3A),
    success = Color(0xFF34C77B), warning = Color(0xFFF5B031),
    codeBg = Color(0xFF080C12), codeText = Color(0xFFD6E2F5),
    tipBg = Color(0xFF142238), tipAccent = Color(0xFF6E9BFF),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F6FED), onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE8FF), onPrimaryContainer = Color(0xFF0B2A66),
    secondary = Color(0xFF0F9D8A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDE8FF), onSecondaryContainer = Color(0xFF0B2A66),
    background = Color(0xFFF5F7FA), onBackground = Color(0xFF111A27),
    surface = Color.White, onSurface = Color(0xFF111A27),
    surfaceVariant = Color(0xFFF0F3F7), onSurfaceVariant = Color(0xFF5E6B7D),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFF0F3F7),
    surfaceContainerLow = Color.White,
    outline = Color(0xFFD5DCE6), outlineVariant = Color(0xFFE3E8EF),
    error = Color(0xFFD64545),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF6E9BFF), onPrimary = Color(0xFF061633),
    primaryContainer = Color(0xFF1A3466), onPrimaryContainer = Color(0xFFDDE8FF),
    secondary = Color(0xFF3CCFB9), onSecondary = Color(0xFF00201B),
    secondaryContainer = Color(0xFF1A3466), onSecondaryContainer = Color(0xFFDDE8FF),
    background = Color(0xFF0D1117), onBackground = Color(0xFFE6EBF2),
    surface = Color(0xFF151B24), onSurface = Color(0xFFE6EBF2),
    surfaceVariant = Color(0xFF1C2430), onSurfaceVariant = Color(0xFF8E9AAD),
    surfaceContainer = Color(0xFF151B24), surfaceContainerHigh = Color(0xFF1C2430),
    surfaceContainerLow = Color(0xFF151B24),
    outline = Color(0xFF2E3846), outlineVariant = Color(0xFF242D3A),
    error = Color(0xFFFF6B6B),
)

private val Sans = FontFamily.SansSerif
private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.6.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

val LocalBrand = staticCompositionLocalOf { LightBrand }

@Composable
fun CloudPathTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(LocalBrand provides if (dark) DarkBrand else LightBrand) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object AppTheme {
    val brand: Brand @Composable get() = LocalBrand.current
}
