package ua.kpi.pw05.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Amber = Color(0xFFF5A623)
private val DeepBlue = Color(0xFF1B3A4B)
private val SoftCyan = Color(0xFF4ECDC4)
private val WarmBg = Color(0xFFF7F4EF)
private val CardSurface = Color(0xFFFFFBF5)

private val LightColors = lightColorScheme(
    primary = DeepBlue,
    onPrimary = Color.White,
    secondary = Amber,
    onSecondary = DeepBlue,
    tertiary = SoftCyan,
    background = WarmBg,
    surface = CardSurface,
    onBackground = DeepBlue,
    onSurface = DeepBlue
)

private val DarkColors = darkColorScheme(
    primary = SoftCyan,
    onPrimary = DeepBlue,
    secondary = Amber,
    background = Color(0xFF101820),
    surface = Color(0xFF1B2834),
    onBackground = Color(0xFFF0F4F7),
    onSurface = Color(0xFFF0F4F7)
)

@Composable
fun PW05Theme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
