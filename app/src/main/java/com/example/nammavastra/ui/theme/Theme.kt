package com.example.nammavastra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// We use your Namma Vastra colors here
private val LightColorScheme = lightColorScheme(
    primary = Maroon,
    secondary = Indigo,
    tertiary = Gold,
    background = Beige
)

@Composable
fun NammaVastraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}