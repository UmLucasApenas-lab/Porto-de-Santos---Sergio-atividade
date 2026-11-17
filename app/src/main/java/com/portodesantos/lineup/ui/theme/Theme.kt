package com.portodesantos.lineup.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PortColors = lightColorScheme(
    primary = PortTeal, secondary = PortNavy, background = PortBackground,
    surface = Color.White, surfaceContainer = Color(0xFFE8F0F4),
)

@Composable
fun SantosPortTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PortColors, typography = PortTypography, content = content)
}
