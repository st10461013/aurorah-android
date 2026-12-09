package za.org.aurorah.hub.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF8A3A55)
private val Light = lightColorScheme(primary = Green, secondary = Color(0xFFC2677F), tertiary = Color(0xFF2F5D9E))
private val Dark = darkColorScheme(primary = Color(0xFFE8A0B8), secondary = Color(0xFFF2B35E), tertiary = Color(0xFF9DBEF2))

@Composable
fun AurorahTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
