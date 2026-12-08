package com.example.equipmentservicelog.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F1F1),
    onPrimaryContainer = Color(0xFF00515B),
    secondary = Muted,
    secondaryContainer = Color(0xFFE5EDF3),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF5462A3),
    background = Mist,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEAF0F5),
    onSurfaceVariant = Muted,
    outline = Color(0xFF738592),
    outlineVariant = Color(0xFFD7E1E9)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF79D4DB),
    onPrimary = Color(0xFF00363C),
    primaryContainer = Color(0xFF07555E),
    onPrimaryContainer = Color(0xFFC1F3F4),
    secondary = Color(0xFFB2C7D6),
    secondaryContainer = Color(0xFF2C4150),
    onSecondaryContainer = Color(0xFFDCE9F2),
    tertiary = Color(0xFFBDC5FF),
    background = Color(0xFF0F1C26),
    onBackground = Color(0xFFE1EBF2),
    surface = Color(0xFF172833),
    onSurface = Color(0xFFE1EBF2),
    surfaceVariant = Color(0xFF223640),
    onSurfaceVariant = Color(0xFFB2C3CE),
    outline = Color(0xFF8296A3),
    outlineVariant = Color(0xFF354C59)
)

@Composable
fun EquipmentServiceLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp)
        ),
        content = content
    )
}
