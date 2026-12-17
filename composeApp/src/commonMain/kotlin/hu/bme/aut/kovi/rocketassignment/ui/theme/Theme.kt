package hu.bme.aut.kovi.rocketassignment.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DeepUniversityBlue = Color(0xFF7FA1C3)
val AccentTeal = Color(0xFF64B5F6)

private val DarkColorScheme = darkColorScheme(
    primary = DeepUniversityBlue,
    secondary = AccentTeal,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.Black,
    onBackground = Color(0xFFE3E3E3),
    onSurface = Color(0xFFE3E3E3)
)

@Composable
fun RocketAssignmentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}