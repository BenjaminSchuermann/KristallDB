package app.kristallkammer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Amethyst = Color(0xFF7B5CD6)
private val AmethystLight = Color(0xFFCBBEFF)
private val Aqua = Color(0xFF1E8FA6)
private val AquaLight = Color(0xFF7FD8E8)
private val Rose = Color(0xFFC0619A)
private val RoseLight = Color(0xFFF2B5D8)

private val DarkColors = darkColorScheme(
    primary = AmethystLight,
    onPrimary = Color(0xFF2B1773),
    primaryContainer = Color(0xFF4A3593),
    onPrimaryContainer = Color(0xFFE7DEFF),
    secondary = AquaLight,
    onSecondary = Color(0xFF00363F),
    secondaryContainer = Color(0xFF0E4E5B),
    onSecondaryContainer = Color(0xFFB2EBF7),
    tertiary = RoseLight,
    onTertiary = Color(0xFF5A1340),
    tertiaryContainer = Color(0xFF7A2C5E),
    onTertiaryContainer = Color(0xFFFFD8EC),
    background = Color(0xFF15111F),
    onBackground = Color(0xFFE8E0F2),
    surface = Color(0xFF15111F),
    onSurface = Color(0xFFE8E0F2),
    surfaceVariant = Color(0xFF2C2640),
    onSurfaceVariant = Color(0xFFCAC2DA),
    surfaceContainerLowest = Color(0xFF100C19),
    surfaceContainerLow = Color(0xFF1D1829),
    surfaceContainer = Color(0xFF221C2F),
    surfaceContainerHigh = Color(0xFF2C2639),
    surfaceContainerHighest = Color(0xFF373145),
    outline = Color(0xFF948CA6),
    outlineVariant = Color(0xFF4A435C),
)

private val LightColors = lightColorScheme(
    primary = Amethyst,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7DEFF),
    onPrimaryContainer = Color(0xFF250F68),
    secondary = Aqua,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC6F0F8),
    onSecondaryContainer = Color(0xFF00202A),
    tertiary = Rose,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8EC),
    onTertiaryContainer = Color(0xFF3D0A2A),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1C1925),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1C1925),
    surfaceVariant = Color(0xFFE7E0F1),
    onSurfaceVariant = Color(0xFF4A4458),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F1FC),
    surfaceContainer = Color(0xFFEFEAF8),
    surfaceContainerHigh = Color(0xFFE9E4F3),
    surfaceContainerHighest = Color(0xFFE3DEED),
    outline = Color(0xFF7B748A),
    outlineVariant = Color(0xFFCBC4D9),
)

/** Gold für Sterne & Favoriten */
val StarGold = Color(0xFFFFC94A)

@Composable
fun KristallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
