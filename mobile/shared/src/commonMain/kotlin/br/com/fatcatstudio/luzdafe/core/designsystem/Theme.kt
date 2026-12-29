package br.com.fatcatstudio.luzdafe.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E4A6B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E3F5),
    onPrimaryContainer = Color(0xFF0F2238),
    secondary = Color(0xFF8A6A1F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E2B6),
    onSecondaryContainer = Color(0xFF2C2000),
    tertiary = Color(0xFF6B4E71),
    background = Color(0xFFFBF8F2),
    onBackground = Color(0xFF1D1B18),
    surface = Color(0xFFFBF8F2),
    onSurface = Color(0xFF1D1B18),
    surfaceVariant = Color(0xFFEDE6DA),
    onSurfaceVariant = Color(0xFF4D4639),
    surfaceContainerLow = Color(0xFFF5F0E7),
    surfaceContainer = Color(0xFFF0EADF),
    surfaceContainerHigh = Color(0xFFEAE3D7),
    outline = Color(0xFF7F7667),
    outlineVariant = Color(0xFFD1C6B4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C8EC),
    onPrimary = Color(0xFF0F2238),
    primaryContainer = Color(0xFF2E4A6B),
    onPrimaryContainer = Color(0xFFD6E3F5),
    secondary = Color(0xFFE3C46F),
    onSecondary = Color(0xFF3D2F00),
    secondaryContainer = Color(0xFF5C4708),
    onSecondaryContainer = Color(0xFFF3E2B6),
    tertiary = Color(0xFFD8BADC),
    background = Color(0xFF14130F),
    onBackground = Color(0xFFE8E2D7),
    surface = Color(0xFF14130F),
    onSurface = Color(0xFFE8E2D7),
    surfaceVariant = Color(0xFF4D4639),
    onSurfaceVariant = Color(0xFFD1C6B4),
    surfaceContainerLow = Color(0xFF1D1B17),
    surfaceContainer = Color(0xFF221F1B),
    surfaceContainerHigh = Color(0xFF2C2925),
    outline = Color(0xFF9A9080),
    outlineVariant = Color(0xFF4D4639),
)

/** Estilo de leitura para textos bíblicos e orações. */
val ScriptureTextStyle = TextStyle(
    fontFamily = FontFamily.Serif,
    fontSize = 19.sp,
    lineHeight = 30.sp,
)

private val AppTypography = Typography().let { base ->
    base.copy(
        headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun PalavraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
