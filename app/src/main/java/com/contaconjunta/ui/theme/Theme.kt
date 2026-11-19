package com.contaconjunta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = HouseOliveDark,
    secondary = SplitIndigoDark,
    tertiary = SplitIndigoDark,
    background = LinenSurfaceDark,
    surface = LinenSurfaceDark,
)

private val LightColorScheme = lightColorScheme(
    primary = HouseOlive,
    secondary = SplitIndigo,
    tertiary = SplitIndigo,
    background = LinenSurface,
    surface = LinenSurface,
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun ContaConjuntaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
