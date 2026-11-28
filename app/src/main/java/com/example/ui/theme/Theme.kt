package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BistroDarkColorScheme = darkColorScheme(
    primary = FlameSearedCoral,
    onPrimary = Color.White,
    secondary = GildedSaffron,
    onSecondary = ObsidianEspresso,
    tertiary = AlchemicalMint,
    onTertiary = ObsidianEspresso,
    background = ObsidianEspresso,
    onBackground = TextIvory,
    surface = WarmSlatePlum,
    onSurface = TextIvory,
    surfaceVariant = ElevatedMahogany,
    onSurfaceVariant = TextMutedLavender,
    error = SabotageCrimson,
    outline = SurfaceBorderPlum
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BistroDarkColorScheme,
        typography = Typography,
        content = content
    )
}
