package com.listaai.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.font.FontFamily

private val ListaColorScheme: ColorScheme = lightColorScheme(
    primary = Yellow,
    onPrimary = Ink,
    secondary = Ink,
    onSecondary = Surface,
    background = Surface,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceInput,
    onSurfaceVariant = Muted,
    error = ErrorRed,
    onError = Surface,
    outline = Line,
)

@Composable
fun ListaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ListaColorScheme,
        typography = ListaTypography,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = Inter)
        ) {
            content()
        }
    }
}
