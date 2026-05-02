package com.samsung.uni5_3.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SkyBlueDark,
    secondary = SkyBlue,
    background = SoftSurface,
    surface = SoftSurface,
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun SamsungUni53Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content,
    )
}
