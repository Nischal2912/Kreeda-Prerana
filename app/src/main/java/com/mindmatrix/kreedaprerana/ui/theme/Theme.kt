package com.mindmatrix.kreedaprerana.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SportGreen     = Color(0xFF1B5E20)
private val SportGreenLight= Color(0xFF4CAF50)
private val Amber          = Color(0xFFFFC107)
private val DeepOrange     = Color(0xFFE64A19)
private val Surface        = Color(0xFFF9FBF7)

private val KreedaColorScheme = lightColorScheme(
    primary          = SportGreen,
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFA5D6A7),
    secondary        = Amber,
    onSecondary      = Color.Black,
    tertiary         = DeepOrange,
    background       = Surface,
    surface          = Surface,
    onSurface        = Color(0xFF1C1B1F)
)

@Composable
fun KreedaPrerana(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KreedaColorScheme,
        typography  = Typography(),
        content     = content
    )
}
